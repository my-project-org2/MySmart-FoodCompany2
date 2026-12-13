package pk1.ServiceLayer;

import pk1.PersistenceLayer.OrderRepository;
import javafx.collections.ObservableList;
import pk1.DomainLayer.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service responsible for managing food orders,
 * pricing, delivery costs, and notifications.
 */
public class OrderService {

    private static final double MIN_ORDER_VALUE = 20.0;

    private final DeliveryService deliveryService;
    private final NotificationService notificationService;

    private PricingStrategy pricingStrategy =
            new NormalPricingStrategy();

    private static final OrderRepository orderRepository =
            new OrderRepository();

    public static ObservableList<Order> allOrders =
            orderRepository.findAll();

    // ================= CONSTRUCTORS =================

    public OrderService() {
        this(null, new NotificationService());
    }

    public OrderService(DeliveryService deliveryService) {
        this(deliveryService, new NotificationService());
    }

    public OrderService(
            DeliveryService deliveryService,
            NotificationService notificationService) {

        if (notificationService == null) {
            throw new IllegalArgumentException(
                    "Notification service cannot be null."
            );
        }

        this.deliveryService = deliveryService;
        this.notificationService = notificationService;
    }

    // ================= ORDER CREATION =================

    public Order placeOrder(
            int orderId,
            Customer customer,
            Restaurant restaurant,
            String deliveryAddress) {

        return placeOrder(
                orderId,
                customer,
                restaurant,
                deliveryAddress,
                "Standard",
                null
        );
    }

    public Order placeOrder(
            int orderId,
            Customer customer,
            Restaurant restaurant,
            String deliveryAddress,
            String orderType,
            LocalDateTime scheduledTime) {

        if (restaurant == null || !restaurant.isOpen()) {
            throw new IllegalArgumentException(
                    "Cannot place order from a closed restaurant."
            );
        }

        if (deliveryAddress == null ||
                deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid delivery address."
            );
        }

        if (orderType == null) {
            throw new IllegalArgumentException(
                    "Order type cannot be null."
            );
        }

        Order newOrder;

        switch (orderType) {

            case "Standard":
                newOrder = new StandardOrder(
                        orderId,
                        customer,
                        restaurant,
                        deliveryAddress
                );
                break;

            case "Express":
                newOrder = new ExpressOrder(
                        orderId,
                        customer,
                        restaurant,
                        deliveryAddress
                );
                break;

            case "Scheduled":
                newOrder = new ScheduledOrder(
                        orderId,
                        customer,
                        restaurant,
                        deliveryAddress,
                        scheduledTime
                );
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid order type."
                );
        }

        newOrder.validateOrderType();

        // Observer Pattern
        newOrder.addObserver(
                new CustomerNotificationObserver(
                        notificationService
                )
        );

        OrderEventLog.registerOrderObserver(newOrder);

        orderRepository.save(newOrder);

        return newOrder;
    }

    // ================= ADD ORDER ITEMS =================

    public void addItemToOrder(
            Order order,
            MenuItem item,
            int quantity) {

        if (order == null || item == null) {
            throw new IllegalArgumentException(
                    "Order and item cannot be null."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        if (!item.isAvailable()) {
            throw new IllegalArgumentException(
                    "Item " + item.getName()
                            + " is currently unavailable."
            );
        }

        order.addItem(new OrderItem(item, quantity));
    }

    // ================= CONFIRM ORDER =================

    public void confirmOrder(
            Order order,
            List<Driver> availableDrivers) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending orders can be confirmed."
            );
        }

        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot confirm an empty order."
            );
        }

        if (order.calculateTotal() < MIN_ORDER_VALUE) {
            throw new IllegalArgumentException(
                    "Order total is below the minimum required value of "
                            + MIN_ORDER_VALUE
            );
        }

        order.validateOrderType();

        order.setStatus(Order.OrderStatus.CONFIRMED);

        if (deliveryService != null) {
            deliveryService.assignDriverToOrder(
                    order,
                    availableDrivers
            );
        }
    }

    // ================= CANCEL ORDER =================

    /**
     * Cancels an order only when its status is PENDING.
     *
     * @param order order to cancel
     * @return true if cancelled successfully
     */
    public boolean cancelOrder(Order order) {

        if (order == null) {
            return false;
        }

        if (order.getStatus() != Order.OrderStatus.PENDING) {
            return false;
        }

        order.setStatus(Order.OrderStatus.CANCELLED);

        return true;
    }

    // ================= PRICING STRATEGY =================

    public void setPricingStrategy(
            PricingStrategy pricingStrategy) {

        if (pricingStrategy == null) {
            throw new IllegalArgumentException(
                    "Pricing strategy cannot be null."
            );
        }

        this.pricingStrategy = pricingStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public void selectPricingStrategy(String pricingType) {

        if (pricingType == null) {
            throw new IllegalArgumentException(
                    "Pricing type cannot be null."
            );
        }

        switch (pricingType) {

            case "Normal":
                setPricingStrategy(
                        new NormalPricingStrategy()
                );
                break;

            case "Peak Hour":
                setPricingStrategy(
                        new PeakHourPricingStrategy()
                );
                break;

            case "Express":
                setPricingStrategy(
                        new ExpressPricingStrategy()
                );
                break;

            case "Promotional":
                setPricingStrategy(
                        new PromotionalPricingStrategy()
                );
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid pricing type."
                );
        }
    }

    public String getPricingType() {

        if (pricingStrategy instanceof PeakHourPricingStrategy) {
            return "Peak Hour";
        }

        if (pricingStrategy instanceof ExpressPricingStrategy) {
            return "Express";
        }

        if (pricingStrategy instanceof PromotionalPricingStrategy) {
            return "Promotional";
        }

        if (pricingStrategy instanceof NormalPricingStrategy) {
            return "Normal";
        }

        return pricingStrategy.getClass().getSimpleName();
    }

    // ================= DELIVERY COST =================

    public double calculateDeliveryFee(
            double subtotal,
            double deliveryDistance) {

        return pricingStrategy.calculateDeliveryCost(
                subtotal,
                deliveryDistance
        );
    }

    // ================= PRICE PREVIEW =================

    public double calculateFinalPrice(
            double subtotal,
            double deliveryDistance) {

        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                    "Invalid order total."
            );
        }

        if (!Double.isFinite(deliveryDistance)
                || deliveryDistance < 0) {
            throw new IllegalArgumentException(
                    "Invalid delivery distance."
            );
        }

        return pricingStrategy.calculateFinalPrice(
                subtotal,
                deliveryDistance
        );
    }

    // ================= FINAL ORDER PRICE =================

    public double calculateFinalPrice(
            Order order,
            double deliveryDistance) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null."
            );
        }

        double subtotal = order.calculateTotal();

        double deliveryFee = calculateDeliveryFee(
                subtotal,
                deliveryDistance
        );

        double baseWithDelivery = subtotal + deliveryFee;

        double finalPrice = calculateFinalPrice(
                subtotal,
                deliveryDistance
        );

        double additionalFee = order.getAdditionalDeliveryFee();
        if (additionalFee > 0
                && !(pricingStrategy instanceof ExpressPricingStrategy)) {
            finalPrice += additionalFee;
        }

        double adjustment = finalPrice - baseWithDelivery;

        order.setDeliveryDistance(deliveryDistance);
        order.setDeliveryFee(deliveryFee);
        order.setPricingAdjustment(adjustment);
        order.setPricingType(getPricingType());

        return finalPrice;
    }
}
