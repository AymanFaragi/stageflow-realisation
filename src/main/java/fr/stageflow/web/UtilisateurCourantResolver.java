package fr.stageflow.web;

import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.UtilisateurRepository;
import fr.stageflow.security.UtilisateurConnecte;
import fr.stageflow.service.AccesRefuseException;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/** Résout les paramètres annotés {@link UtilisateurCourant}. */
@Component
public class UtilisateurCourantResolver implements HandlerMethodArgumentResolver {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurCourantResolver(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(UtilisateurCourant.class)
                && Utilisateur.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification == null || !(authentification.getPrincipal() instanceof UtilisateurConnecte connecte)) {
            throw new AccesRefuseException("Authentification requise.");
        }
        return utilisateurRepository.findById(connecte.getId())
                .orElseThrow(() -> new AccesRefuseException("Compte inexistant."));
    }
}
