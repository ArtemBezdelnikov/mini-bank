import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    @Test
    void saveAndFindByIdReturnsSavedObject() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        AccountNumber id = new AccountNumber("0000000001");
        BankAccount account = new DebitAccount(id, "Artem", 5000);

        repo.save(account);

        assertEquals(1, repo.size());
        assertSame(account, repo.findById(id));
    }

    @Test
    void existsByIdReturnsTrueForExistingAndFalseForMissing() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        AccountNumber existing = new AccountNumber("0000000001");
        AccountNumber missing = new AccountNumber("9999999999");
        repo.save(new DebitAccount(existing, "Artem", 1000));

        assertTrue(repo.existsById(existing));
        assertFalse(repo.existsById(missing));
    }

    @Test
    void sizeIncreasesAfterSavingNewId() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        assertEquals(0, repo.size());

        repo.save(new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000));
        assertEquals(1, repo.size());

        repo.save(new DebitAccount(new AccountNumber("0000000002"), "Petr", 2000));
        assertEquals(2, repo.size());
    }

    @Test
    void savingSameIdReplacesOldValue() {
        Repository<AccountNumber, BankAccount> repository = new InMemoryRepository<>();
        AccountNumber id = new AccountNumber("0000000001");
        BankAccount oldAccount = new DebitAccount(id, "Ivan", 1000);
        BankAccount newAccount = new DebitAccount(id, "Petr", 5000);

        repository.save(oldAccount);
        repository.save(newAccount);

        assertEquals(1, repository.size());
        assertSame(newAccount, repository.findById(id));
    }

    @Test
    void deleteByIdRemovesExistingObject() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        AccountNumber id = new AccountNumber("0000000001");
        repo.save(new DebitAccount(id, "Ivan", 1000));

        assertTrue(repo.deleteById(id));
        assertFalse(repo.existsById(id));
        assertNull(repo.findById(id));
        assertEquals(0, repo.size());
        assertFalse(repo.deleteById(id));
    }

    @Test
    void findAllReturnsAllSavedValues() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        BankAccount acc1 = new DebitAccount(new AccountNumber("0000000001"), "Ivan", 1000);
        BankAccount acc2 = new DebitAccount(new AccountNumber("0000000002"), "Petr", 2000);

        repo.save(acc1);
        repo.save(acc2);

        List<BankAccount> all = repo.findAll();
        assertEquals(2, all.size());
        assertTrue(all.contains(acc1));
        assertTrue(all.contains(acc2));
    }

    @Test
    void saveNullThrowsException() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();

        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
        assertEquals(0, repo.size());
    }
}