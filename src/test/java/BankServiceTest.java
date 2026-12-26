import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankServiceTest {

    @Test
    void openAndFindAccount() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber number = new AccountNumber("1111111111");
        BankAccount account = new DebitAccount(number, "Artem", 5000);

        bank.openAccount(account);

        assertSame(account, bank.findAccount(number));
    }

    @Test
    void openNullAccountThrowsException() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );

        assertThrows(IllegalArgumentException.class, () -> bank.openAccount(null));
    }

    @Test
    void savingSameIdReplacesAccountByRepositoryContract() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber number = new AccountNumber("1111111111");
        BankAccount oldAccount = new DebitAccount(number, "Ivan", 1000);
        BankAccount newAccount = new DebitAccount(number, "Petr", 9000);

        bank.openAccount(oldAccount);
        bank.openAccount(newAccount);

        assertSame(newAccount, bank.findAccount(number));
    }

    @Test
    void closeAccountRemovesIt() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber number = new AccountNumber("1111111111");
        bank.openAccount(new DebitAccount(number, "Artem", 5000));

        assertTrue(bank.closeAccount(number));
        assertNull(bank.findAccount(number));
        assertFalse(bank.closeAccount(number));
    }
}