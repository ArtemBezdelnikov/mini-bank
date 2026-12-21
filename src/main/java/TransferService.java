public class TransferService {
    private final CommissionPolicy commissionPolicy;
    private final NotificationService notificationService;

    public TransferService(CommissionPolicy commissionPolicy, NotificationService notificationService) {
        if (commissionPolicy == null) {
            throw new IllegalArgumentException("Commission policy cannot be null");
        }
        if (notificationService == null) {
            throw new IllegalArgumentException("Notification service cannot be null");
        }
        this.commissionPolicy = commissionPolicy;
        this.notificationService = notificationService;
    }

    public boolean transfer(BankAccount from, BankAccount to, double amount) {
        if (amount <= 0 || from == null || to == null || from.equals(to)) {
            return false;
        }

        double commission = commissionPolicy.calculate(amount);
        double totalAmount = amount + commission;

        try {
            from.withdraw(totalAmount);
        } catch (IllegalArgumentException | InsufficientFundsException e) {
            return false;
        }

        to.deposit(amount);
        notificationService.notify("Transfer " + amount + " completed");
        return true;
    }
}