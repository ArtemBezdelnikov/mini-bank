import java.util.List;
import java.util.function.Predicate;

public class BankService {
    private final Repository<AccountNumber, BankAccount> accounts;
    private final TransferService transferService;

    public BankService(
            Repository<AccountNumber, BankAccount> accounts,
            TransferService transferService
    ) {
        if (accounts == null) {
            throw new IllegalArgumentException("Accounts repository cannot be null");
        }
        if (transferService == null) {
            throw new IllegalArgumentException("Transfer service cannot be null");
        }
        this.accounts = accounts;
        this.transferService = transferService;
    }

    public void openAccount(BankAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        accounts.save(account);
    }

    public BankAccount findAccount(AccountNumber number) {
        if (number == null) {
            return null;
        }
        return accounts.findById(number);
    }

    public boolean closeAccount(AccountNumber number) {
        if (number == null) {
            return false;
        }
        return accounts.deleteById(number);
    }

    public void transfer(AccountNumber fromNumber, AccountNumber toNumber, double amount) {
        if (fromNumber == null || toNumber == null) {
            throw new IllegalArgumentException("Account numbers cannot be null");
        }
        BankAccount from = accounts.findById(fromNumber);
        if (from == null) {
            throw new IllegalArgumentException("Source account not found: " + fromNumber);
        }
        BankAccount to = accounts.findById(toNumber);
        if (to == null) {
            throw new IllegalArgumentException("Target account not found: " + toNumber);
        }
        transferService.transfer(from, to, amount);
    }

    public List<BankAccount> findAccounts(Predicate<? super BankAccount> condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition predicate must not be null");
        }
        return CollectionFunctions.filter(accounts.findAll(), condition);
    }
}