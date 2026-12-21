import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SavingsAccountTest {

    @Test
    void canWithdrawWhenBalanceRemainsAboveOrEqualMinimum() {
        // Arrange
        SavingsAccount account = new SavingsAccount(new AccountNumber("0000000002"), "Artem", 10000, 1000);

        // Act
        boolean result = account.withdraw(8500);

        // Assert
        assertTrue(result);
        assertEquals(1500, account.getBalance());
    }

    @Test
    void cannotWithdrawBelowMinimumBalance() {
        // Arrange
        SavingsAccount account = new SavingsAccount(new AccountNumber("0000000002"), "Artem", 1500, 1000);

        // Act
        boolean result = account.withdraw(1000);

        // Assert
        assertFalse(result);
        assertEquals(1500, account.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        // Arrange
        SavingsAccount account = new SavingsAccount(new AccountNumber("0000000002"), "Artem", 5000, 2000);

        // Act
        boolean result = account.withdraw(4000);

        // Assert
        assertFalse(result);
        assertEquals(5000, account.getBalance());
    }
}