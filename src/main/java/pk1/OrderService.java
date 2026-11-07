package pk1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

/**
 * خدمة إدارة الطلبات الأساسية في نظام SmartFood.
 * مسؤولة عن إنشاء الطلبات، إضافة العناصر، تأكيد الطلبات، وإدارتها بالكامل.
 */
public class OrderService {

    private final double minOrderValue = 20.0;
    private final DeliveryService deliveryService;

    /** القائمة المشتركة التي تخزن الطلبات في الذاكرة لتظهر مباشرة في لوحة المدير. */
    public static ObservableList<Order> allOrders = FXCollections.observableArrayList();

    /**
     * منشئ فارغ آمن (يتجنب خطأ الـ DeliveryService).
     */
    public OrderService() {
        this.deliveryService = null;
    }

    /**
     * المُنشئ الأساسي الذي يستقبل خدمة التوصيل.
     *
     * @param deliveryService خدمة التوصيل المرتبطة بالطلبات
     */
    public OrderService(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    /**
     * إنشاء طلب جديد مع التحقق من الشروط وإضافته تلقائياً للقائمة.
     *
     * @param orderId رقم التعريف الفريد للطلب
     * @param customer العميل صاحب الطلب
     * @param restaurant المطعم المطلوب الطلب منه
     * @param deliveryAddress عنوان التوصيل الخاص بالعميل
     * @return كائن الطلب الجديد المنشأ
     * @throws IllegalArgumentException إذا كان المطعم مغلقاً أو عنوان التوصيل فارغاً
     */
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

    /**
     * إضافة صنف أو وجبة إلى الطلب الحالي مع التحقق من توفره والكمية.
     *
     * @param order الطلب المراد إضافة الصنف إليه
     * @param item العنصر المراد إضافته
     * @param quantity الكمية المطلوبة
     * @throws IllegalArgumentException إذا كانت الكمية أقل من أو تساوي صفر، أو كان الصنف غير متوفر
     */
    public void addItemToOrder(Order order, MenuItem item, int quantity) throws IllegalArgumentException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Item " + item.getName() + " is currently unavailable.");
        }
        order.addItem(new OrderItem(item, quantity));
    }

    /**
     * تأكيد الطلب، التحقق من الشروط النهائية (مثل الحد الأدنى للقيمة)، وتعيين سائق للتوصيل.
     *
     * @param order الطلب المراد تأكيده
     * @param availableDrivers قائمة السائقين المتاحين حالياً للتوصيل
     * @throws IllegalArgumentException إذا كان الطلب فارغاً أو كانت قيمته أقل من الحد الأدنى المسموح به
     */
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

    /**
     * إلغاء الطلب في حال كان لا يزال في حالة الانتظار (PENDING).
     *
     * @param order الطلب المراد إلغاؤه
     * @return true إذا تم الإلغاء بنجاح، و false إذا لم يُسمح بإلغائه
     */
    public boolean cancelOrder(Order order) {
        if (order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            return true;
        }
        return false;
    }
}