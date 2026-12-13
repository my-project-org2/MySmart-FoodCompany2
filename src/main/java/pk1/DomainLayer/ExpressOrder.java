package pk1.DomainLayer;

public class ExpressOrder extends Order {

    private static final double EXPRESS_FEE = 10.0;

    public ExpressOrder(int orderId, Customer customer,
                        Restaurant restaurant, String deliveryAddress) {

        super(orderId, customer, restaurant, deliveryAddress);
    }

    @Override
    public String getOrderType() {
        return "Express";
    }

    @Override
    public double getAdditionalDeliveryFee() {
        return EXPRESS_FEE;
    }
}