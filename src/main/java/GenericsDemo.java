public class GenericsDemo {
    public static void main(String[] args) {
        // Box<T>
        Box<String> text = new Box<>();
        text.set("Java");
        String s = text.get();
        System.out.println("Box<String>: " + s);

        Box<Integer> number = new Box<>();
        number.set(42);
        Integer n = number.get();
        System.out.println("Box<Integer>: " + n);

        // Pair<K, V>
        Pair<String, Integer> age = new Pair<>("Ivan", 20);
        Pair<AccountNumber, String> owner = new Pair<>(new AccountNumber("1234567890"), "Ivan");
        System.out.println("Pair 1: " + age);
        System.out.println("Pair 2: " + owner);

        // Generic methods
        String[] words = {"Java", "OOP", "Generics"};
        System.out.println("First: " + ArrayUtils.first(words));
        System.out.println("Last: " + ArrayUtils.last(words));
        System.out.println("Contains OOP: " + ArrayUtils.contains(words, "OOP"));
        System.out.println("Contains Python: " + ArrayUtils.contains(words, "Python"));
    }
}