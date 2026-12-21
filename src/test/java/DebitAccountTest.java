import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebitAccountTest {

    @Test
    void initialBalanceIsSaved() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        assertEquals(10000, account.getBalance());
    }

    @Test
    void depositIncreasesBalance() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        account.deposit(500);
        assertEquals(1500, account.getBalance());
    }

    @Test
    void zeroDepositThrowsException() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));
        assertEquals(1000, account.getBalance());
    }

    @Test
    void negativeDepositThrowsException() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(-100));
        assertEquals(1000, account.getBalance());
    }

    @Test
    void withdrawDecreasesBalance() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        account.withdraw(8000);
        assertEquals(2000, account.getBalance());
    }

    @Test
    void cannotWithdrawMoreThanBalance() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 2000);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(3000));
        assertEquals(2000, account.getBalance());
    }

    @Test
    void zeroWithdrawThrowsException() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(0));
        assertEquals(1000, account.getBalance());
    }

    @Test
    void negativeWithdrawThrowsException() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-500));
        assertEquals(1000, account.getBalance());
    }
}