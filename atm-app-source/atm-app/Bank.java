import java.util.LinkedHashMap;
import java.util.Map;

final class Bank {
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    // debts[debtor][creditor] is the amount the debtor still owes the creditor.
    private final Map<String, Map<String, Long>> debts = new LinkedHashMap<>();

    Customer getOrCreate(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Customer name is required");
        return customers.computeIfAbsent(name, Customer::new);
    }

    Customer customer(String name) { return customers.get(name); }

    long deposit(Customer customer, long amount) {
        validateAmount(amount);
        customer.balance += amount;
        long remaining = amount;
        Map<String, Long> owed = debts.get(customer.name);
        if (owed != null) {
            for (Map.Entry<String, Long> entry : owed.entrySet()) {
                if (remaining == 0) break;
                long payment = Math.min(remaining, entry.getValue());
                entry.setValue(entry.getValue() - payment);
                remaining -= payment;
                customer.balance -= payment;
                customers.get(entry.getKey()).balance += payment;
            }
            owed.entrySet().removeIf(entry -> entry.getValue() == 0);
        }
        return amount - remaining;
    }

    long withdraw(Customer customer, long amount) {
        validateAmount(amount);
        if (amount > customer.balance) throw new IllegalArgumentException("Insufficient balance");
        customer.balance -= amount;
        return amount;
    }

    TransferResult transfer(Customer from, String targetName, long amount) {
        validateAmount(amount);
        if (from.name.equals(targetName)) throw new IllegalArgumentException("Cannot transfer to yourself");
        Customer target = getOrCreate(targetName);
        long remaining = amount;
        long settled = settleDebt(target.name, from.name, remaining);
        remaining -= settled;
        long paid = Math.min(from.balance, remaining);
        from.balance -= paid;
        target.balance += paid;
        remaining -= paid;
        if (remaining > 0) addDebt(from.name, target.name, remaining);
        return new TransferResult(settled, paid, remaining);
    }

    Iterable<String> customerNames() { return customers.keySet(); }

    long debtFrom(String debtor, String creditor) { return debt(debtor, creditor); }
    long debtTo(String creditor, String debtor) { return debt(debtor, creditor); }

    private long settleDebt(String debtor, String creditor, long amount) {
        Map<String, Long> owed = debts.get(debtor);
        if (owed == null) return 0;
        long current = owed.getOrDefault(creditor, 0L);
        long settled = Math.min(current, amount);
        if (settled == current) owed.remove(creditor); else owed.put(creditor, current - settled);
        return settled;
    }

    private void addDebt(String debtor, String creditor, long amount) {
        debts.computeIfAbsent(debtor, ignored -> new LinkedHashMap<>())
             .merge(creditor, amount, Long::sum);
    }

    private long debt(String debtor, String creditor) {
        Map<String, Long> owed = debts.get(debtor);
        return owed == null ? 0 : owed.getOrDefault(creditor, 0L);
    }

    private static void validateAmount(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be a positive whole number");
    }

    static final class TransferResult {
        final long settled, paid, owed;
        TransferResult(long settled, long paid, long owed) { this.settled = settled; this.paid = paid; this.owed = owed; }
    }
}
