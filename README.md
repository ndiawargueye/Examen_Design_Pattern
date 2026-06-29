# BadWallet System — Examen Design Pattern L3 S2 2026

API de portefeuille électronique avec gestion des dépôts, retraits, transferts et paiements de factures.

## Architecture

```
badwallet-system/
├── badwallet-api/       # Port 8080 — API principale
├── payment-service/     # Port 8081 — Service de facturation
├── docker-compose.yml
└── pom.xml (parent)
```

### Design Patterns implémentés
| Pattern | Localisation |
|---|---|
| **Factory** | `TransactionFactory` — crée les transactions selon le type |
| **Strategy** | `DepositStrategy` — CREDIT_CARD / WALLET_TARGET |
| **Decorator** | `WithdrawFeeDecorator` — calcul des frais (1%, plafond 5000 FCFA) |
| **Observer** | `TransactionEventManager` — notifications + historique |
| **Proxy** | `PaymentServiceProxy` — appels vers payment-service avec logging |
| **Adapter** | `PaymentServiceClient` (Feign) — intégration API externe |
| **Facade** | `WalletFacade` — simplification des opérations |
| **Command** | `DepositCommand`, `WithdrawCommand` |
| **Template Method** | `AbstractTransactionTemplate` |
| **Builder** | Wallet, Transaction, Payment (Lombok @Builder) |
| **Repository** | WalletRepository, TransactionRepository, PaymentRepository |

## Prérequis
- Java 21
- Maven 3.9+
- PostgreSQL 15 (ou Docker)

## Lancement rapide avec Docker

```bash
docker-compose up --build
```

Les services démarrent automatiquement avec leurs bases de données.

## Lancement manuel

### 1. Bases de données PostgreSQL
```sql
CREATE DATABASE badwallet_db;
CREATE DATABASE payment_db;
```

### 2. Payment Service (port 8081)
```bash
cd payment-service
mvn spring-boot:run
```

### 3. BadWallet API (port 8080)
```bash
cd badwallet-api
mvn spring-boot:run
```

## Swagger UI
- BadWallet API : http://localhost:8080/swagger-ui.html
- Payment Service : http://localhost:8081/swagger-ui.html

## Initialisation des données

```http
# Seeder badwallet-api (10 wallets, 100 événements chacun)
POST http://localhost:8080/api/wallets/seed?numWallets=10&eventsPerWallet=100

# Seeder payment-service (factures)
POST http://localhost:8081/api/factures/seed?numWallets=10&facturesPerWallet=5
```

## Endpoints principaux

| Méthode | URL | Description |
|---|---|---|
| POST | `/api/wallets` | Créer un portefeuille |
| GET | `/api/wallets?page=0&size=10` | Lister (paginé) |
| GET | `/api/wallets/{phone}` | Consulter par téléphone |
| GET | `/api/wallets/{phone}/balance` | Solde |
| POST | `/api/wallets/{id}/deposit` | Dépôt |
| POST | `/api/wallets/withdraw` | Retrait |
| POST | `/api/wallets/transfer` | Transfert |
| POST | `/api/wallets/pay` | Payer facture du mois |
| POST | `/api/wallets/pay-factures` | Payer factures spécifiques |
| GET | `/api/wallets/{phone}/transactions` | Historique |
| GET | `/api/external/factures/{code}/current` | Factures en cours |
| GET | `/api/external/factures/{code}/periode` | Factures par période |

## Tests

```bash
# Tests unitaires (badwallet-api)
cd badwallet-api && mvn test

# Tests unitaires (payment-service)
cd payment-service && mvn test
```

## GitFlow — Branches

```
main
└── develop
    ├── feature/wallet-seeder
    ├── feature/wallet-creation
    ├── feature/wallet-listing
    ├── feature/wallet-consultation
    ├── feature/transaction-deposit
    ├── feature/transaction-withdraw
    ├── feature/transaction-transfer
    ├── feature/payment-services
    ├── feature/transaction-history
    └── feature/proxy-factures
```

## Contact
Examen envoyé à : douvewane85@gmail.com  
Objet : **Examen de Design Pattern L3 S2 2026 - Nom Prénom - Classe**
