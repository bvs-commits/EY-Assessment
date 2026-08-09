# ATM Simulation

## Run

Java 11 or later is required. On the evaluation environment run `./start.sh`. On Windows PowerShell, compile and run with:

```powershell
mkdir build
javac -d build Customer.java Bank.java ATMTest.java ATMApplication.java
java -cp build ATMApplication
```

Run tests with `java -cp build ATMApplication --test`.

## Commands

- `login [name]`: creates or logs in a customer.
- `deposit [amount]`: adds funds and automatically pays that customer's outstanding debts in creation order.
- `withdraw [amount]`: withdraws funds when the balance is sufficient.
- `transfer [target] [amount]`: pays the target from the current balance; if the target already owes the current customer, the transfer first reduces that debt. Any unpaid remainder becomes a debt from the current customer to the target.
- `logout`: logs out.

Amounts are positive whole dollars. Names are case-sensitive. A customer must be logged in for deposit, withdrawal, and transfer. Invalid commands do not terminate the application. All data is held in memory, so each invocation starts clean.

## Design decisions

The bank stores balances and directed obligations (`debtor -> creditor -> amount`). Deposits automatically settle the depositor's debts. Transfers settle a reciprocal debt before moving new money, which matches the supplied example where Alice's balance is unchanged when she transfers to Bob while Bob owes Alice. A withdrawal exceeding the available balance is rejected; the problem statement does not define overdrafts.
