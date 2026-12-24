import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AccountOperationsTest {

    @Test
    void totalBalanceWorksWithBankAccounts() {
        List<BankAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000),
                new SavingsAccount(new AccountNumber("0000000002"), "Ivan", 2000, 500)
        );
        assertEquals(3000, AccountOperations.totalBalance(accounts));
    }

    @Test
    void totalBalanceWorksWithDebitAccounts() {
        List<DebitAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("0000000001"), "Artem", 1500),
                new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2500)
        );
        assertEquals(4000, AccountOperations.totalBalance(accounts));
    }

    @Test
    void totalBalanceWorksWithSavingsAccounts() {
        List<SavingsAccount> accounts = List.of(
                new SavingsAccount(new AccountNumber("0000000001"), "Artem", 5000, 1000),
                new SavingsAccount(new AccountNumber("0000000002"), "Ivan", 3000, 500)
        );
        assertEquals(8000, AccountOperations.totalBalance(accounts));
    }

    @Test
    void totalBalanceWorksWithCreditAccounts() {
        List<CreditAccount> accounts = List.of(
                new CreditAccount(new AccountNumber("0000000001"), "Artem", 1000, 5000),
                new CreditAccount(new AccountNumber("0000000002"), "Ivan", 2000, 3000)
        );
        assertEquals(3000, AccountOperations.totalBalance(accounts));
    }

    @Test
    void totalBalanceOfEmptyListIsZero() {
        List<DebitAccount> empty = List.of();
        assertEquals(0, AccountOperations.totalBalance(empty));
    }
}