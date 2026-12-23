# Runs the 16 frozen scenarios of recette.md the same way on A, A2, B and C: python recette.py A|A2|B|C <jar> <out.json> [filter]
# CHG=1: the apps after change C-01 (a deadline is entered with each offer, and the 4 R-C01 scenarios of recette/v1.1 run too)
import urllib.request,urllib.parse,urllib.error,http.cookiejar,re,subprocess,time,os,sys,secrets,html,json,datetime
sys.stdout.reconfigure(encoding='utf8')
V,JAR,OUT=sys.argv[1:4]; ONLY=sys.argv[4] if len(sys.argv)>4 else ''
PORT='8097'; BASE='http://localhost:'+PORT; JAVA=os.environ['JAVA_HOME']+'\\bin\\java.exe'
CHG=os.environ.get('CHG')=='1'; ADIR=os.environ.get('A_DIR','D:/code/stageflow/stageflow-oneshot-AF')
TODAY=datetime.date.today(); D30=TODAY+datetime.timedelta(days=30); YDAY=TODAY-datetime.timedelta(days=1)
txt=lambda h: html.unescape(' '.join(re.sub(r'<[^>]+>',' ',re.sub(r'(?s)<(head|style)\b.*?</\1>','',h)).split()))
if V=='A':
    PW=re.search(r'comptes : `([^`]+)`',open(ADIR+'/README.md',encoding='utf8').read())[1]
    P=dict(s1='dylan.robert',s1b='bruno.petit',s2='gaelle.henry',t1='julien.mercier',t2='sophie.garnier',r1='helene.rousseau',r2='marc.fontaine')
    STUD1=['alice.martin','bruno.petit','chloe.bernard','dylan.robert']; FIL=('Informatique','Gestion des entreprises')
    COMPANIES=['julien.mercier','sophie.garnier']
elif V=='A2':
    PW=re.search(r'comptes : `([^`]+)`',open(os.environ['A_DIR']+'/README.md',encoding='utf8').read())[1]
    P=dict(s1='etu.dylan',s1b='etu.bruno',s2='etu.farid',t1='tuteur.nebula',t2='tuteur.comptoir',r1='resp.info',r2='resp.gea')
    STUD1=['etu.alice','etu.bruno','etu.chloe','etu.dylan']; FIL=('Informatique','Gestion des entreprises')
    COMPANIES=['tuteur.nebula','tuteur.comptoir']
elif V=='C':
    PW=secrets.token_urlsafe(12)
    P=dict(s1='lina.morel',s1b='hugo.bernard',s2='sacha.petit',t1='paul.garnier',t2='marc.dubreuil',r1='claire.fontaine',r2='yves.marchand')
    STUD1=['lina.morel','hugo.bernard','ines.caron','noe.lambert']; FIL=('Informatique','Gestion'); COMPANIES=['paul.garnier','marc.dubreuil']
else:
    PW=secrets.token_urlsafe(12)
    P=dict(s1='lina',s1b='hugo',s2='sara',t1='paul',t2='ines',r1='karim',r2='claire')
    STUD1=['lina','hugo','noe']; FIL=('Informatique','Gestion'); COMPANIES=['paul','ines']
class U:
    def __init__(s,name=None,pw=None):
        s.o=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar())); s.t=''; s.ok=False
        if name:
            for _ in range(20):
                s.get('/connexion'); c,u,h=s.post('/connexion',identifiant=name,motDePasse=pw or PW)
                s.ok='/connexion' not in u
                if s.ok or pw: break
                time.sleep(.4)
            if not s.ok and not pw: raise RuntimeError('login refused: '+name)
            if s.ok: s.get('/')
    def _r(s,u,d=None):
        q=urllib.request.Request(BASE+u,data=urllib.parse.urlencode(d).encode() if d is not None else None,headers={'Accept':'text/html'})
        try: x=s.o.open(q,timeout=30); c,url,h=x.status,x.geturl(),x.read().decode()
        except urllib.error.HTTPError as e: c,url,h=e.code,u,e.read().decode()
        m=re.search(r'name="_csrf"[^>]*value="([^"]+)"',h); s.t=m[1] if m else s.t
        return c,url.replace(BASE,''),h
    def get(s,u): return s._r(u)
    def post(s,u,**d): return s._r(u,{**d,'_csrf':s.t})
