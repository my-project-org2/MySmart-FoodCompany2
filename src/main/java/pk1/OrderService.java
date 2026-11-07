package pk1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

public class OrderService {

    private final double minOrderValue = 20.0;
    private final DeliveryService deliveryService;

    // القائمة المشتركة التي تخزن الطلبات في الذاكرة لتظهر مباشرة في لوحة المدير
    public static ObservableList<Order> allOrders = FXCollections.observableArrayList();

    // 1. مُنشئ فارغ آمن (يتجنب خطأ الـ DeliveryService)
    public OrderService() {
        this.deliveryService = null;
    }

    // 2. المُنشئ الأساسي الذي يستقبل خدمة التوصيل
    public OrderService(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // US2.1 & US2.2 & US2.3: إنشاء طلب مع التحقق من الشروط وإضافته تلقائياً للقائمة
    public Order placeOrder(int orderId, Customer customer, Restaurant restaurant, String deliveryAddress) throws IllegalArgumentException {
        if (!restaurant.isOpen()) {
            throw new IllegalArgumentException("Cannot place order from a closed restaurant.");
        }
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid delivery address.");
        }

        Order newOrder = new Order(orderId, customer, restaurant, deliveryAddress);
        allOrders.add(newOrder); // إضافة الطلب فوراً للقائمة المشتركة ليراه المدير
        return newOrder;
    }

    // إضافة الأصناف للطلب مع التحقق
    public void addItemToOrder(Order order, MenuItem item, int quantity) throws IllegalArgumentException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Item " + item.getName() + " is currently unavailable.");
        }
        order.addItem(new OrderItem(item, quantity));
    }

    // تأكيد الطلب والتحقق من الشروط النهائية وإرسال الإشعار
    public void confirmOrder(Order order, List<Driver> availableDrivers) throws IllegalArgumentException {
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot confirm an empty order.");
        }
        if (order.calculateTotal() < minOrderValue) {
            throw new IllegalArgumentException("Order total is below the minimum required value of " + minOrderValue);
        }

        order.setStatus(Order.OrderStatus.CONFIRMED);

        if (deliveryService != null) {
            deliveryService.assignDriverToOrder(order, availableDrivers);
        }
    }

    // US2.4: إلغاء الطلب
    public boolean cancelOrder(Order order) {
        if (order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            return true;
        }
        return false;
    }
}