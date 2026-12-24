import java.util.List;

public final class AccountOperations {
    private AccountOperations() {
    }

    public static double totalBalance(List<? extends BankAccount> accounts) {
        if (accounts == null) {
            throw new IllegalArgumentException("Accounts list cannot be null");
        }
        double total = 0;
        for (BankAccount account : accounts) {
            total += account.getBalance();
        }
        return total;
    }
}