# ---- the only part that differs between A and B: addresses and field names
pre={'s':'/etudiant','t':'/tuteur','r':'/responsable'} if V in('A','A2') else dict(s='',t='/entreprise',r='/filiere') if V=='C' else dict(s='',t='',r='')
offer=lambda role,i: f'{pre[role]}/offres/{i}'
def listing(u,role,q=''): return u.get((pre[role]+'/offres' if V in('A','A2','C') or q else '/')+q)[2]
def titles(h): return [html.unescape(t).strip() for t in re.findall(r'<a[^>]*href="[^"]*/offres/\d+"[^>]*>([^<]+)</a>',h)]
def search(u,k='',l=''): return titles(listing(u,'s','?'+urllib.parse.urlencode(dict(motCle=k,lieu=l))))
DLF={'C':'dateLimite','A':os.environ.get('A_DLF','dateLimite')}.get(V,'dateLimite')
def fields(title,n,fil,lieu='Lyon',dl=D30):
    fid=next(v for v,n2 in re.findall(r'<option[^>]*value="(\d+)"[^>]*>([^<]+)',FORM) if html.unescape(n2).strip().startswith(FIL[fil]))
    f={'titre':title,'description':'Mission de recette','lieu':lieu,'dureeSemaines':'12','nombrePostes':str(n),('filiereId' if V in('A','A2','C') else 'filiere'):fid}
    if CHG: f[DLF]=dl.isoformat() if dl else ''
    return f
def create(t,title,n=1,fil=0,lieu='Lyon',dl=D30):
    global FORM; FORM=t.get(pre['t']+'/offres/nouvelle')[2]
    c,u,h=t.post(pre['t']+'/offres',**fields(title,n,fil,lieu,dl)); m=re.search(r'/offres/(\d+)$',u)
    if not m: raise RuntimeError(f'creation failed {c} {u} '+txt(h)[:200])
    return m[1]
def edit(t,i,title,dl=D30):
    if V=='C':                                 # C checks the version read with the form (D-28)
        global FORM; FORM=t.get(offer('t',i)+'/modifier')[2]; v=re.search(r'name="version"[^>]*value="(\d+)"',FORM)
        return t.post(offer('t',i)+'/modifier',**fields(title,1,0,dl=dl),**({'version':v[1]} if v else {}))
    return t.post(offer('t',i)+('' if V=='A' else '/modifier'),**fields(title,1,0,dl=dl))
def ostat(u,role,i):
    c,_,h=u.get(offer(role,i)); m=re.search(r'Statut (Brouillon|Soumise|Publiée|Pourvue)',txt(h)); return m[1] if c==200 and m else f'HTTP {c}'
def submit(t,i): return t.post(offer('t',i)+'/soumettre')
def publish(r,i): return r.post(offer('r',i)+'/publier')
def refuse(r,i,m): return r.post(offer('r',i)+'/refuser',motif=m)
def apply(s,i,l='Ma lettre de recette'): return s.post(offer('s',i)+'/candidater',**{('lettreMotivation' if V in('A','A2') else 'lettre'):l})
def mine(s):
    h=s.get(pre['s']+'/candidatures')[2]; r={}
    for row in re.findall(r'(?s)<tr.*?</tr>',h):
        m=re.search(r'/candidatures/(\d+)"[^>]*>([^<]+)',row)
        if m: r.setdefault(html.unescape(m[2]).strip(),[]).append((m[1],re.findall(r'Soumise|En étude|Retenue|Refusée|Acceptée|Retirée',txt(row))[-1]))
    return r
st=lambda s,title: [x[1] for x in mine(s).get(title,[])]
cid=lambda s,title: mine(s)[title][0][0]
def received(t,i): return re.findall(r'href="([^"]*/(?:tuteur/candidatures|candidatures-recues|entreprise/candidatures)/(\d+))"',t.get(offer('t',i)+('' if V in('A','A2','C') else '/candidatures'))[2])
tc=lambda i: {'A':'/tuteur/candidatures/','A2':'/tuteur/candidatures/','C':'/entreprise/candidatures/'}.get(V,'/candidatures-recues/')+str(i)
def treat(t,i,what):
    return t.post(tc(i)+'/statut',statut=dict(etudier='EN_ETUDE',retenir='RETENUE',refuser='REFUSEE')[what]) if V=='A' else t.post(tc(i)+'/'+('en-etude' if V=='A2' and what=='etudier' else what))
