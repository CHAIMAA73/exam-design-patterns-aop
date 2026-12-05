package ma.enset.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import java.util.Arrays;

@Aspect
public class SecurityAspect {

    @Around("execution(* *(..)) && @annotation(ma.enset.aspects.SecuredBy)")
    public Object verifierAcces(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        SecuredBy securedBy = signature.getMethod().getAnnotation(SecuredBy.class);
        String methode = signature.toShortString();

        if (SecurityContext.getCurrentUser() == null) {
            throw new SecurityException("Accès refusé à " + methode + " : aucun utilisateur authentifié");
        }
        for (String role : securedBy.roles()) {
            if (SecurityContext.hasRole(role)) {
                return joinPoint.proceed();
            }
        }
        throw new SecurityException("Accès refusé à " + methode + " pour " + SecurityContext.getCurrentUser()
                + " : rôle requis " + Arrays.toString(securedBy.roles()));
    }
}