import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AccountUtilsTest {

    @Test
    void richestReturnsSpecificSubtypeAndMaxBalance() {
        DebitAccount first = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        DebitAccount second = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 5000);
        DebitAccount third = new DebitAccount(new AccountNumber("0000000003"), "Elena", 3000);
        List<DebitAccount> accounts = List.of(first, second, third);

        DebitAccount result = AccountUtils.richest(accounts);

        assertEquals(second, result);
        assertEquals(5000, result.getBalance());
    }

    @Test
    void richestOfSingleElementReturnsThatElement() {
        SavingsAccount only = new SavingsAccount(new AccountNumber("0000000001"), "Artem", 2500, 500);
        List<SavingsAccount> accounts = List.of(only);

        SavingsAccount result = AccountUtils.richest(accounts);

        assertEquals(only, result);
    }

    @Test
    void richestWithTieReturnsFirstWithMaxBalance() {
        DebitAccount first = new DebitAccount(new AccountNumber("0000000001"), "Artem", 4000);
        DebitAccount second = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 4000);
        List<DebitAccount> accounts = List.of(first, second);

        DebitAccount result = AccountUtils.richest(accounts);

        assertEquals(first, result);
    }

    @Test
    void richestOfEmptyListThrowsException() {
        List<DebitAccount> empty = List.of();

        assertThrows(IllegalArgumentException.class, () -> AccountUtils.richest(empty));
    }
}