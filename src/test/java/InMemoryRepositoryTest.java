import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    @Test
    void saveAndFindBankAccount() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        BankAccount account = new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000);

        repo.save(account);

        assertEquals(1, repo.size());
        assertTrue(repo.existsById(new AccountNumber("0000000001")));
        assertEquals(account, repo.findById(new AccountNumber("0000000001")));
    }

    @Test
    void saveNullThrowsException() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();

        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
        assertEquals(0, repo.size());
    }

    @Test
    void saveDuplicateIdReplacesExistingEntity() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        AccountNumber id = new AccountNumber("0000000001");
        BankAccount first = new DebitAccount(id, "Artem", 1000);
        BankAccount updated = new DebitAccount(id, "Artem", 9000);

        repo.save(first);
        repo.save(updated);

        assertEquals(1, repo.size());
        assertEquals(9000, repo.findById(id).getBalance());
    }

    @Test
    void findMissingEntityReturnsNull() {
        Repository<AccountNumber, BankAccount> repo = new InMemoryRepository<>();
        AccountNumber missingId = new AccountNumber("9999999999");

        assertNull(repo.findById(missingId));
        assertFalse(repo.existsById(missingId));
    }

    @Test
    void worksWithTransactionsAsWell() {
        Repository<Long, Transaction> repo = new InMemoryRepository<>();
        Transaction tx = new Transaction(
                1L,
                TransactionType.DEPOSIT,
                new AccountNumber("0000000001"),
                3000,
                TransactionStatus.SUCCESS
        );

        repo.save(tx);

        assertEquals(1, repo.size());
        assertTrue(repo.existsById(1L));
        assertEquals(tx, repo.findById(1L));
    }
}