import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;

class PredicateCompositionTest {

    private BankService bank;
    private BlockedAccountRegistry blockedAccounts;

    private BankAccount richDebitOpen;
    private BankAccount richDebitBlocked;
    private BankAccount poorDebitOpen;
    private BankAccount richSavingsOpen;
    private BankAccount poorCreditOpen;

    @BeforeEach
    void setUp() {
        blockedAccounts = new BlockedAccountRegistry();
        bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService(), blockedAccounts)
        );

        richDebitOpen = new DebitAccount(new AccountNumber("0000000001"), "Artem", 150_000);
        richDebitBlocked = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 200_000);
        poorDebitOpen = new DebitAccount(new AccountNumber("0000000003"), "Elena", 10_000);
        richSavingsOpen = new SavingsAccount(new AccountNumber("0000000004"), "Petr", 300_000, 1000);
        poorCreditOpen = new CreditAccount(new AccountNumber("0000000005"), "Anna", 5_000, 50_000);

        blockedAccounts.block(richDebitBlocked.getId());

        bank.openAccount(richDebitOpen);
        bank.openAccount(richDebitBlocked);
        bank.openAccount(poorDebitOpen);
        bank.openAccount(richSavingsOpen);
        bank.openAccount(poorCreditOpen);
    }

    @Test
    void findAccountsWithBalanceAtLeastGivenAmount() {
        Predicate<BankAccount> rich = a -> a.getBalance() >= 100_000;
        List<BankAccount> result = bank.findAccounts(rich);

        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of(richDebitOpen, richDebitBlocked, richSavingsOpen)));
    }

    @Test
    void findUnblockedAccounts() {
        Predicate<BankAccount> notBlocked = a -> !blockedAccounts.isBlocked(a.getId());
        List<BankAccount> result = bank.findAccounts(notBlocked);

        assertEquals(4, result.size());
        assertFalse(result.contains(richDebitBlocked));
    }

    @Test
    void findDebitAccountsOnly() {
        Predicate<BankAccount> debit = DebitAccount.class::isInstance;
        List<BankAccount> result = bank.findAccounts(debit);

        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of(richDebitOpen, richDebitBlocked, poorDebitOpen)));
    }

    @Test
    void findRichAndUnblockedAccounts() {
        Predicate<BankAccount> rich = a -> a.getBalance() >= 100_000;
        Predicate<BankAccount> notBlocked = a -> !blockedAccounts.isBlocked(a.getId());

        List<BankAccount> result = bank.findAccounts(rich.and(notBlocked));

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(richDebitOpen, richSavingsOpen)));
    }

    @Test
    void findRichAndUnblockedAndDebitAccounts() {
        Predicate<BankAccount> rich = a -> a.getBalance() >= 100_000;
        Predicate<BankAccount> notBlocked = a -> !blockedAccounts.isBlocked(a.getId());
        Predicate<BankAccount> debit = DebitAccount.class::isInstance;

        Predicate<BankAccount> candidates = rich.and(notBlocked).and(debit);
        List<BankAccount> result = bank.findAccounts(candidates);

        assertEquals(List.of(richDebitOpen), result);
    }

    @Test
    void findNonDebitAccountsUsingNegate() {
        Predicate<BankAccount> debit = DebitAccount.class::isInstance;
        List<BankAccount> result = bank.findAccounts(debit.negate());

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(richSavingsOpen, poorCreditOpen)));
    }

    @Test
    void findRichOrCreditAccountsUsingOr() {
        Predicate<BankAccount> rich = a -> a.getBalance() >= 100_000;
        Predicate<BankAccount> credit = CreditAccount.class::isInstance;

        List<BankAccount> result = bank.findAccounts(rich.or(credit));

        assertEquals(4, result.size());
        assertTrue(result.containsAll(List.of(richDebitOpen, richDebitBlocked, richSavingsOpen, poorCreditOpen)));
    }
}