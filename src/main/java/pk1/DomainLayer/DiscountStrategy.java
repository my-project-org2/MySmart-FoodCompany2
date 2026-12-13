package pk1.DomainLayer;

/**
 * Strategy interface for calculating discounts.
 */
public interface DiscountStrategy {

    double applyDiscount(double total);
}