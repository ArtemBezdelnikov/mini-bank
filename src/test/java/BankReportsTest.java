import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class BankReportsTest {

    @Test
    void emptyJournalReturnsEmptyMaps() {
        BankReports reports = new BankReports();
        List<Transaction> empty = List.of();

        assertTrue(reports.countByAccount(empty).isEmpty());
        assertTrue(reports.totalAmountByAccount(empty).isEmpty());
    }

    @Test
    void singleAccountSingleTransaction() {
        BankReports reports = new BankReports();
        AccountNumber acc = new AccountNumber("1111111111");
        List<Transaction> transactions = List.of(
                new Transaction(1L, TransactionType.TRANSFER, acc, 1500.0, TransactionStatus.SUCCESS)
        );

        assertEquals(Map.of(acc, 1), reports.countByAccount(transactions));
        assertEquals(Map.of(acc, 1500.0), reports.totalAmountByAccount(transactions));
    }

    @Test
    void multipleAccountsAndMultipleTransactionsAggregateCorrectly() {
        BankReports reports = new BankReports();
        AccountNumber acc1 = new AccountNumber("1111111111");
        AccountNumber acc2 = new AccountNumber("2222222222");

        List<Transaction> transactions = List.of(
                new Transaction(1L, TransactionType.TRANSFER, acc1, 1000.0, TransactionStatus.SUCCESS),
                new Transaction(2L, TransactionType.TRANSFER, acc2, 2000.0, TransactionStatus.SUCCESS),
                new Transaction(3L, TransactionType.WITHDRAWAL, acc1, 500.0, TransactionStatus.SUCCESS)
        );

        Map<AccountNumber, Integer> counts = reports.countByAccount(transactions);
        Map<AccountNumber, Double> totals = reports.totalAmountByAccount(transactions);

        assertEquals(2, counts.size());
        assertEquals(2, counts.get(acc1));
        assertEquals(1, counts.get(acc2));

        assertEquals(2, totals.size());
        assertEquals(1500.0, totals.get(acc1));
        assertEquals(2000.0, totals.get(acc2));
    }

    @Test
    void distinctAccountNumberInstancesWithSameValueAggregateIntoOneEntry() {
        BankReports reports = new BankReports();
        AccountNumber firstInstance = new AccountNumber("1111111111");
        AccountNumber secondInstance = new AccountNumber("1111111111");

        List<Transaction> transactions = List.of(
                new Transaction(1L, TransactionType.TRANSFER, firstInstance, 700.0, TransactionStatus.SUCCESS),
                new Transaction(2L, TransactionType.TRANSFER, secondInstance, 300.0, TransactionStatus.SUCCESS)
        );

        Map<AccountNumber, Integer> counts = reports.countByAccount(transactions);
        Map<AccountNumber, Double> totals = reports.totalAmountByAccount(transactions);

        assertEquals(1, counts.size());
        assertEquals(2, counts.get(new AccountNumber("1111111111")));

        assertEquals(1, totals.size());
        assertEquals(1000.0, totals.get(new AccountNumber("1111111111")));
    }
}