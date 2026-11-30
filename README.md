# Banking System (CSE202 – OOAD with Java)

Layered JavaFX + JDBC (H2) application.

| Layer | Package | Responsibility |
|-------|---------|----------------|
| Boundary | `bank.view` | JavaFX screens (LoginView, RegisterView, DashboardView) – no business logic |
| Control | `bank.controller` | LoginController, CustomerController, AccountController – validate input, orchestrate |
| Entity / core model | `bank.model` | Customer, Account (abstract), SavingsAccount, InvestmentAccount, ChequeAccount, Transaction, InterestBearing, AccountFactory |
| Persistence | `bank.persistence` | Database (schema), CustomerDAO, AccountDAO, TransactionDAO (JDBC CRUD) |

OOP principles: abstraction (`Account`), inheritance, interface (`InterestBearing`), polymorphism (`withdraw`, `payInterest`),
overriding (`withdraw`, `getType`), overloading (`Account.deposit(double)` / `deposit(double,String)`), encapsulation, factory pattern.

## Run
```bash
mvn test            # integration tests (in-memory H2, no GUI needed)
mvn javafx:run      # launch the GUI (needs a display – see below)
```
On first launch 10 sample customers are inserted (usernames `user1`..`user10`, password `password1`).
Database file: `./data/bank.mv.db`.

**GitHub Codespaces:** the GUI needs a desktop. Add the `desktop-lite` feature to your devcontainer
(`"features": {"ghcr.io/devcontainers/features/desktop-lite:1": {}}`), open port 6080 and run `mvn javafx:run`.
Requires JDK 17+ and Maven.
