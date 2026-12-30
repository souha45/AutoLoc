package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private final Logger logger = Logger.getLogger(getClass().getName());

    // Pointcut avec ".." pour inclure les sous-packages si besoin
    @Before("execution(* tn.esprit.autoloc.repository..*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        // On prend le type déclarant au lieu de l'instance cible (proxy)
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        logger.info(String.format("Début - Classe: %s, Méthode: %s", className, methodName));
    }

    @After("execution(* tn.esprit.autoloc.repository..*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        logger.info(String.format("Fin - Classe: %s, Méthode: %s", className, methodName));
    }
}