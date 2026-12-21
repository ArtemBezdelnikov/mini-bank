public class CreditAccount extends BankAccount {
    private final double creditLimit;

    public CreditAccount(AccountNumber number, String owner, double initialBalance, double creditLimit) {
        super(number, owner, initialBalance);
        this.creditLimit = creditLimit;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || getBalance() - amount < -creditLimit) {
            return false;
        }
        setBalance(getBalance() - amount);
        return true;
    }
}