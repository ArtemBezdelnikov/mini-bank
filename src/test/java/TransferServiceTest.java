import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    @Test
    void successfulTransferUpdatesBothBalances() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        service.transfer(from, to, 3000);

        assertEquals(7000, from.getBalance());
        assertEquals(5000, to.getBalance());
    }

    @Test
    void failedTransferDoesNotChangeAnyBalance() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        assertThrows(InsufficientFundsException.class, () -> service.transfer(from, to, 3000));
        assertEquals(1000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }

    @Test
    void cannotTransferNegativeAmount() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        assertThrows(IllegalArgumentException.class, () -> service.transfer(from, to, -1000));
        assertEquals(5000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }

    @Test
    void cannotTransferZeroAmount() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        assertThrows(IllegalArgumentException.class, () -> service.transfer(from, to, 0));
        assertEquals(5000, from.getBalance());
        assertEquals(2000, to.getBalance());
    }

    @Test
    void cannotTransferToSameAccount() {
        DebitAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        assertThrows(IllegalArgumentException.class, () -> service.transfer(account, account, 1000));
        assertEquals(5000, account.getBalance());
    }

    @Test
    void commissionIsWithdrawnFromSenderAndReceiverGetsExactAmount() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 20000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 1000);
        TransferService service = new TransferService(new PercentCommission(1), new ConsoleNotificationService());

        service.transfer(from, to, 10000);

        assertEquals(9900, from.getBalance());
        assertEquals(11000, to.getBalance());
    }

    @Test
    void transferFailsIfNotEnoughFundsIncludingCommission() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10050);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 1000);
        TransferService service = new TransferService(new PercentCommission(1), new ConsoleNotificationService());

        assertThrows(InsufficientFundsException.class, () -> service.transfer(from, to, 10000));
        assertEquals(10050, from.getBalance());
        assertEquals(1000, to.getBalance());
    }

    @Test
    void transferFromDebitToSavings() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);
        SavingsAccount to = new SavingsAccount(new AccountNumber("0000000002"), "Ivan", 1000, 500);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        service.transfer(from, to, 2000);

        assertEquals(3000, from.getBalance());
        assertEquals(3000, to.getBalance());
    }

    @Test
    void transferFromCreditToDebit() {
        CreditAccount from = new CreditAccount(new AccountNumber("0000000001"), "Artem", 1000, 5000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 500);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        service.transfer(from, to, 4000);

        assertEquals(-3000, from.getBalance());
        assertEquals(4500, to.getBalance());
    }

    @Test
    void transferFromSavingsToDebit() {
        SavingsAccount from = new SavingsAccount(new AccountNumber("0000000001"), "Artem", 5000, 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 500);
        TransferService service = new TransferService(new NoCommission(), new ConsoleNotificationService());

        service.transfer(from, to, 4000);

        assertEquals(1000, from.getBalance());
        assertEquals(4500, to.getBalance());
    }

    @Test
    void sendsExactlyOneNotificationOnSuccessfulTransfer() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        FakeNotificationService notificationService = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notificationService);

        service.transfer(from, to, 3000);

        assertEquals(1, notificationService.getNotificationCount());
    }

    @Test
    void doesNotSendNotificationOnFailedTransfer() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        FakeNotificationService notificationService = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notificationService);

        assertThrows(InsufficientFundsException.class, () -> service.transfer(from, to, 3000));
        assertEquals(0, notificationService.getNotificationCount());
        assertNull(notificationService.getLastMessage());
    }

    @Test
    void notificationMessageMatchesExpectedText() {
        DebitAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        DebitAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        FakeNotificationService notificationService = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notificationService);

        service.transfer(from, to, 3000);

        assertEquals("Transfer 3000.0 completed", notificationService.getLastMessage());
    }
}