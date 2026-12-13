
package pk1.DomainLayer;

/**
 * Pricing strategy for promotional offers.
 */
public class PromotionalPricingStrategy
        implements PricingStrategy {

    private final PricingStrategy normalPricing =
            new NormalPricingStrategy();

    private final DiscountStrategy discountStrategy;

    public PromotionalPricingStrategy() {
        this(new PercentageDiscountStrategy(0.15));
    }

    public PromotionalPricingStrategy(
            DiscountStrategy discountStrategy) {

        if (discountStrategy == null) {
            throw new IllegalArgumentException(
                    "Discount strategy cannot be null."
            );
        }

        this.discountStrategy = discountStrategy;
    }

    @Override
    public double calculateDeliveryCost(
            double orderTotal,
            double deliveryDistance) {

        return normalPricing.calculateDeliveryCost(
                orderTotal,
                deliveryDistance
        );
    }

    @Override
    public double calculateFinalPrice(
            double orderTotal,
            double deliveryDistance) {

        double normalPrice =
                normalPricing.calculateFinalPrice(
                        orderTotal,
                        deliveryDistance
                );

        return discountStrategy.applyDiscount(normalPrice);
    }
}
