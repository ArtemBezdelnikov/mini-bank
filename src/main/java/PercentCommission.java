public class PercentCommission implements CommissionPolicy {
    private final double percent;

    public PercentCommission(double percent) {
        if (percent < 0) {
            throw new IllegalArgumentException("Commission percent cannot be negative");
        }
        this.percent = percent;
    }

    public double getPercent() {
        return percent;
    }

    @Override
    public double calculate(double amount) {
        if (amount <= 0) {
            return 0;
        }
        return amount * percent / 100.0;
    }
}