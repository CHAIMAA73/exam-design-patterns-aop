# Examen – Design Patterns et Programmation Orientée Aspect

**Réalisé par :** Chaimaa Zandar – GLSID3, ENSET Mohammedia
**Encadrant :** Pr. Mohamed YOUSSFI

---

## Sommaire

1. [Énoncé](#1-énoncé)
2. [Structure du projet](#2-structure-du-projet)
3. [Q1 – Diagramme de classes](#3-q1--diagramme-de-classes)
4. [Q2 – Classe Transaction (Builder)](#4-q2--classe-transaction-builder)
5. [Q3 – Classe Agent (Observer et Strategy)](#5-q3--classe-agent-observer-et-strategy)
6. [Q4 – Classe Container (Singleton et Adapter)](#6-q4--classe-container-singleton-et-adapter)
7. [Q5 – Patterns supplémentaires proposés](#7-q5--patterns-supplémentaires-proposés)
8. [Q6 – Aspects techniques](#8-q6--aspects-techniques)
9. [Conclusion](#9-conclusion)

---

## 1. Énoncé

L'application gère des **conteneurs d'agents**. Chaque agent, défini par son nom, gère un ensemble de **transactions** (id, date, montant, type Vente ou Achat). Les exigences sont les suivantes :
- les transactions sont créées avec le pattern **Builder** ;
- un agent peut **souscrire** chez d'autres agents pour devenir leur observateur. À chaque ajout de transaction, les abonnés sont **notifiés** par un évènement (nom de l'agent + transaction) ;
- pour traiter une notification, l'agent utilise une **stratégie**, modifiable à l'exécution : stratégie par défaut, **ScoringStrategy** (solde), **HistoryStrategy** (historique), et d'autres de manière extensible ;
- le **conteneur** gère une `HashMap` d'agents, existe en **instance unique**, et délègue son affichage à des afficheurs via une interface standard **HDMI**. Une solution doit être prévue pour les afficheurs **VGA** ;
- trois **aspects** techniques : `@Log`, `@Cachable` et `@SecuredBy(roles = {...})`.

## 2. Structure du projet

Projet Maven compilé avec **AspectJ** (`aspectj-maven-plugin`, compilation par `ajc`).

```
exam-design-patterns-aop
├── pom.xml
├── captures
└── src/main/java/ma/enset
    ├── transaction
    │   ├── TransactionType.java          (enum VENTE / ACHAT)
    │   └── Transaction.java              (+ TransactionBuilder interne)
    ├── agent
    │   ├── Observable.java               (interface)
    │   ├── Observer.java                 (interface)
    │   ├── NotificationEvent.java        (évènement de notification)
    │   └── Agent.java
    ├── strategy
    │   ├── NotificationStrategy.java     (interface)
    │   ├── DefaultStrategy.java
    │   ├── ScoringStrategy.java
    │   └── HistoryStrategy.java
    ├── container
    │   └── Container.java                (Singleton)
    ├── display
    │   ├── Hdmi.java                     (interface standard)
    │   ├── EcranHdmi.java
    │   ├── VideoProjecteurHdmi.java
    │   ├── EcranVga.java                 (afficheur non HDMI)
    │   └── VgaHdmiAdapter.java           (Adapter)
    ├── aspects
    │   ├── Log.java / LogAspect.java
    │   ├── Cachable.java / CacheAspect.java
    │   ├── SecuredBy.java / SecurityAspect.java
    │   └── SecurityContext.java
    ├── MainTransaction.java              (test Q2)
    ├── MainAgent.java                    (test Q3)
    ├── MainContainer.java                (test Q4)
    └── MainAspects.java                  (test Q6)
```

## 3. Q1 – Diagramme de classes

### 3.1 Modèle métier et design patterns

```mermaid
classDiagram
    direction LR
    class TransactionType {
        <<enumeration>>
        VENTE
        ACHAT
    }
    class Transaction {
        -String id
        -LocalDate date
        -double montant
        -TransactionType type
        -Transaction()
        +builder()$ TransactionBuilder
    }
    class TransactionBuilder {
        -Transaction transaction
        +id(String) TransactionBuilder
        +date(LocalDate) TransactionBuilder
        +montant(double) TransactionBuilder
        +type(TransactionType) TransactionBuilder
        +build() Transaction
    }
    class Observable {
        <<interface>>
        +subscribe(Observer) void
        +unsubscribe(Observer) void
        +notifyObservers(NotificationEvent) void
    }
    class Observer {
        <<interface>>
        +update(NotificationEvent) void
    }
    class NotificationEvent {
        -String agentName
        -Transaction transaction
    }
    class Agent {
        -String name
        -List~Transaction~ transactions
        -List~Observer~ observers
        -NotificationStrategy strategy
        +addTransaction(Transaction) void
        +setStrategy(NotificationStrategy) void
        +afficher() void
        +getMaxTransaction() Transaction
    }
    class NotificationStrategy {
        <<interface>>
        +process(String, NotificationEvent) void
    }
    class DefaultStrategy
    class ScoringStrategy {
        -double solde
    }
    class HistoryStrategy {
        -List~NotificationEvent~ history
    }
    class Container {
        -Container instance$
        -Map~String,Agent~ agents
        -List~Hdmi~ afficheurs
        -Container()
        +getInstance()$ Container
        +addAgent(Agent) void
        +removeAgent(String) void
        +findAgent(String) Agent
        +brancher(Hdmi) void
        +afficher() void
    }
    class Hdmi {
        <<interface>>
        +display(String) void
    }
    class EcranHdmi
    class VideoProjecteurHdmi
    class EcranVga {
        +print(byte[]) void
    }
    class VgaHdmiAdapter {
        -EcranVga ecranVga
        +display(String) void
    }

    Transaction --> TransactionType
    Transaction *-- TransactionBuilder : classe interne
    Observable <|.. Agent
    Observer <|.. Agent
    Agent o--> "*" Observer : abonnés
    Agent o--> "*" Transaction
    Agent ..> NotificationEvent : notifie
    NotificationEvent --> Transaction
    Agent --> NotificationStrategy : stratégie
    NotificationStrategy <|.. DefaultStrategy
    NotificationStrategy <|.. ScoringStrategy
    NotificationStrategy <|.. HistoryStrategy
    Container o--> "*" Agent
    Container o--> "*" Hdmi : afficheurs
    Hdmi <|.. EcranHdmi
    Hdmi <|.. VideoProjecteurHdmi
    Hdmi <|.. VgaHdmiAdapter
    VgaHdmiAdapter --> EcranVga : adapte
```

**Design patterns utilisés :**
| Pattern | Catégorie | Classes | Rôle dans l'application |
|---|---|---|---|
| **Builder** | Création | `Transaction`, `TransactionBuilder` | Créer une transaction de façon lisible, avec validation dans `build()` |
| **Observer** | Comportement | `Observable`, `Observer`, `Agent`, `NotificationEvent` | Notifier les agents abonnés à chaque nouvelle transaction |
| **Strategy** | Comportement | `NotificationStrategy`, `DefaultStrategy`, `ScoringStrategy`, `HistoryStrategy` | Changer à l'exécution la façon de traiter une notification |
| **Singleton** | Création | `Container` | Garantir une instance unique du conteneur |
| **Adapter** | Structure | `Hdmi`, `VgaHdmiAdapter`, `EcranVga` | Brancher un afficheur VGA sur l'interface standard HDMI |

### 3.2 Aspects techniques

```mermaid
classDiagram
    class Log {
        <<annotation>>
    }
    class Cachable {
        <<annotation>>
    }
    class SecuredBy {
        <<annotation>>
        +roles() String[]
    }
    class LogAspect {
        <<aspect>>
        +log(ProceedingJoinPoint) Object
    }
    class CacheAspect {
        <<aspect>>
        -Map cache
        +cacheResult(ProceedingJoinPoint) Object
        +invaliderCache(JoinPoint) void
    }
    class SecurityAspect {
        <<aspect>>
        +verifierAcces(ProceedingJoinPoint) Object
    }
    class SecurityContext {
        -String currentUser$
        +authenticate(String, String)$ void
        +logout()$ void
        +hasRole(String)$ boolean
    }
    LogAspect ..> Log : intercepte
    CacheAspect ..> Cachable : intercepte
    SecurityAspect ..> SecuredBy : intercepte
    SecurityAspect ..> SecurityContext : utilise
```

## 4. Q2 – Classe Transaction (Builder)

Le constructeur de `Transaction` est **privé** : une transaction ne peut être créée qu'avec le builder. Chaque méthode du `TransactionBuilder` remplit un attribut et **retourne `this`**, ce qui permet d'enchaîner les appels. La méthode `build()` **valide** les données (id et type obligatoires, montant strictement positif) et met la date du jour par défaut.

```java
Transaction t1 = Transaction.builder()
        .id("T1")
        .date(LocalDate.of(2026, 12, 1))
        .montant(1500)
        .type(TransactionType.VENTE)
        .build();
```

```java
public Transaction build() {
    if (transaction.id == null || transaction.id.isBlank()) {
        throw new IllegalStateException("L'id de la transaction est obligatoire");
    }
    if (transaction.type == null) {
        throw new IllegalStateException("Le type de la transaction (VENTE ou ACHAT) est obligatoire");
    }
    if (transaction.montant <= 0) {
        throw new IllegalStateException("Le montant doit être strictement positif");
    }
    if (transaction.date == null) {
        transaction.date = LocalDate.now();
    }
    return transaction;
}
```

![Test Transaction](captures/q2-transaction.png)

*Figure 1 : Création de transactions avec le Builder et validation des données*

## 5. Q3 – Classe Agent (Observer et Strategy)

### 5.1 Observer : souscription et notification
Un agent est à la fois **observable** (il notifie ses abonnés) et **observateur** (il reçoit les notifications des agents chez lesquels il a souscrit). À chaque ajout de transaction, il envoie un `NotificationEvent` contenant **son nom** et **la transaction ajoutée**.

```java
public void addTransaction(Transaction transaction) {
    transactions.add(transaction);
    notifyObservers(new NotificationEvent(name, transaction));
}

@Override
public void notifyObservers(NotificationEvent event) {
    for (Observer observer : observers) {
        observer.update(event);
    }
}
```

### 5.2 Strategy : traitement de la notification
La mise à jour est **déléguée à la stratégie courante**. L'agent utilise `DefaultStrategy` par défaut, et peut en changer à l'exécution avec `setStrategy()`.

```java
private NotificationStrategy strategy = new DefaultStrategy();

@Override
public void update(NotificationEvent event) {
    strategy.process(name, event);
}
```

- **DefaultStrategy** : affiche la notification reçue ;
- **ScoringStrategy** : calcule un solde, en ajoutant le montant d'une **vente** et en retranchant celui d'un **achat** ;
- **HistoryStrategy** : garde l'historique des notifications reçues.

La solution est **extensible** : une nouvelle stratégie implémente simplement `NotificationStrategy`, sans modifier la classe `Agent` (principe Open/Closed).

### 5.3 Opérations classiques
- `afficher()` : affiche le nom de l'agent et ses transactions ;
- `getMaxTransaction()` : retourne la transaction de plus grand montant.

```java
public Transaction getMaxTransaction() {
    return transactions.stream()
            .max(Comparator.comparingDouble(Transaction::getMontant))
            .orElse(null);
}
```

**Test :** Agent2 et Agent3 souscrivent chez Agent1. Avec la stratégie par défaut, les deux reçoivent T1. Ensuite, Agent2 passe à **ScoringStrategy** (+3000 − 500 = **2500**), et Agent3 à **HistoryStrategy**. Après le désabonnement d'Agent3, seul Agent2 reçoit T4 (solde **2300**). La plus grande transaction d'Agent1 est **T2 (3000)**.

![Test Agent](captures/q3-agent.png)

*Figure 2 : Souscription, notification, changement de stratégie à l'exécution, affichage et transaction maximale*

## 6. Q4 – Classe Container (Singleton et Adapter)

### 6.1 Singleton et gestion des agents
Le conteneur gère une `HashMap<String, Agent>` (clé : nom de l'agent), avec les opérations d'**ajout**, de **suppression** et de **recherche**. Il existe en **instance unique** : son constructeur est privé, et `getInstance()` est `synchronized` pour éviter que deux threads créent chacun une instance.

```java
private static Container instance;
private final Map<String, Agent> agents = new HashMap<>();

private Container() {
}

public static synchronized Container getInstance() {
    if (instance == null) {
        instance = new Container();
    }
    return instance;
}
```

### 6.2 Affichage via HDMI et Adapter pour VGA
Le conteneur **délègue l'affichage** de son état à des afficheurs qui implémentent l'interface standard `Hdmi`. Tout afficheur HDMI peut être branché avec `brancher()`.

Un `EcranVga` n'implémente pas `Hdmi` : il possède sa propre méthode `print(byte[])`. La solution est le pattern **Adapter** : `VgaHdmiAdapter` implémente `Hdmi` et convertit l'appel `display(String)` en appel `print(byte[])`.

```java
public class VgaHdmiAdapter implements Hdmi {
    private final EcranVga ecranVga;

    public VgaHdmiAdapter(EcranVga ecranVga) {
        this.ecranVga = ecranVga;
    }

    @Override
    public void display(String content) {
        ecranVga.print(content.getBytes());
    }
}
```

```java
container.brancher(new EcranHdmi());
// container.brancher(new EcranVga());   // ERREUR : EcranVga n'implémente pas Hdmi
container.brancher(new VgaHdmiAdapter(new EcranVga()));
```

![Test Container](captures/q4-container.png)

*Figure 3 : Instance unique du conteneur, gestion des agents et affichage sur des écrans HDMI et VGA*

## 7. Q5 – Patterns supplémentaires proposés

| Pattern | Catégorie | Utilisation proposée dans l'application |
|---|---|---|
| **Factory Method** | Création | Créer les stratégies (`StrategyFactory.create("scoring")`) ou les afficheurs à partir d'un nom, par exemple lu depuis un fichier de configuration, sans `new` dans le code client |
| **Composite** | Structure | Regrouper des agents en **groupes d'agents** traités comme un seul agent (afficher un groupe, calculer la transaction maximale de tout un groupe) |
| **Decorator** | Structure | Ajouter dynamiquement des fonctionnalités à une stratégie, par exemple une stratégie qui **filtre** les notifications (montant minimum) avant de déléguer à `ScoringStrategy` |
| **Proxy** | Structure | Contrôler l'accès au conteneur (sécurité, journalisation, chargement paresseux). C'est d'ailleurs le principe utilisé par Spring AOP pour appliquer les aspects |
| **Memento** | Comportement | Sauvegarder et restaurer l'état d'un agent (ses transactions) pour pouvoir **annuler** des opérations |
| **Command** | Comportement | Représenter chaque opération (ajout de transaction, souscription) par un objet, pour garder un journal des opérations et permettre l'annulation |
| **Prototype** | Création | **Cloner** une transaction existante pour créer rapidement une transaction similaire (même type et même montant, avec un nouvel id) |

## 8. Q6 – Aspects techniques

Les aspects sont écrits avec **AspectJ** (annotations `@Aspect`) et tissés **à la compilation** par `ajc`. Le code métier ne contient aucune ligne de journalisation, de cache ou de sécurité : il porte seulement les annotations.

L'ordre d'exécution des aspects est fixé avec `@DeclarePrecedence` : **sécurité**, puis **journalisation**, puis **cache**.
```java
@DeclarePrecedence("ma.enset.aspects.SecurityAspect, ma.enset.aspects.LogAspect, ma.enset.aspects.CacheAspect")
```

### 8.1 Aspect de journalisation `@Log`
L'aspect `LogAspect` mesure et affiche la **durée d'exécution** de chaque méthode annotée par `@Log` (`addTransaction`, `getMaxTransaction`, `addAgent`, `afficher`).

```java
@Around("execution(* *(..)) && @annotation(ma.enset.aspects.Log)")
public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
    long debut = System.nanoTime();
    Object resultat = joinPoint.proceed();
    long fin = System.nanoTime();
    System.out.println("[@Log] " + joinPoint.getSignature().toShortString()
            + " exécutée en " + (fin - debut) / 1_000_000.0 + " ms");
    return resultat;
}
```

![Aspect Log](captures/q6a-log.png)

*Figure 4 : Durée d'exécution des méthodes annotées par @Log*

### 8.2 Aspect de cache `@Cachable`
L'aspect `CacheAspect` est appliqué à `getMaxTransaction()`. Au premier appel, le résultat est **calculé puis mis en cache**. Aux appels suivants, il est **lu depuis le cache**, sans exécuter la méthode. Quand une transaction est ajoutée à l'agent, son cache est **invalidé**, pour ne jamais retourner un résultat dépassé.

```java
@Around("execution(* *(..)) && @annotation(ma.enset.aspects.Cachable)")
public Object cacheResult(ProceedingJoinPoint joinPoint) throws Throwable {
    Object target = joinPoint.getTarget();
    String key = joinPoint.getSignature().toShortString() + Arrays.toString(joinPoint.getArgs());
    Map<String, Object> cacheObjet = cache.computeIfAbsent(target, t -> new HashMap<>());
    if (cacheObjet.containsKey(key)) {
        return cacheObjet.get(key);
    }
    Object resultat = joinPoint.proceed();
    cacheObjet.put(key, resultat);
    return resultat;
}

@After("execution(* ma.enset.agent.Agent.addTransaction(..))")
public void invaliderCache(JoinPoint joinPoint) {
    cache.remove(joinPoint.getTarget());
}
```

![Aspect Cachable](captures/q6b-cachable.png)

*Figure 5 : Mise en cache de la transaction maximale et invalidation après l'ajout d'une transaction*

### 8.3 Aspect de sécurité `@SecuredBy(roles = {...})`
`SecurityContext` contient les utilisateurs (username, mot de passe, rôles) et l'utilisateur connecté. L'aspect `SecurityAspect` vérifie, avant chaque méthode annotée, qu'un utilisateur est **authentifié** et qu'il possède **l'un des rôles requis**. Sinon, il lève une `SecurityException` et la méthode n'est pas exécutée.

```java
@SecuredBy(roles = {"ADMIN"})
public void addAgent(Agent agent) { ... }

@SecuredBy(roles = {"USER", "ADMIN"})
public void afficher() { ... }
```

```java
@Around("execution(* *(..)) && @annotation(ma.enset.aspects.SecuredBy)")
public Object verifierAcces(ProceedingJoinPoint joinPoint) throws Throwable {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    SecuredBy securedBy = signature.getMethod().getAnnotation(SecuredBy.class);
    if (SecurityContext.getCurrentUser() == null) {
        throw new SecurityException("Accès refusé : aucun utilisateur authentifié");
    }
    for (String role : securedBy.roles()) {
        if (SecurityContext.hasRole(role)) {
            return joinPoint.proceed();
        }
    }
    throw new SecurityException("Accès refusé : rôle requis " + Arrays.toString(securedBy.roles()));
}
```

**Test :** sans authentification, l'accès est refusé. Un mauvais mot de passe est rejeté. `user1` (USER) peut afficher le conteneur mais pas ajouter d'agent. `admin` (ADMIN) peut ajouter et supprimer des agents.

![Aspect SecuredBy](captures/q6c-securedby.png)

*Figure 6 : Contrôle d'accès par authentification et par rôles avec @SecuredBy*

## 9. Conclusion

Cette application combine plusieurs design patterns, chacun répondant à une exigence précise : le **Builder** pour créer les transactions, l'**Observer** pour notifier les agents abonnés, la **Strategy** pour traiter les notifications de façon interchangeable et extensible, le **Singleton** pour le conteneur unique, et l'**Adapter** pour brancher un afficheur VGA sur l'interface HDMI.

La programmation orientée aspect avec AspectJ a permis d'ajouter la **journalisation**, le **cache** et la **sécurité** sans modifier le code métier : il suffit d'annoter les méthodes concernées. Le code reste ainsi simple, modulaire et facile à faire évoluer.
