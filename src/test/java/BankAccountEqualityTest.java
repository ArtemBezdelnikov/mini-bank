import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountEqualityTest {

    @Test
    void accountsWithSameNumberAreEqual() {
        // Arrange
        BankAccount debit = new DebitAccount("001", "Ivan", 1000);
        BankAccount savings = new SavingsAccount("001", "Petr", 5000, 1000);
        BankAccount credit = new CreditAccount("001", "Anna", 2000, 3000);

        // Act & Assert
        assertEquals(debit, savings);
        assertEquals(savings, credit);
        assertEquals(debit, credit);
    }

    @Test
    void accountsWithDifferentNumbersAreNotEqual() {
        // Arrange
        BankAccount first = new DebitAccount("001", "Ivan", 1000);
        BankAccount second = new DebitAccount("002", "Ivan", 1000);

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test
    void accountEqualsItself() {
        // Arrange
        BankAccount account = new DebitAccount("001", "Ivan", 1000);

        // Act & Assert
        assertEquals(account, account);
    }

    @Test
    void accountDoesNotEqualNull() {
        // Arrange
        BankAccount account = new DebitAccount("001", "Ivan", 1000);

        // Act & Assert
        assertNotEquals(null, account);
        assertFalse(account.equals(null));
    }

    @Test
    void equalAccountsHaveSameHashCode() {
        // Arrange
        BankAccount first = new DebitAccount("001", "Ivan", 1000);
        BankAccount second = new CreditAccount("001", "Petr", 2000, 5000);

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}