# Design Documentation: Banking Management System

## 1. Purpose and scope

A console-based banking system written in Java that demonstrates object-oriented design. It supports opening accounts, depositing, withdrawing, transferring, checking balances, viewing transaction history, and month-end processing (interest and fees). Data is held in memory; persistence is out of scope.

## 2. Requirements

| ID | Requirement | Implemented in |
|----|-------------|----------------|
| FR-1 | Open a savings or current account for a customer | `BankService.openSavingsAccount / openCurrentAccount` |
| FR-2 | Deposit money (amount > 0) | `Account.deposit` |
| FR-3 | Withdraw money within account rules | `Account.withdraw`, `availableToWithdraw()` |
| FR-4 | Check balance | `Account.getBalance`, `BankService.checkBalance` |
| FR-5 | View transaction history / statement | `Account.getTransactionHistory`, `getStatement` |
| FR-6 | Transfer between accounts | `BankService.transfer` |
| FR-7 | Apply interest (savings) and fees (current) | `Account.applyMonthEnd` (overridden) |
| NFR-1 | Exact money arithmetic | `BigDecimal`, scale 2, `HALF_UP` |
| NFR-2 | Clear, typed error handling | `BankException` hierarchy |
| NFR-3 | History cannot be tampered with | Immutable `Transaction`, unmodifiable list |

## 3. Class diagram

```mermaid
classDiagram
    direction TB

    class Transactable {
        <<interface>>
        +deposit(BigDecimal) void
        +withdraw(BigDecimal) void
        +getBalance() BigDecimal
    }
    class StatementProvider {
        <<interface>>
        +getTransactionHistory() List~Transaction~
        +getStatement() String
    }
    class Account {
        <<abstract>>
        -String accountNumber
        -Customer owner
        -BigDecimal balance
        -List~Transaction~ history
        +getAccountType()* String
        +availableToWithdraw()* BigDecimal
        +applyMonthEnd()* void
        +deposit(BigDecimal) void
        +deposit(BigDecimal, String) void
        +withdraw(BigDecimal) void
        +transferOut(BigDecimal, String) void
        +transferIn(BigDecimal, String) void
        #credit(BigDecimal, TransactionType, String) void
        #debit(BigDecimal, TransactionType, String) void
    }
    class SavingsAccount {
        +MINIMUM_BALANCE BigDecimal
        -ANNUAL_RATE BigDecimal
    }
    class CurrentAccount {
        -OVERDRAFT_LIMIT BigDecimal
        -MONTHLY_FEE BigDecimal
    }
    class Customer {
        -String customerId
        -String name
        -String email
        -String phone
    }
    class Transaction {
        <<immutable>>
        -long id
        -LocalDateTime timestamp
        -TransactionType type
        -BigDecimal amount
        -BigDecimal balanceAfter
        -String description
    }
    class TransactionType {
        <<enumeration>>
        DEPOSIT
        WITHDRAWAL
        TRANSFER_IN
        TRANSFER_OUT
        INTEREST
        FEE
    }
    class BankService {
        <<interface>>
        +openSavingsAccount() Account
        +openCurrentAccount() Account
        +deposit() void
        +withdraw() void
        +transfer() void
        +checkBalance() BigDecimal
        +getTransactionHistory() List~Transaction~
        +applyMonthEnd() void
    }
    class BankServiceImpl {
        -Map~String, Account~ accounts
    }
    class BankException {
        <<exception>>
    }
    class InsufficientFundsException
    class InvalidAmountException
    class AccountNotFoundException
    class Main
    class Demo

    Transactable <|.. Account
    StatementProvider <|.. Account
    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    Account "1" o-- "1" Customer : owner
    Account "1" *-- "0..*" Transaction : history
    Transaction --> TransactionType
    BankService <|.. BankServiceImpl
    BankServiceImpl "1" o-- "0..*" Account
    BankException <|-- InsufficientFundsException
    BankException <|-- InvalidAmountException
    BankException <|-- AccountNotFoundException
    Main ..> BankService
    Demo ..> BankService
```

