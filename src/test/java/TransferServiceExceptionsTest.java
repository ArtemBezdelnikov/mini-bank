import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferServiceExceptionsTest {

    @Test
    void negativeTransferThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.transfer(from, to, -500)
        );
        assertEquals("Amount must be positive", ex.getMessage());
    }

    @Test
    void zeroTransferThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.transfer(from, to, 0)
        );
        assertEquals("Amount must be positive", ex.getMessage());
    }

    @Test
    void transferToSameAccountThrowsException() {
        BankAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.transfer(account, account, 1000)
        );
        assertEquals("Cannot transfer to the same account", ex.getMessage());
    }

    @Test
    void transferWithoutEnoughMoneyThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        InsufficientFundsException ex = assertThrows(
                InsufficientFundsException.class,
                () -> service.transfer(from, to, 5000)
        );
        assertEquals("Insufficient funds", ex.getMessage());
    }

    @Test
    void transferOverLimitThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 100000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        TransferLimitExceededException ex = assertThrows(
                TransferLimitExceededException.class,
                () -> service.transfer(from, to, 60000)
        );
        assertEquals("Transfer limit exceeded", ex.getMessage());
    }

    @Test
    void failedTransferDoesNotChangeBalances() {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        assertThrows(
                InsufficientFundsException.class,
                () -> service.transfer(from, to, 5000)
        );

        assertEquals(1000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }
}