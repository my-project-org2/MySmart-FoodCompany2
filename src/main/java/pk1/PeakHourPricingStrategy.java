package pk1;

/**
 * Pricing strategy for peak-hour delivery.
 */
public class PeakHourPricingStrategy implements PricingStrategy {

    private static final double SURCHARGE_MULTIPLIER = 1.3;

    private final PricingStrategy normalPricing =
            new NormalPricingStrategy();

    /**
     * Calculates the final price during peak hours
     * by applying a 30% surcharge to the normal price.
     *
     * @param orderTotal order subtotal
     * @param deliveryDistance delivery distance in kilometers
     * @return final price during peak hours
     */
    @Override
    public double calculateFinalPrice(double orderTotal,
                                      double deliveryDistance) {

        double normalPrice = normalPricing.calculateFinalPrice(
                orderTotal,
                deliveryDistance
        );

        return normalPrice * SURCHARGE_MULTIPLIER;
    }
}