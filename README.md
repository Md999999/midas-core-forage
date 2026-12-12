# Midas Core: Transaction Processing Service

A Spring Boot service that receives financial transactions from Apache Kafka, checks them, updates account balances in a database and shows balances through a REST API.

I built it in the **J.P. Morgan Chase Advanced Software Engineering job simulation on Forage**. J.P. Morgan provided the project outline, the test files and the incentive service (`services/transaction-incentive-api.jar`). I wrote the code that connects Kafka, the database, the incentive API and the balance endpoint, working through the five tasks.

## What it does

1. **Listens for transactions** on a Kafka topic (`trader-updates`). Each message has a sender, a recipient and an amount.
2. **Checks each transaction.** It is only processed if both users exist and the sender has enough money. Anything else is ignored, so no balance can go below zero.
3. **Asks an incentive service for a bonus** by sending the transaction to a REST API on port 8080. The recipient receives the payment plus any incentive.
4. **Saves the result.** It updates both balances and stores a record of the transaction, including the incentive, using JPA and an H2 database.
5. **Shows balances** through `GET /balance?userId=<id>`, which returns the user's balance, or 0 if the user doesn't exist.

## Why it matters

Banks handle payments as a stream of events rather than one request at a time. This project uses the same pattern: Kafka passes transactions between services, and each transaction is checked before any money moves.

## Tech stack

- Java 17, Spring Boot 3.2
- Apache Kafka (Spring Kafka), with an embedded Kafka broker in the tests
- Spring Data JPA with an H2 database
- Spring Web (REST controller and RestTemplate)
- Maven

## Project layout

| Path | What it holds |
| --- | --- |
| `component/TransactionConsumer.java` | Kafka listener: checks the transaction, calls the incentive API, updates balances |
| `component/DatabaseConduit.java` | Reads and saves users and transaction records |
| `component/BalanceController.java` | `GET /balance` endpoint |
| `entity/` | `UserRecord` and `TransactionRecord` database tables |
| `src/test/` | J.P. Morgan's task tests (Tasks 1 to 5) |

## Running it

You need Java 17.

```bash
# Terminal 1: start the incentive service provided by J.P. Morgan
java -jar services/transaction-incentive-api.jar

# Terminal 2: run a task test, for example Task 5
./mvnw test -Dtest=TaskFiveTests
```

The application itself runs on port 33400.

## What I learned

- How a Kafka consumer reads messages and turns JSON into Java objects
- Mapping Java classes to database tables with JPA, including links between tables
- Calling another service from inside a Spring component and handling an empty response
- Checking a transaction before changing any data, so bad payments don't change balances
