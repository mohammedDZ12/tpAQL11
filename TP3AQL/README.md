# TP3 – Tests d'intégration (Partie 1)

## Structure du projet

```
tp3/
├── pom.xml
└── src/
    ├── main/java/tp3/
    │   ├── ex1/
    │   │   ├── User.java
    │   │   ├── UserRepository.java       (interface)
    │   │   └── UserService.java
    │   ├── ex2/
    │   │   ├── Order.java
    │   │   ├── OrderDao.java             (interface)
    │   │   ├── OrderService.java
    │   │   └── OrderController.java
    │   └── ex3/
    │       ├── Product.java
    │       ├── ProductApiClient.java     (interface)
    │       ├── ProductService.java
    │       ├── ApiException.java
    │       └── DataFormatException.java
    └── test/java/tp3/
        ├── ex1/UserServiceTest.java
        ├── ex2/OrderControllerTest.java
        └── ex3/ProductServiceTest.java
```

## Dépendances

- JUnit 5.10.0
- Mockito 5.5.0 (mockito-core + mockito-junit-jupiter)

## Lancer les tests

```bash
mvn test
```

## Exercice 1 – Interaction simple entre modules

**Classes :** `UserService` ↔ `UserRepository`

**Tests :**
- `getUserById` appelle `findUserById` avec le bon ID
- L'utilisateur retourné est bien celui du repository
- Retourne `null` si l'utilisateur n'existe pas
- Le repository est appelé exactement une fois

## Exercice 2 – Interaction avec Base de Données (Mocks)

**Classes :** `OrderController` → `OrderService` → `OrderDao`

**Tests :**
- `createOrder` dans le controller appelle `OrderService.createOrder` avec la bonne commande
- L'appel se propage jusqu'à `OrderDao.saveOrder`
- Une commande `null` lève `IllegalArgumentException` sans appeler le DAO
- L'objet commande passé au DAO est identique à celui reçu par le controller
- `saveOrder` est appelé exactement une fois

## Exercice 3 – Intégration d'API avec Mocking

**Classes :** `ProductService` → `ProductApiClient`

**Scénarios testés :**
1. **Récupération réussie** – l'API retourne bien le produit attendu
2. **Format incompatible** – `DataFormatException` est propagée
3. **Échec d'appel API** – `ApiException` est propagée (serveur indisponible, timeout)
4. **ID invalide** – `IllegalArgumentException` levée avant tout appel API
5. **Unicité de l'appel** – l'API n'est appelée qu'une seule fois

## Notes

- Les mocks sont créés via l'annotation `@Mock` de Mockito et l'extension `MockitoExtension`
- On utilise `verify()` pour s'assurer que les méthodes sont appelées avec les bons arguments
- Les exceptions custom (`ApiException`, `DataFormatException`) permettent de distinguer
  clairement les types d'erreurs côté API
