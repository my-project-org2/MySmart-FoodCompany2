package pk1;

// نمط الاستراتيجية (Strategy Pattern) لحساب السعر
public interface PricingStrategy {
    double calculateFinalPrice(double orderTotal, double deliveryDistance);
}