package fr.stageflow.security;

import fr.stageflow.domain.Utilisateur;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/** Principal Spring Security : ne conserve que l'identité, jamais l'entité JPA. */
public class UtilisateurConnecte implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String identifiant;
    private final String empreinte;
    private final String nomComplet;
    private final String libelleRole;
    private final List<GrantedAuthority> autorisations;

    public UtilisateurConnecte(Utilisateur utilisateur) {
        this.id = utilisateur.getId();
        this.identifiant = utilisateur.getIdentifiant();
        this.empreinte = utilisateur.getEmpreinteMotDePasse();
        this.nomComplet = utilisateur.getNomComplet();
        this.libelleRole = utilisateur.getRole().getLibelle();
        this.autorisations = List.of(new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().name()));
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getLibelleRole() {
        return libelleRole;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return autorisations;
    }

    @Override
    public String getPassword() {
        return empreinte;
    }

    @Override
    public String getUsername() {
        return identifiant;
    }
}