## 4. OOP concepts mapped to the code

| Concept | Where it appears |
|---------|------------------|
| **Classes and objects** | `Customer`, `Transaction`, `SavingsAccount`, `CurrentAccount`, `BankServiceImpl` |
| **Constructors** | `Account(String, Customer, BigDecimal)` validates input; subclasses chain with `super(...)`; `SavingsAccount` checks its opening minimum through a static helper inside the `super(...)` call |
| **Encapsulation** | All fields `private`; balance changes only through `credit/debit`; `getTransactionHistory()` returns an unmodifiable view |
| **Inheritance** | `Account` → `SavingsAccount`, `CurrentAccount`; `BankException` → three specific exceptions |
| **Abstraction** | `Account` is abstract with three abstract methods; `BankService` hides storage details |
| **Interfaces** | `Transactable`, `StatementProvider`, `BankService` (an account implements two interfaces) |
| **Polymorphism / overriding** | `availableToWithdraw()` and `applyMonthEnd()` are overridden; `BankServiceImpl.applyMonthEnd()` loops over `Account` references and each subclass behaves differently |
| **Overloading** | `deposit(amount)` and `deposit(amount, description)` |
| **Access modifiers** | `private` (state), `protected` (`credit`, `debit`, `normalise`, `SCALE`), `public` (API), `final` (`credit`, `debit`, `Transaction`) |

## 5. Business rules

| Rule | Savings | Current |
|------|---------|---------|
| Opening deposit | At least 500.00 | Any amount, including zero |
| Minimum balance | 500.00 must remain | None |
| Overdraft | Not allowed | Up to 5,000.00 |
| Month-end | Credit 4% p.a. interest (balance × 0.04 ÷ 12) | Debit 50.00 maintenance fee |

Common rules: amounts must be greater than zero; money is stored at 2 decimal places with HALF_UP rounding; a transfer validates the sender before changing either balance, so a failed transfer changes nothing.

## 6. Key flows

### Withdraw

```mermaid
sequenceDiagram
    participant UI as Main
    participant S as BankServiceImpl
    participant A as Account (Savings/Current)
    UI->>S: withdraw(accNo, amount)
    S->>S: findAccount(accNo)
    S->>A: withdraw(amount)
    A->>A: validatePositive(amount)
    A->>A: availableToWithdraw()  (polymorphic)
    alt amount > available
        A-->>UI: InsufficientFundsException
    else allowed
        A->>A: debit() and record Transaction
        A-->>UI: success
    end
```

### Transfer

```mermaid
sequenceDiagram
    participant S as BankServiceImpl
    participant F as From Account
    participant T as To Account
    S->>F: transferOut(amount, toNo)
    Note over F: validates, throws before any change
    F-->>S: ok (TRANSFER_OUT recorded)
    S->>T: transferIn(amount, fromNo)
    T-->>S: ok (TRANSFER_IN recorded)
```

## 7. Design decisions

1. **`BigDecimal` instead of `double`**: avoids floating-point rounding errors in monetary values.
2. **Abstract `Account` with hook methods**: shared logic (validation, history) lives once; only the rules that differ are overridden.
3. **Service interface**: `Main` depends on `BankService`, not the implementation, so a database-backed version can replace the in-memory one without touching the UI.
4. **Checked `BankException` hierarchy**: callers must handle expected business failures; invalid constructor arguments use `IllegalArgumentException`.
5. **Immutable `Transaction`**: history is an audit trail and must not change after the fact.
6. **Zero-dependency tests**: a plain `main` runner keeps the project buildable with only a JDK.

## 8. Limitations and possible extensions

- In-memory only: add file or JDBC persistence behind `BankService`.
- Single-threaded: add synchronisation or locking for concurrent access.
- No authentication or PIN checks.
- Transaction ids are global to the JVM run, not per account.
- Possible extensions: fixed-deposit account type, JUnit 5 tests, a REST or GUI front-end.
