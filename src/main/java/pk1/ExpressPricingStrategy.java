package pk1;

/**
 * Pricing strategy for express delivery orders.
 */
public class ExpressPricingStrategy implements PricingStrategy {

    private static final double EXPRESS_MULTIPLIER = 1.20;

    private final PricingStrategy normalPricing =
            new NormalPricingStrategy();

    /**
     * Calculates the final price for express delivery
     * by applying a 20% surcharge to the normal price.
     *
     * @param orderTotal order subtotal
     * @param deliveryDistance delivery distance in kilometers
     * @return final express order price
     */
    @Override
    public double calculateFinalPrice(double orderTotal,
                                      double deliveryDistance) {

        double normalPrice = normalPricing.calculateFinalPrice(
                orderTotal,
                deliveryDistance
        );

        return normalPrice * EXPRESS_MULTIPLIER;
    }
}