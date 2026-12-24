package fr.stageflow.security;

import fr.stageflow.domain.Utilisateur;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/**
 * Principal Spring Security : ne conserve que l'identité et le rôle, les données métier
 * étant relues en base à chaque requête.
 */
public class UtilisateurConnecte implements UserDetails, CredentialsContainer {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long utilisateurId;
    private final String identifiant;
    private String empreinte;
    private final String nomComplet;
    private final String role;

    public UtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurId = utilisateur.getId();
        this.identifiant = utilisateur.getIdentifiant();
        this.empreinte = utilisateur.getEmpreinteMotDePasse();
        this.nomComplet = utilisateur.getNomComplet();
        this.role = utilisateur.getRole().name();
    }

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return empreinte;
    }

    @Override
    public String getUsername() {
        return identifiant;
    }

    /**
     * L'empreinte n'est pas conservée en session une fois l'authentification réussie.
     */
    @Override
    public void eraseCredentials() {
        empreinte = null;
    }
}
