import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SavingsAccountTest {

    @Test
    void canWithdrawWhenBalanceRemainsAboveOrEqualMinimum() {
        SavingsAccount account = new SavingsAccount(new AccountNumber("0000000002"), "Artem", 10000, 1000);
        account.withdraw(8500);
        assertEquals(1500, account.getBalance());
    }

    @Test
    void cannotWithdrawBelowMinimumBalance() {
        SavingsAccount account = new SavingsAccount(new AccountNumber("0000000002"), "Artem", 1500, 1000);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(1000));
        assertEquals(1500, account.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        SavingsAccount account = new SavingsAccount(new AccountNumber("0000000002"), "Artem", 5000, 2000);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(4000));
        assertEquals(5000, account.getBalance());
    }
}