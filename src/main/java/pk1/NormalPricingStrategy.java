package pk1;

public class NormalPricingStrategy implements PricingStrategy {

    private static final double BASE_DELIVERY_FEE = 2.50;
    private static final double PER_KM_FEE = 1.50;
    private static final double FREE_DELIVERY_THRESHOLD = 30.00;

    /**
     * Calculates the delivery cost based on the order
     * subtotal and delivery distance.
     */
    public double calculateDeliveryCost(double orderTotal,
                                        double deliveryDistance) {

        if (!Double.isFinite(deliveryDistance)
                || deliveryDistance < 0) {
            throw new IllegalArgumentException(
                    "Invalid delivery distance."
            );
        }

        if (!Double.isFinite(orderTotal) || orderTotal < 0) {
            throw new IllegalArgumentException(
                    "Invalid order total."
            );
        }

        // Empty orders have no delivery fee.
        if (orderTotal == 0) {
            return 0.0;
        }

        // Free delivery for orders of $30 or more.
        if (orderTotal >= FREE_DELIVERY_THRESHOLD) {
            return 0.0;
        }

        // Calculate delivery fee based on distance.
        return BASE_DELIVERY_FEE
                + (deliveryDistance * PER_KM_FEE);
    }

    /**
     * Calculates the final order price including delivery.
     */
    @Override
    public double calculateFinalPrice(double orderTotal,
                                      double deliveryDistance) {

        return orderTotal
                + calculateDeliveryCost(orderTotal, deliveryDistance);
    }
}