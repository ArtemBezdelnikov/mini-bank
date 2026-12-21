import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountEqualityTest {

    @Test
    void accountsWithSameNumberAreEqual() {
        // Arrange
        BankAccount debit = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000);
        BankAccount savings = new SavingsAccount(new AccountNumber("0000000001"), "Petr", 5000, 1000);
        BankAccount credit = new CreditAccount(new AccountNumber("0000000001"), "Anna", 2000, 3000);

        // Act & Assert
        assertEquals(debit, savings);
        assertEquals(savings, credit);
        assertEquals(debit, credit);
    }

    @Test
    void accountsWithDifferentNumbersAreNotEqual() {
        // Arrange
        BankAccount first = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000);
        BankAccount second = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 1000);

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test
    void accountEqualsItself() {
        // Arrange
        BankAccount account = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000);

        // Act & Assert
        assertEquals(account, account);
    }

    @Test
    void accountDoesNotEqualNull() {
        // Arrange
        BankAccount account = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000);

        // Act & Assert
        assertNotEquals(null, account);
        assertFalse(account.equals(null));
    }

    @Test
    void equalAccountsHaveSameHashCode() {
        // Arrange
        BankAccount first = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000);
        BankAccount second = new CreditAccount(new AccountNumber("0000000001"), "Petr", 2000, 5000);

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}