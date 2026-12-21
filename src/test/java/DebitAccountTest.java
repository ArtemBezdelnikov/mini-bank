import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebitAccountTest {

    @Test
    void initialBalanceIsSaved() {
        // Arrange & Act
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);

        // Assert
        assertEquals(10000, account.getBalance());
    }

    @Test
    void depositIncreasesBalance() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);

        // Act
        account.deposit(500);

        // Assert
        assertEquals(1500, account.getBalance());
    }

    @Test
    void zeroDepositThrowsException() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(0)
        );
        assertEquals(1000, account.getBalance());
    }

    @Test
    void negativeDepositThrowsException() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(-100)
        );
        assertEquals(1000, account.getBalance());
    }

    @Test
    void withdrawDecreasesBalance() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);

        // Act
        boolean result = account.withdraw(8000);

        // Assert
        assertTrue(result);
        assertEquals(2000, account.getBalance());
    }

    @Test
    void cannotWithdrawMoreThanBalance() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 2000);

        // Act
        boolean result = account.withdraw(3000);

        // Assert
        assertFalse(result);
        assertEquals(2000, account.getBalance());
    }

    @Test
    void zeroWithdrawIsNotAllowed() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);

        // Act
        boolean result = account.withdraw(0);

        // Assert
        assertFalse(result);
        assertEquals(1000, account.getBalance());
    }

    @Test
    void negativeWithdrawIsNotAllowed() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);

        // Act
        boolean result = account.withdraw(-500);

        // Assert
        assertFalse(result);
        assertEquals(1000, account.getBalance());
    }
}