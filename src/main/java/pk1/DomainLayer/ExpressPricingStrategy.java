
package pk1.DomainLayer;

/**
 * Pricing strategy for express delivery orders.
 */
public class ExpressPricingStrategy implements PricingStrategy {

    private static final double EXPRESS_MULTIPLIER = 1.20;

    private final PricingStrategy normalPricing =
            new NormalPricingStrategy();

    /**
     * Calculates delivery cost for express orders.
     */
    @Override
    public double calculateDeliveryCost(
            double orderTotal,
            double deliveryDistance) {

        return normalPricing.calculateDeliveryCost(
                orderTotal,
                deliveryDistance
        );
    }

    /**
     * Calculates final price with a 20% express surcharge.
     */
    @Override
    public double calculateFinalPrice(
            double orderTotal,
            double deliveryDistance) {

        double normalPrice = normalPricing.calculateFinalPrice(
                orderTotal,
                deliveryDistance
        );

        return normalPrice * EXPRESS_MULTIPLIER;
    }
}
