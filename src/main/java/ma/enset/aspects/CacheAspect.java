package ma.enset.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Aspect
// Ordre des aspects : la sécurité est vérifiée en premier, puis LogAspect (qui mesure aussi la durée d'une lecture en cache)
@DeclarePrecedence("ma.enset.aspects.SecurityAspect, ma.enset.aspects.LogAspect, ma.enset.aspects.CacheAspect")
public class CacheAspect {
    // Un cache par objet : objet -> (méthode + arguments -> résultat)
    private final Map<Object, Map<String, Object>> cache = new HashMap<>();

    @Around("execution(* *(..)) && @annotation(ma.enset.aspects.Cachable)")
    public Object cacheResult(ProceedingJoinPoint joinPoint) throws Throwable {
        Object target = joinPoint.getTarget();
        String key = joinPoint.getSignature().toShortString() + Arrays.toString(joinPoint.getArgs());
        Map<String, Object> cacheObjet = cache.computeIfAbsent(target, t -> new HashMap<>());

        if (cacheObjet.containsKey(key)) {
            System.out.println("[@Cachable] Résultat de " + key + " lu depuis le cache");
            return cacheObjet.get(key);
        }
        System.out.println("[@Cachable] Résultat de " + key + " calculé puis mis en cache");
        Object resultat = joinPoint.proceed();
        cacheObjet.put(key, resultat);
        return resultat;
    }

    // Quand une transaction est ajoutée à un agent, son cache n'est plus valable : on le vide
    @After("execution(* ma.enset.agent.Agent.addTransaction(..))")
    public void invaliderCache(JoinPoint joinPoint) {
        Map<String, Object> cacheObjet = cache.remove(joinPoint.getTarget());
        if (cacheObjet != null) {
            System.out.println("[@Cachable] Nouvelle transaction : cache de l'agent invalidé");
        }
    }
}