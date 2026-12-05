package ma.enset.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class LogAspect {

    // execution(...) : on intercepte l'exécution de la méthode annotée (et pas chaque appel)
    @Around("execution(* *(..)) && @annotation(ma.enset.aspects.Log)")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        Object resultat = joinPoint.proceed();
        long fin = System.nanoTime();
        System.out.println("[@Log] " + joinPoint.getSignature().toShortString()
                + " exécutée en " + (fin - debut) / 1_000_000.0 + " ms");
        return resultat;
    }
}