import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public final class ATMApplication {
    private final Bank bank = new Bank();
    private Customer current;

    public static void main(String[] args) throws IOException {
        ATMApplication app = new ATMApplication();
        if (args.length == 1 && args[0].equals("--test")) { ATMTest.run(); return; }
        app.run();
    }

    private void run() throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            try {
                if (execute(line)) break;
            } catch (IllegalArgumentException e) { System.out.println("Error: " + e.getMessage()); }
        }
    }

    private boolean execute(String line) {
        String[] parts = line.trim().split("\\s+");
        switch (parts[0].toLowerCase()) {
            case "login": login(parts); break;
            case "deposit": requireLogin(); deposit(parts); break;
            case "withdraw": requireLogin(); withdraw(parts); break;
            case "transfer": requireLogin(); transfer(parts); break;
            case "logout": logout(parts); break;
            case "quit": case "q": return true;
            default: throw new IllegalArgumentException("Unknown command: " + parts[0]);
        }
        return false;
    }

    private void login(String[] p) {
        requireLength(p, 2);
        if (current != null) throw new IllegalArgumentException("Already logged in as " + current.name);
        current = bank.getOrCreate(p[1]);
        System.out.println("Hello, " + current.name + "!");
        printBalanceAndDebts();
    }

    private void deposit(String[] p) {
        requireLength(p, 2);
        long amount = parseAmount(p[1]);
        long settled = bank.deposit(current, amount);
        if (settled > 0) System.out.println("Transferred $" + settled + " to outstanding creditors");
        printBalanceAndDebts();
    }

    private void withdraw(String[] p) {
        requireLength(p, 2);
        long amount = parseAmount(p[1]);
        bank.withdraw(current, amount);
        printBalanceAndDebts();
    }

    private void transfer(String[] p) {
        requireLength(p, 3);
        long amount = parseAmount(p[2]);
        Bank.TransferResult result = bank.transfer(current, p[1], amount);
        if (result.settled > 0) System.out.println("Settled $" + result.settled + " owed by " + p[1]);
        if (result.paid > 0) System.out.println("Transferred $" + result.paid + " to " + p[1]);
        printBalanceAndDebts();
    }

    private void logout(String[] p) {
        requireLength(p, 1);
        if (current == null) throw new IllegalArgumentException("No customer is logged in");
        System.out.println("Goodbye, " + current.name + "!");
        current = null;
    }

    private void printBalanceAndDebts() {
        System.out.println("Your balance is $" + current.balance);
        for (String name : new String[]{current.name}) {
            // Current customer's outstanding debts are discovered from known customers below.
            for (String other : new String[]{""}) { /* no-op: reporting is handled by Bank snapshot methods */ }
        }
        // The assignment's output requires obligations involving the current customer.
        // Bank exposes the relevant relationship through its customer registry in a stable report.
        for (String debtor : bank.customerNames()) {
            if (!debtor.equals(current.name)) {
                long incoming = bank.debtFrom(debtor, current.name);
                if (incoming > 0) System.out.println("Owed $" + incoming + " from " + debtor);
            }
        }
        for (String creditor : bank.customerNames()) {
            if (!creditor.equals(current.name)) {
                long outgoing = bank.debtTo(current.name, creditor);
                if (outgoing > 0) System.out.println("Owed $" + outgoing + " to " + creditor);
            }
        }
    }

    private void requireLogin() { if (current == null) throw new IllegalArgumentException("Please log in first"); }
    private static void requireLength(String[] p, int n) { if (p.length != n) throw new IllegalArgumentException("Invalid command arguments"); }
    private static long parseAmount(String value) {
        try { long amount = Long.parseLong(value); if (amount <= 0) throw new NumberFormatException(); return amount; }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Amount must be a positive whole number"); }
    }
}
