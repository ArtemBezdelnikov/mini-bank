public class SavingsAccount extends BankAccount {
    private final double minimumBalance;

    public SavingsAccount(String number, String owner, double initialBalance, double minimumBalance) {
        super(number, owner, initialBalance);
        if (minimumBalance < 0) {
            throw new IllegalArgumentException("Minimum balance cannot be negative");
        }
        this.minimumBalance = minimumBalance;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || getBalance() - amount < minimumBalance) {
            return false;
        }
        setBalance(getBalance() - amount);
        return true;
    }
}