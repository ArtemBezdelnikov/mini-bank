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

    @Test
    void transferByAccountNumbersUpdatesBothBalances() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber fromNumber = new AccountNumber("1111111111");
        AccountNumber toNumber = new AccountNumber("2222222222");
        bank.openAccount(new DebitAccount(fromNumber, "Artem", 10000));
        bank.openAccount(new DebitAccount(toNumber, "Ivan", 2000));

        bank.transfer(fromNumber, toNumber, 5000);

        assertEquals(5000, bank.findAccount(fromNumber).getBalance());
        assertEquals(7000, bank.findAccount(toNumber).getBalance());
    }

    @Test
    void transferFailsWhenSourceAccountIsMissing() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber missing = new AccountNumber("9999999999");
        AccountNumber toNumber = new AccountNumber("2222222222");
        bank.openAccount(new DebitAccount(toNumber, "Ivan", 2000));

        assertThrows(IllegalArgumentException.class, () -> bank.transfer(missing, toNumber, 1000));
        assertEquals(2000, bank.findAccount(toNumber).getBalance());
    }

    @Test
    void transferFailsWhenTargetAccountIsMissing() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber fromNumber = new AccountNumber("1111111111");
        AccountNumber missing = new AccountNumber("9999999999");
        bank.openAccount(new DebitAccount(fromNumber, "Artem", 10000));

        assertThrows(IllegalArgumentException.class, () -> bank.transfer(fromNumber, missing, 1000));
        assertEquals(10000, bank.findAccount(fromNumber).getBalance());
    }

    @Test
    void transferFailsWhenSourceAccountIsBlocked() {
        BlockedAccountRegistry blocked = new BlockedAccountRegistry();
        AccountNumber fromNumber = new AccountNumber("1111111111");
        AccountNumber toNumber = new AccountNumber("2222222222");
        blocked.block(fromNumber);

        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService(), blocked)
        );
        bank.openAccount(new DebitAccount(fromNumber, "Artem", 10000));
        bank.openAccount(new DebitAccount(toNumber, "Ivan", 2000));

        assertThrows(IllegalStateException.class, () -> bank.transfer(fromNumber, toNumber, 1000));
        assertEquals(10000, bank.findAccount(fromNumber).getBalance());
        assertEquals(2000, bank.findAccount(toNumber).getBalance());
    }

    @Test
    void transferFailsWhenInsufficientFunds() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        AccountNumber fromNumber = new AccountNumber("1111111111");
        AccountNumber toNumber = new AccountNumber("2222222222");
        bank.openAccount(new DebitAccount(fromNumber, "Artem", 1000));
        bank.openAccount(new DebitAccount(toNumber, "Ivan", 2000));

        assertThrows(InsufficientFundsException.class, () -> bank.transfer(fromNumber, toNumber, 5000));
        assertEquals(1000, bank.findAccount(fromNumber).getBalance());
        assertEquals(2000, bank.findAccount(toNumber).getBalance());
    }
}