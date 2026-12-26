import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TransactionJournalTest {

    @Test
    void transactionsAreStoredInInsertionOrder() {
        TransactionJournal journal = new TransactionJournal();
        Transaction tx1 = new Transaction(1L, TransactionType.DEPOSIT, new AccountNumber("0000000001"), 1000, TransactionStatus.SUCCESS);
        Transaction tx2 = new Transaction(2L, TransactionType.WITHDRAWAL, new AccountNumber("0000000001"), 500, TransactionStatus.SUCCESS);

        journal.add(tx1);
        journal.add(tx2);

        List<Transaction> all = journal.findAll();
        assertEquals(2, all.size());
        assertEquals(tx1, all.get(0));
        assertEquals(tx2, all.get(1));
    }

    @Test
    void duplicateTransactionsAreAllowed() {
        TransactionJournal journal = new TransactionJournal();
        Transaction tx = new Transaction(1L, TransactionType.TRANSFER, new AccountNumber("0000000001"), 1000, TransactionStatus.SUCCESS);

        journal.add(tx);
        journal.add(tx);

        assertEquals(2, journal.size());
    }

    @Test
    void returnedListDoesNotExposeInternalState() {
        TransactionJournal journal = new TransactionJournal();
        Transaction tx1 = new Transaction(1L, TransactionType.DEPOSIT, new AccountNumber("0000000001"), 1000, TransactionStatus.SUCCESS);
        journal.add(tx1);

        List<Transaction> copy = journal.findAll();
        copy.clear();

        assertEquals(1, journal.size());
    }

    @Test
    void successfulTransferRecordsTransactionInJournal() {
        TransactionJournal journal = new TransactionJournal();
        TransferService service = new TransferService(
                new NoCommission(),
                new FakeNotificationService(),
                new BlockedAccountRegistry(),
                journal
        );
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 10000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);

        service.transfer(from, to, 3000);

        assertEquals(1, journal.size());
        Transaction recorded = journal.findAll().get(0);
        assertEquals(TransactionType.TRANSFER, recorded.type());
        assertEquals(from.getNumber(), recorded.account());
        assertEquals(3000, recorded.amount());
        assertEquals(TransactionStatus.SUCCESS, recorded.status());
    }

    @Test
    void failedTransferDoesNotRecordTransactionInJournal() {
        TransactionJournal journal = new TransactionJournal();
        TransferService service = new TransferService(
                new NoCommission(),
                new FakeNotificationService(),
                new BlockedAccountRegistry(),
                journal
        );
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 500);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);

        assertThrows(InsufficientFundsException.class, () -> service.transfer(from, to, 3000));
        assertEquals(0, journal.size());
    }
}