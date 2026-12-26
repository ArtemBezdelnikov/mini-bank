import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TransactionJournal {
    private final List<Transaction> transactions = new ArrayList<>();
    private final TransactionIndex index;

    public TransactionJournal() {
        this(new TransactionIndex());
    }

    public TransactionJournal(TransactionIndex index) {
        if (index == null) {
            throw new IllegalArgumentException("Transaction index must not be null");
        }
        this.index = index;
    }

    public void add(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction must not be null");
        }
        transactions.add(transaction);
        index.add(transaction);
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    public List<Transaction> findByAccount(AccountNumber number) {
        return index.findByAccount(number);
    }

    public void removeRejected() {
        Iterator<Transaction> iterator = transactions.iterator();
        while (iterator.hasNext()) {
            Transaction tx = iterator.next();
            if (tx.status() == TransactionStatus.REJECTED) {
                iterator.remove();
            }
        }
    }

    public int size() {
        return transactions.size();
    }
}