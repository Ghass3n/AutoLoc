# Rapport — Application de Spring AOP

## 1. Mise en place

Le projet utilise Spring Boot 4.1.1. Le starter approprié à cette version est `spring-boot-starter-aspectj` (et non `spring-boot-starter-aop`). Il est déclaré dans `pom.xml` :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aspectj</artifactId>
</dependency>
```

L’activation est faite dans `AutolocApiApplication.java` :

```java
@SpringBootApplication
@EnableAspectJAutoProxy
public class AutolocApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutolocApiApplication.class, args);
    }
}
```

Les trois aspects ciblent les méthodes du package `tn.esprit.autoloc.autolocapi.service` et de ses sous-packages. Aucun code métier des services existants n’a été modifié.

### `LoggingAspect.java`

```java
package tn.esprit.autoloc.autolocapi.config;

import java.util.Arrays;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    private static final String SERVICE_METHODS = "execution(* tn.esprit.autoloc.autolocapi.service..*(..))";

    @Before(SERVICE_METHODS)
    public void logBefore(JoinPoint joinPoint) {
        log.info("[AOP] Debut de {} avec arguments {}",
                joinPoint.getSignature().getName(), Arrays.toString(joinPoint.getArgs()));
    }

    @After(SERVICE_METHODS)
    public void logAfter(JoinPoint joinPoint) {
        log.info("[AOP] Fin de {}", joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = SERVICE_METHODS, returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("[AOP] Retour de {} : {}", joinPoint.getSignature().getName(), result);
    }
}
```

### `PerformanceAspect.java`

```java
package tn.esprit.autoloc.autolocapi.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);
    private static final String SERVICE_METHODS = "execution(* tn.esprit.autoloc.autolocapi.service..*(..))";

    @Around(SERVICE_METHODS)
    public Object measureDuration(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            String methodName = joinPoint.getSignature().getName();
            if (durationMs > 1000) {
                log.warn("[AOP] {} a dure {} ms (seuil : 1000 ms)", methodName, durationMs);
            } else {
                log.info("[AOP] {} a dure {} ms", methodName, durationMs);
            }
        }
    }
}
```

### `ExceptionHandlingAspect.java`

```java
package tn.esprit.autoloc.autolocapi.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);
    private static final String SERVICE_METHODS = "execution(* tn.esprit.autoloc.autolocapi.service..*(..))";

    @AfterThrowing(pointcut = SERVICE_METHODS, throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        log.error("[AOP] Exception dans {} : {}",
                joinPoint.getSignature().getName(), exception.getMessage(), exception);
    }
}
```

## 2. Vérification et journaux réels

La classe de test `ServiceAopTest` utilise une cible de service de test dédiée. Elle appelle une méthode qui retourne normalement, une méthode qui attend plus d’une seconde, puis une méthode qui lève volontairement une `IllegalStateException`. Le scénario exceptionnel est attendu par le test (`assertThrows`), mais l’exception est bien journalisée et propagée.

Commande exécutée :

```powershell
Set-Location 'C:\Users\hmida\IdeaProjects\autoloc-api'
.\mvnw.cmd -Dtest=ServiceAopTest test
```

Extrait exact des logs obtenu lors de cette exécution (horodatages et durée dépendants de l’exécution) :

```text
00:27:08.917 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Debut de success avec arguments [client-1]
00:27:08.923 [main] INFO tn.esprit.autoloc.autolocapi.config.PerformanceAspect -- [AOP] success a dure 0 ms
00:27:08.923 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Retour de success : ok-client-1
00:27:08.923 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Fin de success
00:27:08.923 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Debut de slow avec arguments []
00:27:10.034 [main] WARN tn.esprit.autoloc.autolocapi.config.PerformanceAspect -- [AOP] slow a dure 1107 ms (seuil : 1000 ms)
00:27:10.035 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Retour de slow : slow
00:27:10.035 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Fin de slow
00:27:10.037 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Debut de fail avec arguments []
00:27:10.037 [main] ERROR tn.esprit.autoloc.autolocapi.config.ExceptionHandlingAspect -- [AOP] Exception dans fail : test exception
java.lang.IllegalStateException: test exception
        at tn.esprit.autoloc.autolocapi.service.AopTestSubject.fail(AopTestSubject.java:14)
        ... pile de traces Java émise dans la sortie du test ...
00:27:10.056 [main] INFO tn.esprit.autoloc.autolocapi.config.PerformanceAspect -- [AOP] fail a dure 16 ms
00:27:10.056 [main] INFO tn.esprit.autoloc.autolocapi.config.LoggingAspect -- [AOP] Fin de fail
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

La ligne `... pile de traces Java ...` abrège la stack trace complète, qui figure dans la sortie Maven réelle. L’extrait conserve les messages d’application exactement tels qu’ils ont été imprimés.

### Emplacements pour les captures d’écran

