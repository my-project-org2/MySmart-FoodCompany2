package pk1.DomainLayer;

public class StandardOrder extends Order {

    public StandardOrder(int orderId, Customer customer,
                         Restaurant restaurant, String deliveryAddress) {

        super(orderId, customer, restaurant, deliveryAddress);
    }

    @Override
    public String getOrderType() {
        return "Standard";
    }
}