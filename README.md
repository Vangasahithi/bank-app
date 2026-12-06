# Bank App

Spring Boot REST API for managing account holders and their transactions (deposit, withdraw, transfer).

**Stack:** Java 21, Spring Boot 3.4.1, Spring Data JPA, Bean Validation, MySQL, Maven

## Project structure

```
src/main/java/com/example/bank
├── BankApplication.java
├── entity       AccountHolder, Transaction, AccountType, TransactionType
├── dto          request/response classes
├── repository   AccountHolderRepository, TransactionRepository
├── service      AccountHolderService, TransactionService
├── controller   AccountHolderController, TransactionController
└── exception    custom exceptions + GlobalExceptionHandler
```

## Tables

**account_holder**: `accountholder_id` (PK), `account_holder_name` (max 30), `account_holder_address`, `balance`, `account_type`

**transaction**: `tr_id` (PK), `tr_type`, `amount`, `holder_id` (FK), `receiver_id` (FK, nullable), `time_stamp` (nullable, default NULL)

Both `holder_id` and `receiver_id` reference `account_holder.accountholder_id` with **ON DELETE CASCADE**.

## Business rules

### Account holder
- Name is required, maximum 30 characters.
- `accountType`: `savings` or `current` (case-insensitive in requests).
- Minimum balance: **1000.00** savings, **1500.00** current. Opening balance must meet it.
- Balance cannot be updated directly. Update requests accept only name and account type.
- Changing account type is rejected if the current balance is below the new type's minimum.

### Transactions
- `trType`: `deposit`, `withdraw` or `transfer`.
- Deposit adds to the balance. Withdraw and transfer reduce it and must keep the balance at or above the account's minimum.
- **Transfer** moves money from `holderId` to `receiverId`. The receiver must exist, and self transfer is not allowed.
- `receiverId` is required for transfer and must be empty for deposit/withdraw (it is stored as NULL).
- `time_stamp` is set automatically to the date and time of the transaction.
- **Daily limits** (total per holder, per transaction type, per calendar day in server time):

  | Type | Daily limit |
  |---|---|
  | deposit | 10000.00 |
  | withdraw | 8000.00 |
  | transfer | 8000.00 |

- **Transaction count limit:** a holder can be involved in at most **3 transactions** (including transfers received) in any rolling **5 minutes**. The 4th is rejected until enough time has passed. Configurable in `application.properties`:
  ```properties
  bank.rules.max-transactions=3
  bank.rules.window-minutes=5
  ```
  The check applies to the holder who starts the transaction. A transfer is not blocked because the *receiver* is over their limit, but it still counts toward the receiver's total.

## Setup

1. Install Java 21 and MySQL.
2. Edit `src/main/resources/application.properties` (MySQL username and password).
3. Run:
   - **STS:** File > Import > Maven > Existing Maven Projects, then right-click the project > Run As > Spring Boot App.
   - **Command line:** `mvn spring-boot:run`

The app starts on `http://localhost:8080`.

### Upgrading an existing database

`spring.jpa.hibernate.ddl-auto=update` adds the new columns (`time_stamp`, `receiver_id`) but does **not** change an existing column type. `tr_type` was previously a MySQL ENUM that does not allow `transfer`, so run this once before starting the app:

```sql
ALTER TABLE transaction MODIFY COLUMN tr_type VARCHAR(10) NOT NULL;
```

Or, for a development database with no important data, drop the tables and let the app recreate them:

```sql
DROP TABLE transaction;
DROP TABLE account_holder;
```

If the cascade on `holder_id` was never applied to your table, also run:

```sql
SHOW CREATE TABLE transaction;   -- note the current FK name on holder_id
ALTER TABLE transaction DROP FOREIGN KEY <current_fk_name>;
ALTER TABLE transaction ADD CONSTRAINT fk_transaction_holder
  FOREIGN KEY (holder_id) REFERENCES account_holder (accountholder_id) ON DELETE CASCADE;
```

## API endpoints

### Account holders

| Method | URL | Description |
|---|---|---|
| POST | `/api/account-holders` | Add an account holder |
| GET | `/api/account-holders/{id}` | Get one by id |
| GET | `/api/account-holders` | Get all |
| PUT | `/api/account-holders/{id}` | Update name and account type only |
| DELETE | `/api/account-holders/{id}` | Delete holder and related transactions |

### Transactions

| Method | URL | Description |
|---|---|---|
| POST | `/api/transactions` | Add a transaction (updates balance) |
| GET | `/api/transactions/{trId}` | Get one by tr_id |
| GET | `/api/transactions` | Get all |

## Sample requests

**Add account holder** `POST /api/account-holders`
```json
{ "accountHolderName": "Ravi", "accountHolderAddress": "Hyderabad", "balance": 2000.00, "accountType": "savings" }
```

**Deposit** `POST /api/transactions`
```json
{ "holderId": 1, "trType": "deposit", "amount": 500.00 }
```

**Withdraw**
```json
{ "holderId": 1, "trType": "withdraw", "amount": 200.00 }
```

**Transfer** (from holder 1 to holder 2)
```json
{ "holderId": 1, "trType": "transfer", "amount": 300.00, "receiverId": 2 }
```

**Transaction response**
```json
{
  "trId": 3,
  "trType": "TRANSFER",
  "amount": 300.00,
  "holderId": 1,
  "receiverId": 2,
  "timeStamp": "2026-12-02T17:30:45.123456",
  "balanceAfterTransaction": 2000.00
}
```

## Error responses

| Status | When |
|---|---|
| 400 | Validation failure, invalid enum value, minimum balance violated, self transfer, missing/unexpected `receiverId`, daily limit exceeded, 3-per-5-minutes limit reached |
| 404 | Account holder, receiver or transaction not found |

Examples:
```json
{ "error": "Self transfer is not allowed" }
{ "error": "Daily deposit limit of 10000.00 exceeded. Already used today: 9500.00, remaining: 500.00" }
{ "error": "Transaction limit reached: only 3 transactions are allowed per 5 minutes. Please try again in 212 seconds." }
```

## Notes

- `balanceAfterTransaction` is exact only in the response to the POST. On GET requests it shows the holder's current balance.
- Transactions created before this update have `time_stamp` and `receiver_id` as NULL and are ignored by the limit checks.
- Deleting a holder also deletes transactions they sent or received, and this is permanent.
