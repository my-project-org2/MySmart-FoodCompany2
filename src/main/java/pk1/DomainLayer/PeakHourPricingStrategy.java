
package pk1.DomainLayer;

/**
 * Pricing strategy for peak-hour delivery.
 */
public class PeakHourPricingStrategy implements PricingStrategy {

    private static final double SURCHARGE_MULTIPLIER = 1.3;

    private final PricingStrategy normalPricing =
            new NormalPricingStrategy();

    /**
     * Calculates delivery cost during peak hours.
     */
    @Override
    public double calculateDeliveryCost(
            double orderTotal,
            double deliveryDistance) {

        return normalPricing.calculateDeliveryCost(
                orderTotal,
                deliveryDistance
        ) * SURCHARGE_MULTIPLIER;
    }

    /**
     * Calculates the final price during peak hours.
     */
    @Override
    public double calculateFinalPrice(
            double orderTotal,
            double deliveryDistance) {

        return orderTotal + calculateDeliveryCost(
                orderTotal,
                deliveryDistance
        );
    }
}