- **[Capture d’écran à insérer — conseil `@Before`, retour normal et `@AfterReturning`]**
- **[Capture d’écran à insérer — avertissement `WARN` au-dessus de 1 000 ms]**
- **[Capture d’écran à insérer — journal `ERROR` de l’exception et fin d’appel]**
- **[Capture d’écran à insérer — résultat Maven `BUILD SUCCESS`]**

## 3. Explication des pointcuts

Un pointcut sélectionne les points d’exécution auxquels un advice doit s’appliquer. Dans `execution`, le motif décrit notamment le type de retour, le type/la classe, le nom de méthode et les paramètres.

### `execution(* tn.esprit.spring.service.*.*(..))`

Sélectionne toute méthode (tout type de retour `*`, tout nom de méthode `*`, tout nombre/type de paramètres `(..)`) déclarée dans une classe directement sous `tn.esprit.spring.service`. Le `*` de la partie package ne descend pas dans les sous-packages. Cette expression ne correspond pas au package réel de ce projet sans adaptation.

### `execution(public * *(..))`

Sélectionne toute méthode publique, sans restriction de classe ou de package, parmi les méthodes susceptibles d’être interceptées par les proxies/aspects configurés.

### `execution(* set*(..))`

Sélectionne toute méthode dont le nom commence par `set`, quel que soit le type de retour, le package/la classe et les paramètres. Cela inclut les setters, mais aussi toute méthode dont le nom débute par `set`.

### `execution(* tn.spring.esponline.productservice.*.*(..))`

Sélectionne toutes les méthodes, quels que soient visibilité, retour et paramètres, des classes directement contenues dans le package `tn.spring.esponline.productservice`. Le package donné est un exemple distinct du package réel de l’application.

## 4. Questions de cours

### Qu’est-ce que l’AOP et quels sont ses avantages ?

L’AOP (programmation orientée aspect) permet de traiter des préoccupations transversales séparément de la logique métier. Un aspect rassemble des conseils et des pointcuts : le pointcut choisit les exécutions, et le conseil (`advice`) exécute un comportement avant, après, autour ou à la suite d’une exception.

Cela réduit la duplication dans les services et centralise des comportements communs, ce qui facilite leur évolution et la lisibilité du code métier. L’AOP ajoute toutefois une couche d’indirection : le flux d’exécution peut être moins évident, et les proxies Spring ont des limites (notamment les appels internes à `this`, qui ne repassent généralement pas par le proxy).

### Quelle est la différence entre `@Before`, `@After` et `@Around` ?

- `@Before` s’exécute avant l’invocation de la méthode cible. Il peut inspecter les arguments, mais ne remplace pas directement le résultat.
- `@After` s’exécute à la fin de l’invocation, qu’elle se termine normalement ou par une exception (sémantique de type `finally`).
- `@Around` enveloppe l’invocation. Il peut décider d’appeler ou non la méthode, modifier les arguments/résultat et exécuter des actions avant et après `proceed()`.

À titre de précision, `@AfterReturning` s’exécute uniquement si la méthode retourne normalement; `@AfterThrowing` s’exécute uniquement si elle lève une exception.

### Quel est le rôle de `ProceedingJoinPoint` dans l’exemple ?

`ProceedingJoinPoint` est fourni à un advice `@Around`. Son appel `proceed()` poursuit la chaîne AOP et invoque la méthode cible. L’exemple renvoie directement l’objet obtenu par `proceed()` afin de préserver le résultat métier. Le bloc `finally` mesure et journalise aussi la durée si la méthode échoue.

### Quelles autres préoccupations transversales peut-on implémenter avec l’AOP, à part la journalisation ?

Gestion des transactions, autorisation/sécurité, métriques et suivi de performance, audit, cache, traçage distribué, contrôle de quota (rate limiting) et politiques de reprise peuvent être mutualisés par AOP selon les besoins du système.

### Que se passe-t-il si la méthode interceptée lève une exception, et comment le gérer avec l’AOP ?

L’exception remonte normalement à l’appelant. Dans ce projet, `@AfterThrowing` la journalise au niveau `ERROR` avec le nom de la méthode et la stack trace, puis laisse l’exception d’origine continuer. `@After` s’exécute également, et `@Around` passe dans son `finally` pour journaliser la durée. Pour la convertir en réponse HTTP, elle doit être traitée par un mécanisme dédié, par exemple un `@ControllerAdvice`; l’aspect de journalisation ne l’avale pas.

## 5. Résultat des tests

La commande complète ` .\mvnw.cmd test ` a également été exécutée après l’ajout de l’AOP. Résultat observé : **2 tests exécutés, 0 échec, 0 erreur, `BUILD SUCCESS`**. Le test de contexte Spring a utilisé la base MySQL configurée dans l’environnement, et le test AOP dédié a validé les conseils sans dépendance à cette base.

