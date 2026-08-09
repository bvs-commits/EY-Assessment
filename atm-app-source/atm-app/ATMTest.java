final class ATMTest {
    static void run() {
        Bank bank = new Bank();
        Customer alice = bank.getOrCreate("Alice");
        Customer bob = bank.getOrCreate("Bob");
        bank.deposit(alice, 100);
        bank.deposit(bob, 80);
        Bank.TransferResult first = bank.transfer(bob, "Alice", 50);
        assert first.paid == 50 && bob.balance == 30 && alice.balance == 150;
        Bank.TransferResult second = bank.transfer(bob, "Alice", 100);
        assert second.paid == 30 && second.owed == 70 && bank.debtFrom("Bob", "Alice") == 70;
        long settled = bank.deposit(bob, 30);
        assert settled == 30 && bob.balance == 0 && bank.debtFrom("Bob", "Alice") == 40;
        Bank.TransferResult reverse = bank.transfer(alice, "Bob", 30);
        assert reverse.settled == 30 && alice.balance == 150 && bank.debtFrom("Bob", "Alice") == 10;
        System.out.println("All tests passed");
    }
}
