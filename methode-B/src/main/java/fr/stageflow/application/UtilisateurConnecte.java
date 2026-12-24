package fr.stageflow.application;

import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.Utilisateur;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Ce que la session garde de la personne connectée. */
public class UtilisateurConnecte implements UserDetails, CredentialsContainer {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String identifiant;
    private final String nomComplet;
    private final Role role;
    private final Long filiereId;
    private final Long entrepriseId;
    private String motDePasseHache;

    public UtilisateurConnecte(Utilisateur utilisateur) {
        this.id = utilisateur.getId();
        this.identifiant = utilisateur.getIdentifiant();
        this.nomComplet = utilisateur.getPrenom() + " " + utilisateur.getNom();
        this.role = utilisateur.getRole();
        this.filiereId = utilisateur.getFiliere() == null ? null : utilisateur.getFiliere().getId();
        this.entrepriseId = utilisateur.getEntreprise() == null ? null : utilisateur.getEntreprise().getId();
        this.motDePasseHache = utilisateur.getMotDePasseHache();
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public Role getRole() {
        return role;
    }

    public Long getFiliereId() {
        return filiereId;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    @Override
    public String getUsername() {
        return identifiant;
    }

    @Override
    public String getPassword() {
        return motDePasseHache;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /** Appelée par Spring Security après la connexion : le mot de passe haché ne reste pas en session. */
    @Override
    public void eraseCredentials() {
        motDePasseHache = null;
    }
}
