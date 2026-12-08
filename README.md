# Banking Management System (Java OOP)

A console banking application that demonstrates core object-oriented programming in Java: classes, objects, constructors, encapsulation, inheritance, polymorphism, abstraction, interfaces, method overriding, and access modifiers.

## Features

- Open **Savings** and **Current** accounts
- **Deposit**, **withdraw**, and **transfer** between accounts
- **Balance check**
- **Transaction history** and printable account statement
- Month-end processing: interest on savings, maintenance fee on current accounts
- Validation and typed exceptions for every failure case

## Learning objectives covered

| # | Objective | Where to look |
|---|-----------|---------------|
| 1 | Classes, objects, constructors, encapsulation, inheritance | `model/Account`, `SavingsAccount`, `CurrentAccount`, `Customer` |
| 2 | Polymorphism, abstraction, interfaces, overriding, access modifiers | `Account` (abstract), `Transactable`, `StatementProvider`, `BankService` |
| 3 | Banking system: deposit, withdraw, balance, history | `service/BankServiceImpl`, `Main` |
| 4 | Class structure, class diagram, design documentation | [`docs/DESIGN.md`](docs/DESIGN.md) |

## Project structure

```
banking-management-system/
├── src/com/bank/
│   ├── Main.java                  # interactive console menu
│   ├── Demo.java                  # scripted walkthrough
│   ├── model/
│   │   ├── Account.java           # abstract base class
│   │   ├── SavingsAccount.java
│   │   ├── CurrentAccount.java
│   │   ├── Customer.java
│   │   ├── Transaction.java       # immutable
│   │   ├── TransactionType.java   # enum
│   │   ├── Transactable.java      # interface
│   │   └── StatementProvider.java # interface
│   ├── service/
│   │   ├── BankService.java       # interface
│   │   └── BankServiceImpl.java
│   └── exception/
│       ├── BankException.java
│       ├── InsufficientFundsException.java
│       ├── InvalidAmountException.java
│       └── AccountNotFoundException.java
├── test/com/bank/BankingSystemTest.java
├── docs/DESIGN.md                 # class diagram, rules, flows
├── build.sh
└── .gitignore
```

## Requirements

JDK 11 or newer (developed and tested on JDK 21). No external libraries.

## Build and run

```bash
./build.sh                          # or: mkdir out && javac -d out $(find src test -name "*.java")
java -cp out com.bank.Main          # interactive menu
java -cp out com.bank.Demo          # scripted demo
java -cp out com.bank.BankingSystemTest   # 12 tests
```

On Windows (PowerShell):

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java src,test).FullName
java -cp out com.bank.Main
```

## Business rules

| | Savings | Current |
|---|---|---|
| Opening deposit | at least 500.00 | any |
| Minimum balance | 500.00 | none |
| Overdraft | no | up to 5,000.00 |
| Month-end | +4% p.a. interest (monthly) | 50.00 fee |

## Sample output

```
Savings Account Statement
Account No : ACC100001
Holder     : Asha Rao
Balance    : 1957.00
#1001 | Deposit         |      2000.00 | Balance:      2000.00 | Opening deposit
#1003 | Deposit         |       750.50 | Balance:      2750.50 | Cash deposit
#1004 | Withdrawal      |       300.00 | Balance:      2450.50 | Cash withdrawal
#1005 | Transfer Out    |       500.00 | Balance:      1950.50 | Transfer to ACC100002
#1008 | Interest Credit |         6.50 | Balance:      1957.00 | Monthly interest at 4% p.a.
```

## Class diagram

The full Mermaid class diagram (rendered automatically by GitHub) and sequence diagrams are in [`docs/DESIGN.md`](docs/DESIGN.md).

## Tests

`BankingSystemTest` is a dependency-free runner covering deposits, withdrawals, minimum balance, overdraft, invalid input, transfers (including failed-transfer rollback safety), history, polymorphic month-end, and error cases.

## License

Add the license of your choice before publishing (for example MIT).
