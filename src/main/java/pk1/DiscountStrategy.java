package pk1;

/**
 * Strategy interface for calculating discounts.
 */
public interface DiscountStrategy {

    double applyDiscount(double total);
}