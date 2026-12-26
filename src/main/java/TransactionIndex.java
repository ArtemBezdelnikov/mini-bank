import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransactionIndex {
    private final Map<AccountNumber, List<Transaction>> byAccount = new HashMap<>();

    public void add(Transaction tx) {
        if (tx == null) {
            throw new IllegalArgumentException("Transaction must not be null");
        }
        AccountNumber number = tx.account();
        List<Transaction> list = byAccount.get(number);
        if (list == null) {
            list = new ArrayList<>();
            byAccount.put(number, list);
        }
        list.add(tx);
    }

    public List<Transaction> findByAccount(AccountNumber number) {
        if (number == null) {
            return List.of();
        }
        List<Transaction> list = byAccount.get(number);
        if (list == null) {
            return List.of();
        }
        return new ArrayList<>(list); // возвращаем копию, чтобы не раскрывать внутренний список
    }
}