
package pk1.ServiceLayer;

import pk1.PersistenceLayer.OrderRepository;
import javafx.collections.ObservableList;
import pk1.DomainLayer.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class responsible for managing food orders.
 * It handles order creation, item management, order confirmation,
 * cancellation, pricing strategies, delivery fees, and notifications.
 *
 * This class acts as an intermediary between the domain layer
 * and the persistence layer.
 *
 * @author Project Team
 * @version 1.0
 */
public class OrderService {

    /**
     * Minimum required order value for confirming an order.
     */
    private static final double MIN_ORDER_VALUE = 20.0;

    /**
     * Service responsible for managing delivery operations
     * and assigning drivers to orders.
     */
    private final DeliveryService deliveryService;

    /**
     * Service responsible for sending notifications
     * when order-related events occur.
     */
    private final NotificationService notificationService;

    /**
     * Current pricing strategy used to calculate delivery
     * costs and final order prices.
     *
     * The default strategy is NormalPricingStrategy.
     */
    private PricingStrategy pricingStrategy =
            new NormalPricingStrategy();

    /**
     * Repository responsible for saving and retrieving orders.
     */
    private static final OrderRepository orderRepository =
            new OrderRepository();

    /**
     * Observable list containing all orders retrieved
     * from the order repository.
     */
    public static ObservableList<Order> allOrders =
            orderRepository.findAll();

    // ================= CONSTRUCTORS =================

    /**
     * Creates an OrderService with no delivery service
     * and initializes a default notification service.
     */
    public OrderService() {
        this(null, new NotificationService());
    }

    /**
     * Creates an OrderService with the specified delivery service
     * and initializes a default notification service.
     *
     * @param deliveryService service used to manage deliveries;
     *                        may be null if delivery management is not required
     */
    public OrderService(DeliveryService deliveryService) {
        this(deliveryService, new NotificationService());
    }

    /**
     * Creates an OrderService with the specified delivery
     * and notification services.
     *
     * @param deliveryService service used to manage deliveries;
     *                        may be null
     * @param notificationService service used to send notifications;
     *                            must not be null
     * @throws IllegalArgumentException if notificationService is null
     */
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

    /**
     * Creates a standard food order for the specified customer
     * and restaurant.
     *
     * @param orderId unique identifier of the order
     * @param customer customer placing the order
     * @param restaurant restaurant receiving the order
     * @param deliveryAddress address where the order should be delivered
     * @return the newly created standard order
     * @throws IllegalArgumentException if the restaurant is closed,
     *                                  the delivery address is invalid,
     *                                  or the order type is invalid
     */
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

    /**
     * Creates a new order according to the specified order type.
     *
     * Supported order types are Standard, Express, and Scheduled.
     * The method validates the restaurant and delivery address,
     * attaches notification observers, and saves the order
     * in the repository.
     *
     * @param orderId unique identifier of the order
     * @param customer customer placing the order
     * @param restaurant restaurant receiving the order
     * @param deliveryAddress address where the order should be delivered
     * @param orderType type of order (Standard, Express, or Scheduled)
     * @param scheduledTime date and time for scheduled orders;
     *                     may be null for other order types
     * @return the newly created order
     * @throws IllegalArgumentException if the restaurant is null or closed,
     *                                  the address is invalid,
     *                                  the order type is null or invalid
     */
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

    /**
     * Adds a menu item to an existing order.
     *
     * The method checks that the order and item are valid,
     * the quantity is positive, and the menu item is available.
     *
     * @param order order to which the item will be added
     * @param item menu item to add
     * @param quantity number of units to add
     * @throws IllegalArgumentException if the order or item is null,
     *                                  quantity is invalid,
     *                                  or the item is unavailable
     */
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

    /**
     * Confirms a pending order after validating its contents
     * and checking that its total value meets the minimum requirement.
     *
     * If a delivery service is available, the method also attempts
     * to assign an available driver to the order.
     *
     * @param order order to confirm
     * @param availableDrivers list of drivers available for delivery
     * @throws IllegalArgumentException if the order is null,
     *                                  empty, or below the minimum value
     * @throws IllegalStateException if the order is not pending
     */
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
     * Cancels an order only when its current status is PENDING.
     *
     * The order status is changed to CANCELLED if the operation
     * is successful.
     *
     * @param order order to cancel
     * @return true if the order was successfully cancelled;
     *         false if the order is null or cannot be cancelled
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

    /**
     * Sets the pricing strategy used by this service.
     *
     * @param pricingStrategy pricing strategy to apply
     * @throws IllegalArgumentException if the pricing strategy is null
     */
    public void setPricingStrategy(
            PricingStrategy pricingStrategy) {

        if (pricingStrategy == null) {
            throw new IllegalArgumentException(
                    "Pricing strategy cannot be null."
            );
        }

        this.pricingStrategy = pricingStrategy;
    }

    /**
     * Returns the currently selected pricing strategy.
     *
     * @return current pricing strategy
     */
    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    /**
     * Selects a pricing strategy based on the provided name.
     *
     * Supported strategies are Normal, Peak Hour, Express,
     * and Promotional.
     *
     * @param pricingType name of the pricing strategy
     * @throws IllegalArgumentException if pricingType is null
     *                                  or does not match a supported strategy
     */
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

    /**
     * Returns the name of the currently active pricing strategy.
     *
     * @return name of the active pricing strategy
     */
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

    /**
     * Calculates the delivery fee using the currently selected
     * pricing strategy.
     *
     * @param subtotal total price of the order items
     * @param deliveryDistance delivery distance
     * @return calculated delivery cost
     */
    public double calculateDeliveryFee(
            double subtotal,
            double deliveryDistance) {

        return pricingStrategy.calculateDeliveryCost(
                subtotal,
                deliveryDistance
        );
    }

    // ================= PRICE PREVIEW =================

    /**
     * Calculates the final price of an order using the specified
     * subtotal and delivery distance.
     *
     * This method validates the input values before performing
     * the price calculation.
     *
     * @param subtotal total price of the order items
     * @param deliveryDistance distance required for delivery
     * @return calculated final order price
     * @throws IllegalArgumentException if subtotal or deliveryDistance
     *                                  is negative, infinite, or NaN
     */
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

    /**
     * Calculates the final price of an existing order.
     *
     * The calculation includes the order subtotal, delivery fee,
     * pricing adjustments, and any additional delivery fee.
     * The method also updates the order with its delivery distance,
     * delivery fee, pricing adjustment, and pricing type.
     *
     * @param order order whose final price should be calculated
     * @param deliveryDistance distance required for delivery
     * @return final price of the order
     * @throws IllegalArgumentException if the order is null
     */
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
