import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LambdaSortDemo {
    public static void main(String[] args) {
        List<BankAccount> accounts = new ArrayList<>(List.of(
                new DebitAccount(new AccountNumber("0000000001"), "Artem", 5000),
                new DebitAccount(new AccountNumber("0000000002"), "Ivan", 1000),
                new SavingsAccount(new AccountNumber("0000000003"), "Elena", 15000, 1000)
        ));

        // 1. Анонимный класс
        Comparator<BankAccount> byBalanceAnonymous = new Comparator<>() {
            @Override
            public int compare(BankAccount a, BankAccount b) {
                return Double.compare(a.getBalance(), b.getBalance());
            }
        };
        accounts.sort(byBalanceAnonymous);
        System.out.println("Anonymous: " + accounts.stream().map(BankAccount::getBalance).toList());

        // 2. Эквивалентная lambda
        Comparator<BankAccount> byBalanceLambda = (a, b) -> Double.compare(a.getBalance(), b.getBalance());
        accounts.sort(byBalanceLambda);
        System.out.println("Lambda: " + accounts.stream().map(BankAccount::getBalance).toList());

        // 3. Фабричный метод Comparator + method reference
        Comparator<BankAccount> byBalanceMethodRef = Comparator.comparingDouble(BankAccount::getBalance);
        accounts.sort(byBalanceMethodRef);
        System.out.println("Method ref: " + accounts.stream().map(BankAccount::getBalance).toList());
    }
}