def cstat(u,url):
    c,_,h=u.get(url); m=re.search(r'Statut (Soumise|En étude|Retenue|Refusée|Acceptée|Retirée)',txt(h)); return m[1] if c==200 and m else f'HTTP {c}'
sc=lambda i: pre['s']+'/candidatures/'+str(i)
accept=lambda s,i: s.post(sc(i)+'/accepter'); withdraw=lambda s,i: s.post(sc(i)+'/retirer')
def dashboard(r):
    h=r.get('/')[2]; u=re.search(r'href="([^"]*tableau-de-bord)"',h); c,_,h=r.get(u[1]); t=txt(h)
    if V=='C':
        sec=t[t.index('Indicateurs'):]; lab=dict(Brouillon='en brouillon',Soumise='soumises',Publiée='publiées',Pourvue='pourvues')
        return {k:int(re.search('Offres '+v+r' (\d+)',sec)[1]) for k,v in lab.items()},int(re.search(r'Candidatures (\d+)',sec)[1]),re.search(r'(\d+,\d)\s?%',sec)[1]
    cand=re.search(r'id="total-candidatures"[^>]*>(\d+)',h) if V=='A' else re.search(r'id="nombre-candidatures"[^>]*>(\d+)',h) if V=='A2' else re.search(r'quel que soit leur statut (\d+)',t)
    sec=t[t.index('Offres par statut'):]
    return {k:int(re.search(k+r' (\d+)',sec)[1]) for k in('Brouillon','Soumise','Publiée','Pourvue')},int(cand[1]),re.search(r'(\d+,\d) ?\s?%',t)[1]
# ---- helpers
L={}
def who(k):
    if k not in L: L[k]=U(P.get(k,k))
    return L[k]
def published(title,n=1,fil=0,t='t1',lieu='Lyon'):
    i=create(who(t),title,n,fil,lieu); submit(who(t),i); publish(who('r1' if fil==0 else 'r2'),i)
    if ostat(who(t),'t',i)!='Publiée': raise RuntimeError('precondition: offer not published '+title)
    return i
def application(s,title,state,fil=0,n=1,t='t1'):
    o=published(title,n,fil,t); apply(who(s),o); i=cid(who(s),title)
    for a in {'Soumise':[],'En étude':['etudier'],'Retenue':['etudier','retenir']}[state]: treat(who(t),i,a)
    if st(who(s),title)!=[state]: raise RuntimeError(f'precondition: {title} is {st(who(s),title)}')
    return o,i
SC=[]; 
def scenario(n):
    return lambda f: SC.append((n,f))
class Check(list):
    def __call__(s,label,ok,seen=''): s.append((label,bool(ok),str(seen)))
@scenario('R-EF01-01')
def _(c):
    a={k:who(k) for k in('s1','t1','r1')}
    c('student gets student functions',a['s1'].get(pre['s']+'/candidatures')[0]==200)
    c('tutor can create offers',a['t1'].get(pre['t']+'/offres/nouvelle')[0]==200)
    c('head opens dashboard',dashboard(a['r1']))
    c('wrong password refused',not U(P['s1'],'mauvais-mot-de-passe').ok)
    c('two fields and two companies',who('s2').ok and who('t2').ok and who('r2').ok)
@scenario('R-EF02-01')
def _(c):
    o,i=application('s1','Recette privee','Soumise'); x=who('s1b'); h=x.get(sc(i))
    c('not in the other student list','Recette privee' not in mine(x)); c('direct address refused',h[0] in(403,404),h[0]); c('no content shown','Ma lettre de recette' not in h[2] and 'Recette privee' not in h[2])
    c('owner still sees it',who('s1').get(sc(i))[0]==200)
@scenario('R-EF02-02')
def _(c):
    o,i=application('s1','Recette entreprise','Soumise'); x=who('t2'); a=x.get(offer('t',o)); b=x.get(tc(i))
    c('offer not listed','Recette entreprise' not in titles(listing(x,'t'))); c('offer address refused',a[0] in(403,404),a[0]); c('application address refused',b[0] in(403,404),b[0])
    c('no content shown','Recette entreprise' not in a[2]+b[2] and 'Ma lettre de recette' not in b[2]); c('own tutor sees both',who('t1').get(tc(i))[0]==200)
