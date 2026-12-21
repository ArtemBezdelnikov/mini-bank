import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    @Test
    void successfulTransferUpdatesBothBalances() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 3000);

        // Assert
        assertTrue(result);
        assertEquals(7000, from.getBalance());
        assertEquals(5000, to.getBalance());
    }

    @Test
    void failedTransferDoesNotChangeAnyBalance() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 3000);

        // Assert
        assertFalse(result);
        assertEquals(1000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }

    @Test
    void cannotTransferNegativeAmount() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, -1000);

        // Assert
        assertFalse(result);
        assertEquals(5000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }

    @Test
    void cannotTransferZeroAmount() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 0);

        // Assert
        assertFalse(result);
        assertEquals(5000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }

    @Test
    void cannotTransferToSameAccount() {
        // Arrange
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(account, account, 1000);

        // Assert
        assertFalse(result);
        assertEquals(5000, account.getBalance());
    }

    @Test
    void commissionIsWithdrawnFromSenderAndReceiverGetsExactAmount() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 20000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 1000);
        TransferService service = new TransferService(new PercentCommission(1), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 10000);

        // Assert
        assertTrue(result);
        assertEquals(9900, from.getBalance());
        assertEquals(11000, to.getBalance());
    }

    @Test
    void transferFailsIfNotEnoughFundsIncludingCommission() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10050);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 1000);
        TransferService service = new TransferService(new PercentCommission(1), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 10000);

        // Assert
        assertFalse(result);
        assertEquals(10050, from.getBalance());
        assertEquals(1000, to.getBalance());
    }

    @Test
    void transferFromDebitToSavings() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        SavingsAccount to = new SavingsAccount(new AccountNumber("0000000002"), "Ivan", 1000, 500);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 2000);

        // Assert
        assertTrue(result);
        assertEquals(3000, from.getBalance());
        assertEquals(3000, to.getBalance());
    }

    @Test
    void transferFromCreditToDebit() {
        // Arrange
        CreditAccount from = new CreditAccount(new AccountNumber("0000000001"), "Artem", 1000, 5000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 500);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 4000);

        // Assert
        assertTrue(result);
        assertEquals(-3000, from.getBalance());
        assertEquals(4500, to.getBalance());
    }

    @Test
    void transferFromSavingsToDebit() {
        // Arrange
        SavingsAccount from = new SavingsAccount(new AccountNumber("0000000001"), "Artem", 5000, 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 500);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        // Act
        boolean result = service.transfer(from, to, 4000);

        // Assert
        assertTrue(result);
        assertEquals(1000, from.getBalance());
        assertEquals(4500, to.getBalance());
    }

    @Test
    void sendsExactlyOneNotificationOnSuccessfulTransfer() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        FakeNotificationService notificationService = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notificationService);

        // Act
        boolean result = service.transfer(from, to, 3000);

        // Assert
        assertTrue(result);
        assertEquals(1, notificationService.getNotificationCount());
    }

    @Test
    void doesNotSendNotificationOnFailedTransfer() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        FakeNotificationService notificationService = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notificationService);

        // Act
        boolean result = service.transfer(from, to, 3000);

        // Assert
        assertFalse(result);
        assertEquals(0, notificationService.getNotificationCount());
        assertNull(notificationService.getLastMessage());
    }

    @Test
    void notificationMessageMatchesExpectedText() {
        // Arrange
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        FakeNotificationService notificationService = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notificationService);

        // Act
        service.transfer(from, to, 3000);

        // Assert
        assertEquals("Transfer 3000.0 completed", notificationService.getLastMessage());
    }
}