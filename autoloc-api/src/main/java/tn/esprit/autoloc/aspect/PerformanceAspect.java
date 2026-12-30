package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Level;
import java.util.logging.Logger;

@Aspect
@Component
public class PerformanceAspect {

    private final Logger logger = Logger.getLogger(getClass().getName());

    // Pointcut : cible toutes les méthodes publiques du package service
    @Around("execution(* tn.esprit.autoloc.service.*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        // Exécution de la méthode cible
        Object result = joinPoint.proceed();

        long end = System.currentTimeMillis();

        // On vérifie si le niveau INFO est activé avant de construire la chaîne
        if (logger.isLoggable(Level.INFO)) {
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = joinPoint.getSignature().getName();
            // Utilisation de String.format
            logger.info(String.format("Temps d'exécution de %s.%s() : %d ms", className, methodName, (end - start)));
        }

        return result;
    }
}