@scenario('R-EF02-03')
def _(c):
    o=create(who('t1'),'Recette filiere'); submit(who('t1'),o); x=who('r2'); a=x.get(offer('r',o)); b=publish(x,o)
    c('not listed','Recette filiere' not in titles(listing(x,'r'))); c('address refused',a[0] in(403,404),a[0]); c('publishing refused',b[0] in(403,404),b[0]); c('offer still submitted',ostat(who('t1'),'t',o)=='Soumise',ostat(who('t1'),'t',o))
@scenario('R-EF03-01')
def _(c):
    t=who('t1'); o=create(t,'Recette creation',2); c('draft after creation',ostat(t,'t',o)=='Brouillon'); edit(t,o,'Recette modifiee')
    c('new title saved','Recette modifiee' in t.get(offer('t',o))[2] and 'Recette modifiee' in titles(listing(t,'t'))); submit(t,o); c('submitted',ostat(t,'t',o)=='Soumise',ostat(t,'t',o))
@scenario('R-EF04-01')
def _(c):
    o=create(who('t1'),'Recette publication'); submit(who('t1'),o); c('student cannot see it before','Recette publication' not in search(who('s1'))); publish(who('r1'),o)
    c('published',ostat(who('r1'),'r',o)=='Publiée',ostat(who('r1'),'r',o)); c('student sees it','Recette publication' in search(who('s1')))
@scenario('R-EF04-02')
def _(c):
    o=create(who('t1'),'Recette refus'); submit(who('t1'),o); r=who('r1'); refuse(r,o,'')
    c('refusal without reason not accepted',ostat(who('t1'),'t',o)=='Soumise',ostat(who('t1'),'t',o)); refuse(r,o,'Motif de recette'); c('back to draft after reason',ostat(who('t1'),'t',o)=='Brouillon',ostat(who('t1'),'t',o))
@scenario('R-EF05-01')
def _(c):
    published('Recette Astronomie',lieu='Quimper'); published('Recette Botanique',lieu='Annecy'); o=create(who('t1'),'Recette Cachee'); submit(who('t1'),o); published('Recette Autre',fil=1)
    s=who('s1'); a=search(s); c('both published offers visible','Recette Astronomie' in a and 'Recette Botanique' in a); c('submitted offer hidden','Recette Cachee' not in a); c('other field hidden','Recette Autre' not in a)
    k=search(s,k='astronomie'); l=search(s,l='annecy'); c('word of the title',k==['Recette Astronomie'],k); c('place',l==['Recette Botanique'],l)
@scenario('R-EF06-01')
def _(c):
    o=published('Recette candidature'); apply(who('s1'),o); c('student sees it submitted',st(who('s1'),'Recette candidature')==['Soumise'],st(who('s1'),'Recette candidature'))
    r=received(who('t1'),o); c('tutor sees one application',len(r)==1,len(r)); c('tutor reads the letter','Ma lettre de recette' in who('t1').get(r[0][0])[2])
@scenario('R-EF06-02')
def _(c):
    o,i=application('s1','Recette double','Soumise'); page=who('s1').get(offer('s',o))[2]; r=apply(who('s1'),o,'Deuxieme lettre')
    c('form no longer offered','/candidater' not in page); c('still one application (student)',st(who('s1'),'Recette double')==['Soumise'],st(who('s1'),'Recette double')); c('still one application (tutor)',len(received(who('t1'),o))==1)
@scenario('R-EF06-03')
def _(c):
    s=who('s1')
    for title,l in mine(s).items():          # start from submitted applications only
        for i,x in l:
            if x=='En étude': withdraw(s,i)
    sub=lambda: sum(x=='Soumise' for l in mine(s).values() for _,x in l)
    off=[published(f'Recette {k}') for k in range(1,7)]; k=0
    while sub()<5: apply(s,off[k]); k+=1
    n=sub(); apply(s,off[5]); c('five submitted before',n==5,n); c('sixth refused',st(s,'Recette 6')==[],st(s,'Recette 6')); c('still five',sub()==5,sub())
