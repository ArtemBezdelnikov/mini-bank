import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditAccountTest {

    @Test
    void accountCanGoNegativeWithinCreditLimit() {
        // Arrange
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 5000);

        // Act
        boolean result = account.withdraw(4000);

        // Assert
        assertTrue(result);
        assertEquals(-3000, account.getBalance());
    }

    @Test
    void canUseFullCreditLimit() {
        // Arrange
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 5000);

        // Act
        boolean result = account.withdraw(6000);

        // Assert
        assertTrue(result);
        assertEquals(-5000, account.getBalance());
    }

    @Test
    void cannotExceedCreditLimit() {
        // Arrange
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 5000);
        account.withdraw(4000); // теперь баланс -3000

        // Act
        boolean result = account.withdraw(3000);

        // Assert
        assertFalse(result);
        assertEquals(-3000, account.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        // Arrange
        CreditAccount account = new CreditAccount(new AccountNumber("0000000003"), "Artem", 1000, 2000);

        // Act
        boolean result = account.withdraw(4000);

        // Assert
        assertFalse(result);
        assertEquals(1000, account.getBalance());
    }
}