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

    @Test
    void removeRejectedRemovesOnlyRejectedTransactionsSafely() {
        TransactionJournal journal = new TransactionJournal();
        Transaction success1 = new Transaction(1L, TransactionType.DEPOSIT, new AccountNumber("0000000001"), 1000, TransactionStatus.SUCCESS);
        Transaction rejected1 = new Transaction(2L, TransactionType.TRANSFER, new AccountNumber("0000000001"), 5000, TransactionStatus.REJECTED);
        Transaction success2 = new Transaction(3L, TransactionType.WITHDRAWAL, new AccountNumber("0000000001"), 300, TransactionStatus.SUCCESS);
        Transaction rejected2 = new Transaction(4L, TransactionType.TRANSFER, new AccountNumber("0000000002"), 9000, TransactionStatus.REJECTED);

        journal.add(success1);
        journal.add(rejected1);
        journal.add(success2);
        journal.add(rejected2);

        journal.removeRejected();

        List<Transaction> remaining = journal.findAll();
        assertEquals(2, remaining.size());
        assertEquals(List.of(success1, success2), remaining);
    }

    @Test
    void findByAccountReturnsOnlyMatchingTransactionsInOrder() {
        TransactionJournal journal = new TransactionJournal();
        AccountNumber acc1 = new AccountNumber("0000000001");
        AccountNumber acc2 = new AccountNumber("0000000002");

        Transaction tx1 = new Transaction(1L, TransactionType.TRANSFER, acc1, 1000, TransactionStatus.SUCCESS);
        Transaction tx2 = new Transaction(2L, TransactionType.TRANSFER, acc2, 2000, TransactionStatus.SUCCESS);
        Transaction tx3 = new Transaction(3L, TransactionType.WITHDRAWAL, acc1, 500, TransactionStatus.SUCCESS);

        journal.add(tx1);
        journal.add(tx2);
        journal.add(tx3);

        List<Transaction> found = journal.findByAccount(new AccountNumber("0000000001"));
        assertEquals(List.of(tx1, tx3), found);
    }

    @Test
    void findByAccountReturnsEmptyListWhenNoMatches() {
        TransactionJournal journal = new TransactionJournal();
        journal.add(new Transaction(1L, TransactionType.DEPOSIT, new AccountNumber("0000000001"), 1000, TransactionStatus.SUCCESS));

        List<Transaction> found = journal.findByAccount(new AccountNumber("9999999999"));
        assertTrue(found.isEmpty());
    }
}