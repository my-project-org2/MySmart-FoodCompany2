
package pk1.DomainLayer;

public class NormalPricingStrategy implements PricingStrategy {

    private static final double BASE_DELIVERY_FEE = 2.50;
    private static final double PER_KM_FEE = 1.50;
    private static final double FREE_DELIVERY_THRESHOLD = 30.00;

    /**
     * Calculates delivery cost based on order subtotal
     * and delivery distance.
     */
    @Override
    public double calculateDeliveryCost(
            double orderTotal,
            double deliveryDistance) {

        if (!Double.isFinite(orderTotal) || orderTotal < 0) {
            throw new IllegalArgumentException("Invalid order total.");
        }

        if (!Double.isFinite(deliveryDistance)
                || deliveryDistance < 0) {
            throw new IllegalArgumentException("Invalid delivery distance.");
        }

        if (orderTotal == 0) {
            return 0.0;
        }

        if (orderTotal >= FREE_DELIVERY_THRESHOLD) {
            return 0.0;
        }

        return BASE_DELIVERY_FEE + (deliveryDistance * PER_KM_FEE);
    }

    /**
     * Calculates final price including delivery cost.
     */
    @Override
    public double calculateFinalPrice(
            double orderTotal,
            double deliveryDistance) {

        return orderTotal
                + calculateDeliveryCost(orderTotal, deliveryDistance);
    }
}
