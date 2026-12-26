import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TransactionIndexTest {

    @Test
    void transactionCanBeFoundByEqualAccountNumber() {
        TransactionIndex index = new TransactionIndex();
        AccountNumber stored = new AccountNumber("1111111111");
        AccountNumber lookup = new AccountNumber("1111111111");
        Transaction tx = new Transaction(1L, TransactionType.TRANSFER, stored, 1000, TransactionStatus.SUCCESS);

        index.add(tx);

        List<Transaction> found = index.findByAccount(lookup);
        assertEquals(1, found.size());
        assertEquals(tx, found.get(0));
    }

    @Test
    void findByAccountReturnsEmptyListWhenAccountHasNoTransactions() {
        TransactionIndex index = new TransactionIndex();

        assertTrue(index.findByAccount(new AccountNumber("9999999999")).isEmpty());
    }

    @Test
    void modifyingReturnedListDoesNotAffectIndex() {
        TransactionIndex index = new TransactionIndex();
        AccountNumber number = new AccountNumber("1111111111");
        index.add(new Transaction(1L, TransactionType.DEPOSIT, number, 500, TransactionStatus.SUCCESS));

        List<Transaction> result = index.findByAccount(number);
        result.clear();

        assertEquals(1, index.findByAccount(number).size());
    }

    @Test
    void addingToJournalUpdatesBothJournalAndIndex() {
        TransactionIndex index = new TransactionIndex();
        TransactionJournal journal = new TransactionJournal(index);
        AccountNumber number = new AccountNumber("1111111111");
        Transaction tx = new Transaction(1L, TransactionType.TRANSFER, number, 2500, TransactionStatus.SUCCESS);

        journal.add(tx);

        assertEquals(1, journal.size());
        assertEquals(List.of(tx), journal.findAll());
        assertEquals(List.of(tx), index.findByAccount(number));
    }
}