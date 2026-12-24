import java.util.List;

public final class AccountUtils {
    private AccountUtils() {
    }

    public static <T extends BankAccount> T richest(List<T> accounts) {
        if (accounts == null || accounts.isEmpty()) {
            throw new IllegalArgumentException("Accounts list cannot be null or empty");
        }

        T best = accounts.get(0);
        for (int i = 1; i < accounts.size(); i++) {
            T current = accounts.get(i);
            if (current.getBalance() > best.getBalance()) {
                best = current;
            }
        }
        return best;
    }
}