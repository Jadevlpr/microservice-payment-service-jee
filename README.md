# Payments Microservice — Jakarta EE

Service de paiement simulé pour le TP MSOA E-commerce. Il respecte les routes du dépôt frontend et écoute sur la racine `/api/payments` lorsqu'il est déployé sous le nom `ROOT.war`.

## Fonctions

- `GET /api/payments` — liste les paiements enregistrés.
- `GET /api/payments/order/{orderId}` — retourne le paiement associé à une commande.
- `POST /api/payments` — vérifie la commande auprès de Orders, simule un paiement, puis demande à Orders de passer la commande à `PAID`.
- SQLite conserve les paiements dans `data/payments.db` par défaut.
- Une contrainte unique empêche de créer plusieurs paiements pour la même commande.
- CORS autorise `http://localhost:5173` et `http://127.0.0.1:5173` par défaut.

Le service ne traite aucun paiement bancaire réel. Il n'accepte pas un montant provenant du navigateur : le montant est lu depuis `GET {ORDERS_URL}/api/orders/{orderId}`.

## Prérequis

- JDK 17 ou plus récent.
- Maven 3.9+.
- Un runtime compatible Jakarta EE 10 (par exemple WildFly).
- Le service Orders lancé et disponible sur le port 8084.

Jakarta REST 3.1 fait partie de Jakarta EE 10 et requiert Java 11 ou supérieur. Le projet compile avec Java 17 pour rester compatible avec les runtimes Jakarta EE 10 courants.

## Compiler

Depuis le dossier du projet :

```powershell
mvn clean package
```

Le livrable est `target/ROOT.war`. Dépose ce fichier dans le dossier `standalone/deployments` de WildFly.

Configure WildFly pour écouter sur le port 8085, puis démarre-le. La base et l'URL d'Orders sont configurables avec les variables suivantes :

```powershell
$env:ORDERS_URL = 'http://localhost:8084'
$env:PAYMENT_DB_PATH = 'C:/Users/dell/eclipse-workspace/payment-data/payments.db'
$env:CORS_ORIGINS = 'http://localhost:5173,http://127.0.0.1:5173'
```

Les variables doivent être définies dans le terminal qui démarre WildFly. Les routes seront disponibles sur `http://localhost:8085/api/payments`.

## Exemple de paiement

```powershell
$body = '{"orderId":"order-123","method":"CARD"}'
Invoke-RestMethod -Uri 'http://localhost:8085/api/payments' `
  -Method Post -ContentType 'application/json' -Body $body
```

La commande doit exister dans Orders. Le service Payments lit `id`, `total` et `status` à partir de la réponse d'Orders. Il envoie ensuite `PATCH /api/orders/{id}/status` avec `{"status":"PAID"}`. Le paiement renvoyé contient `id`, `orderId`, `amount`, `method`, `status` et `createdAt`.

## Erreurs principales

- `400` : requête invalide ou montant nul/négatif.
- `404` : commande inexistante ou paiement absent.
- `409` : paiement déjà créé ou commande déjà payée.
- `502` : Orders indisponible ou appel interservice non confirmé.
- `500` : erreur interne de base de données.

Le format d'erreur est `{"message":"...","status":400}`.

## Intégration React

Dans `src/config/backend.js`, configurer `PAYMENTS: "rest"` et conserver l'URL du service sur `http://localhost:8085`. Les pages et composants React ne sont pas modifiés.

## Limite de cohérence à documenter

Il n'existe pas de transaction distribuée entre Payments et Orders. Si Orders ne confirme pas le `PATCH`, le paiement local est marqué `FAILED` et l'API retourne une erreur. Une reprise automatique et l'idempotence avancée pourront être ajoutées dans les labs de communication.
