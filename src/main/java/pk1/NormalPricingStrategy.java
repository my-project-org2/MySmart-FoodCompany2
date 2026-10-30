package pk1;

public class NormalPricingStrategy implements PricingStrategy {
    private static final double BASE_DELIVERY_FEE = 5.0; // رسم توصيل ثابت
    private static final double PER_KM_FEE = 1.5;

    @Override
    public double calculateFinalPrice(double orderTotal, double deliveryDistance) {
        double deliveryCost = BASE_DELIVERY_FEE + (deliveryDistance * PER_KM_FEE);
        return orderTotal + deliveryCost;
    }
}