import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;

class CollectionFunctionsTest {

    @Test
    void filterByPositiveBalance() {
        BankAccount zero = new DebitAccount(new AccountNumber("0000000001"), "Artem", 0);
        BankAccount positive = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 5000);
        BankAccount savings = new SavingsAccount(new AccountNumber("0000000003"), "Elena", 150000, 1000);
        List<BankAccount> accounts = List.of(zero, positive, savings);

        Predicate<BankAccount> positiveBalance = account -> account.getBalance() > 0;
        List<BankAccount> result = CollectionFunctions.filter(accounts, positiveBalance);

        assertEquals(List.of(positive, savings), result);
    }

    @Test
    void filterByRichAccounts() {
        BankAccount poor = new DebitAccount(new AccountNumber("0000000001"), "Artem", 50000);
        BankAccount richDebit = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 100_000);
        BankAccount richSavings = new SavingsAccount(new AccountNumber("0000000003"), "Elena", 250_000, 1000);
        List<BankAccount> accounts = List.of(poor, richDebit, richSavings);

        Predicate<BankAccount> rich = account -> account.getBalance() >= 100_000;
        List<BankAccount> result = CollectionFunctions.filter(accounts, rich);

        assertEquals(List.of(richDebit, richSavings), result);
    }

    @Test
    void filterDebitAccountsOnly() {
        BankAccount debit = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        BankAccount savings = new SavingsAccount(new AccountNumber("0000000002"), "Ivan", 2000, 500);
        BankAccount credit = new CreditAccount(new AccountNumber("0000000003"), "Elena", 3000, 5000);
        List<BankAccount> accounts = List.of(debit, savings, credit);

        Predicate<BankAccount> debitOnly = DebitAccount.class::isInstance;
        List<BankAccount> result = CollectionFunctions.filter(accounts, debitOnly);

        assertEquals(List.of(debit), result);
    }

    @Test
    void bankServiceFindAccountsReturnsNewFilteredList() {
        BankService bank = new BankService(
                new InMemoryRepository<>(),
                new TransferService(new NoCommission(), new FakeNotificationService())
        );
        BankAccount debit = new DebitAccount(new AccountNumber("0000000001"), "Artem", 120_000);
        BankAccount savings = new SavingsAccount(new AccountNumber("0000000002"), "Ivan", 200_000, 1000);
        bank.openAccount(debit);
        bank.openAccount(savings);

        List<BankAccount> result = bank.findAccounts(DebitAccount.class::isInstance);
        assertEquals(List.of(debit), result);

        result.clear();
        assertNotNull(bank.findAccount(debit.getId()));
    }
}