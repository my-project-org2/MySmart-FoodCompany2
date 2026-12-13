
package pk1.DomainLayer;

// Strategy Pattern for pricing calculations
public interface PricingStrategy {

    double calculateDeliveryCost(
            double orderTotal,
            double deliveryDistance
    );

    double calculateFinalPrice(
            double orderTotal,
            double deliveryDistance
    );
}