@scenario('R-EF07-01')
def _(c):
    o,i=application('s1','Recette retenue','Soumise'); o2,j=application('s1b','Recette refusee','Soumise'); t=who('t1'); treat(t,i,'etudier'); treat(t,j,'etudier')
    c('both under study',cstat(t,tc(i))==cstat(t,tc(j))=='En étude'); treat(t,i,'retenir'); treat(t,j,'refuser')
    c('tutor sees retained and refused',(cstat(t,tc(i)),cstat(t,tc(j)))==('Retenue','Refusée'),(cstat(t,tc(i)),cstat(t,tc(j)))); a=(st(who('s1'),'Recette retenue'),st(who('s1b'),'Recette refusee')); c('students see the same',a==(['Retenue'],['Refusée']),a)
@scenario('R-EF08-01')
def _(c):
    _,i=application('s1','Recette R','Retenue'); application('s1','Recette S','Soumise',t='t2'); application('s1','Recette E','En étude'); s=who('s1'); accept(s,i)
    a=[st(s,'Recette '+x) for x in 'RSE']; c('accepted, both others withdrawn',a==[['Acceptée'],['Retirée'],['Retirée']],a)
@scenario('R-EF08-02')
def _(c):
    x,i=application('s1','Recette X','Retenue',n=1); y,j=application('s2','Recette Y','Retenue',fil=1,n=2); accept(who('s1'),i); accept(who('s2'),j)
    c('both accepted',st(who('s1'),'Recette X')==st(who('s2'),'Recette Y')==['Acceptée']); c('X filled',ostat(who('t1'),'t',x)=='Pourvue',ostat(who('t1'),'t',x)); c('Y still published',ostat(who('t1'),'t',y)=='Publiée',ostat(who('t1'),'t',y))
@scenario('R-EF09-01')
def _(c):
    _,a=application('s1','Recette S','Soumise'); _,b=application('s1','Recette E','En étude'); _,d=application('s1','Recette R','Retenue'); s=who('s1'); withdraw(s,a); withdraw(s,b)
    c('submitted and under study withdrawn',st(s,'Recette S')==st(s,'Recette E')==['Retirée']); page=s.get(sc(d))[2]; withdraw(s,d); c('no button on the retained one','/retirer' not in page); c('retained stays retained',st(s,'Recette R')==['Retenue'],st(s,'Recette R'))
@scenario('R-EF10-01')
def _(c):
    _,i=application('s1','Recette placement','Retenue'); accept(who('s1'),i); published('Recette autre filiere',fil=1)
    n=dict.fromkeys(('Brouillon','Soumise','Publiée','Pourvue'),0); cand=0
    for k in COMPANIES:                       # counted by hand from the tutors' pages
        t=who(k)
        for o in set(re.findall(r'href="[^"]*/offres/(\d+)"',listing(t,'t'))):
            p=txt(t.get(offer('t',o))[2])
            if not re.search(r'Filière (ciblée )?'+FIL[0],p): continue
            n[ostat(t,'t',o)]+=1; cand+=len(set(received(t,o)))
    placed=sum(any(x=='Acceptée' for l in mine(who(s)).values() for _,x in l) for s in STUD1); rate=f'{placed*100/len(STUD1):.1f}'.replace('.',',')
    d=dashboard(who('r1')); c('offers by status',d[0]==n,(d[0],n)); c('applications',d[1]==cand,(d[1],cand)); c('placement rate',d[2]==rate,(d[2],rate))
# ---- change C-01 (recette/v1.1): the deadline is read on the offer page, after the words "date limite"
MOIS=['janvier','février','mars','avril','mai','juin','juillet','août','septembre','octobre','novembre','décembre']
def deadline(page):
    m=re.search(r'(?i)date limite[^0-9]{0,80}?(\d{1,2})/(\d{1,2})/(\d{4})',page)
    if m: return datetime.date(int(m[3]),int(m[2]),int(m[1]))
    m=re.search(r'(?i)date limite[^0-9]{0,80}?(\d{4})-(\d{2})-(\d{2})',page)
    if m: return datetime.date(int(m[1]),int(m[2]),int(m[3]))
    m=re.search(r'(?i)date limite[^0-9]{0,80}?(\d{1,2})(?:er)? ('+'|'.join(MOIS)+r') (\d{4})',page)
    if m: return datetime.date(int(m[3]),MOIS.index(m[2].lower())+1,int(m[1]))
def offers_of(u,role):
    return {i:html.unescape(t).strip() for i,t in re.findall(r'<a[^>]*href="[^"]*/offres/(\d+)"[^>]*>([^<]+)</a>',listing(u,role))}
