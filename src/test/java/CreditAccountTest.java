import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditAccountTest {

    @Test
    void accountCanGoNegativeWithinCreditLimit() {
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 5000);
        account.withdraw(4000);
        assertEquals(-3000, account.getBalance());
    }

    @Test
    void canUseFullCreditLimit() {
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 5000);
        account.withdraw(6000);
        assertEquals(-5000, account.getBalance());
    }

    @Test
    void cannotExceedCreditLimit() {
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 5000);
        account.withdraw(4000); // теперь баланс -3000
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(3000));
        assertEquals(-3000, account.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 2000);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(4000));
        assertEquals(1000, account.getBalance());
    }
}