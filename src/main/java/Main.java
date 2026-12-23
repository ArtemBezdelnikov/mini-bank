public class Main {
    public static void main(String[] args) {
        BankAccount from = new DebitAccount(new AccountNumber("0000000001"), "Artem", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("0000000002"), "Ivan", 2000);
        TransferService transferService = new TransferService(
                new NoCommission(),
                new ConsoleNotificationService()
        );

        try {
            transferService.transfer(from, to, 5000);
            System.out.println("Transfer completed");
        } catch (InsufficientFundsException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }

        System.out.println("Sender balance: " + from.getBalance());
        System.out.println("Receiver balance: " + to.getBalance());
    }
}