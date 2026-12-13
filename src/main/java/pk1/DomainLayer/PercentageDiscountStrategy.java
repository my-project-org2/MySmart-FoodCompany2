package pk1.DomainLayer;

/**
 * Applies a percentage-based discount.
 */
public class PercentageDiscountStrategy
        implements DiscountStrategy {

    private final double discountRate;

    public PercentageDiscountStrategy(double discountRate) {

        if (!Double.isFinite(discountRate)
                || discountRate < 0
                || discountRate > 1) {

            throw new IllegalArgumentException(
                    "Invalid discount rate."
            );
        }

        this.discountRate = discountRate;
    }

    @Override
    public double applyDiscount(double total) {

        if (!Double.isFinite(total) || total < 0) {

            throw new IllegalArgumentException(
                    "Invalid total amount."
            );
        }

        return total * (1 - discountRate);
    }
}