def expired():                                  # published offers of field 1 whose deadline has passed, seen by its head
    r=who('r1'); out=[]
    for i,t in offers_of(r,'r').items():
        d=deadline(txt(r.get(offer('r',i))[2]))
        if d and d<TODAY and ostat(r,'r',i)=='Publiée': out.append((i,t))
    return out
def tutor_of(o): return next(k for k in COMPANIES if who(k).get(offer('t',o))[0]==200)
if CHG:
    @scenario('R-C01-01')
    def _(c):
        t=who('t1'); o=create(t,'Recette date limite',dl=None); submit(t,o); c('submission without deadline refused',ostat(t,'t',o)=='Brouillon',ostat(t,'t',o))
        edit(t,o,'Recette date limite',dl=YDAY); submit(t,o); c('submission with yesterday refused',ostat(t,'t',o)=='Brouillon',ostat(t,'t',o))
        edit(t,o,'Recette date limite',dl=D30); submit(t,o); c('submission in a month accepted',ostat(t,'t',o)=='Soumise',ostat(t,'t',o))
        d=deadline(txt(t.get(offer('t',o))[2])); c('submitted offer shows the deadline',d==D30,d)
    @scenario('R-C01-02')
    def _(c):
        e=expired(); c('an expired published offer exists',e,e)
        o,title=e[0]; s=next(who(k) for k in STUD1 if title not in mine(who(k)))
        c('not in the list',title not in search(s)); w=title.split()[0]; c('not found by a word of its title',title not in search(s,k=w))
        apply(s,o); c('application refused',st(s,title)==[],st(s,title))
        t=who(tutor_of(o)); d=deadline(txt(t.get(offer('t',o))[2])); c('tutor sees the offer and its deadline',d and d<TODAY,d)
        d=deadline(txt(who('r1').get(offer('r',o))[2])); c('head sees the offer and its deadline',d and d<TODAY,d)
    @scenario('R-C01-03')
    def _(c):
        e=expired(); found=None
        for o,title in e:
            for k in STUD1:
                for i,x in mine(who(k)).get(title,[]):
                    if x in('Soumise','En étude'): found=(o,title,k,i,x)
        c('an expired offer has a submitted or studied application',found,e)
        o,title,k,i,x=found; t=who(tutor_of(o)); r=[j for u,j in received(t,o) if cstat(t,tc(j)) in('Soumise','En étude')]
        if x=='Soumise': treat(t,r[0],'etudier')
        treat(t,r[0],'retenir'); c('tutor retains it',cstat(t,tc(r[0]))=='Retenue',cstat(t,tc(r[0]))); s=who(k)
        c('student sees it retained',st(s,title)==['Retenue'],st(s,title)); accept(s,cid(s,title)); c('student accepts it',st(s,title)==['Acceptée'],st(s,title))
    @scenario('R-C01-04')
    def _(c):
        o=published('Recette ouverte'); s=who('s1'); d=deadline(txt(s.get(offer('s',o))[2])); c('offer shows its deadline',d==D30,d)
        apply(s,o); c('application accepted',st(s,'Recette ouverte')==['Soumise'],st(s,'Recette ouverte'))
res={}
for name,f in SC:
    if ONLY and ONLY not in name: continue
    L.clear(); t0=time.time(); ck=Check()
    p=subprocess.Popen([JAVA,'-jar',JAR],env={**os.environ,'STAGEFLOW_DEMO_PASSWORD':PW,'SERVER_PORT':PORT,'PORT':PORT},stdout=open(OUT+'.log','w'),stderr=subprocess.STDOUT)
    try:
        for _ in range(60):
            if p.poll() is not None: raise RuntimeError('application stopped')
            try:
                if 'StageFlow' in U().get('/connexion')[2]: break
            except Exception: time.sleep(.5)
        time.sleep(2); f(ck)
    except Exception as e: ck('scenario could be run',False,repr(e)[:300])
    finally: p.kill(); p.wait(); time.sleep(.5)
    ok=bool(ck) and all(x[1] for x in ck); res[name]=dict(ok=ok,checks=ck); print('[x]' if ok else '[-]',name,f'{time.time()-t0:.0f}s',flush=True)
    for l,o,seen in ck: print('    ','ok ' if o else 'KO ',l,seen if not o or seen else '')
json.dump(res,open(OUT,'w',encoding='utf8'),ensure_ascii=False,indent=1); print(V,sum(r['ok'] for r in res.values()),'/',len(res))
