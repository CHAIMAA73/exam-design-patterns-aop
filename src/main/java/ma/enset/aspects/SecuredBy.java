package ma.enset.aspects;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Seuls les utilisateurs authentifiés ayant l'un des rôles indiqués peuvent exécuter la méthode
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SecuredBy {
    String[] roles();
}