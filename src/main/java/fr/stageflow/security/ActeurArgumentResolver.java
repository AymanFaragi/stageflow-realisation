package fr.stageflow.security;

import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.UtilisateurRepository;
import org.springframework.core.MethodParameter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Injecte dans les contrôleurs l'utilisateur connecté, relu en base à chaque requête
 * afin que les droits reposent sur des données à jour.
 */
@Component
public class ActeurArgumentResolver implements HandlerMethodArgumentResolver {

    private final UtilisateurRepository utilisateurs;

    public ActeurArgumentResolver(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return Utilisateur.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UtilisateurConnecte principal)) {
            throw new AccessDeniedException("Authentification requise.");
        }
        return utilisateurs.findById(principal.getUtilisateurId())
                .orElseThrow(() -> new AccessDeniedException("Compte inconnu."));
    }
}
