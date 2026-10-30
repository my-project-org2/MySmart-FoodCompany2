package pk1;

public class PeakHourPricingStrategy implements PricingStrategy {
    private static final double SURCHARGE_MULTIPLIER = 1.3; // زيادة 30% خلال الذروة

    @Override
    public double calculateFinalPrice(double orderTotal, double deliveryDistance) {
        double baseCost = orderTotal + 5.0 + (deliveryDistance * 1.5);
        return baseCost * SURCHARGE_MULTIPLIER;
    }
}