public class TransferService {
    private static final double TRANSFER_LIMIT = 50_000;

    private final CommissionPolicy commissionPolicy;
    private final NotificationService notificationService;
    private final BlockedAccountRegistry blockedAccounts;
    private final TransactionJournal journal;

    public TransferService(CommissionPolicy commissionPolicy, NotificationService notificationService) {
        this(commissionPolicy, notificationService, new BlockedAccountRegistry(), new TransactionJournal());
    }

    public TransferService(
            CommissionPolicy commissionPolicy,
            NotificationService notificationService,
            BlockedAccountRegistry blockedAccounts
    ) {
        this(commissionPolicy, notificationService, blockedAccounts, new TransactionJournal());
    }

    public TransferService(
            CommissionPolicy commissionPolicy,
            NotificationService notificationService,
            BlockedAccountRegistry blockedAccounts,
            TransactionJournal journal
    ) {
        if (commissionPolicy == null) {
            throw new IllegalArgumentException("Commission policy cannot be null");
        }
        if (notificationService == null) {
            throw new IllegalArgumentException("Notification service cannot be null");
        }
        if (blockedAccounts == null) {
            throw new IllegalArgumentException("Blocked account registry cannot be null");
        }
        if (journal == null) {
            throw new IllegalArgumentException("Transaction journal cannot be null");
        }
        this.commissionPolicy = commissionPolicy;
        this.notificationService = notificationService;
        this.blockedAccounts = blockedAccounts;
        this.journal = journal;
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Accounts cannot be null");
        }
        if (blockedAccounts.isBlocked(from.getNumber())) {
            throw new IllegalStateException("Source account is blocked");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (from.equals(to)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (amount > TRANSFER_LIMIT) {
            throw new TransferLimitExceededException("Transfer limit exceeded");
        }

        double commission = commissionPolicy.calculate(amount);
        double totalAmount = amount + commission;

        from.withdraw(totalAmount);
        to.deposit(amount);

        journal.add(new Transaction(
                (long) (journal.size() + 1),
                TransactionType.TRANSFER,
                from.getNumber(),
                amount,
                TransactionStatus.SUCCESS
        ));
        notificationService.notify("Transfer " + amount + " completed");
    }
}