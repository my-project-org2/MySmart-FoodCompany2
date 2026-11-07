package pk1;

import java.util.ArrayList;
import java.util.List;

/**
 * يمثل هذا الكلاس طلب الطعام في نظام التوصيل الذكي.
 * يحتوي على تفاصيل العميل، المطعم، الأصناف المطلوبة، وحالة الطلب.
 *
 * @author Noor Shakhsher
 * @version 1.0
 */
public class Order {

    /**
     * الحالات الممكنة لتتبع دورة حياة الطلب في النظام.
     */
    public enum OrderStatus {
        PENDING, CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    }

    private int orderId;
    private Customer customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private OrderStatus status;
    private String deliveryAddress;

    /**
     * مُنشئ لإنشاء طلب جديد باستخدام معرف الطلب، العميل، المطعم، وعنوان التوصيل.
     * تبدأ حالة الطلب افتراضياً بـ PENDING.
     *
     * @param orderId معرف الطلب الفريد
     * @param customer العميل صاحب الطلب
     * @param restaurant المطعم المطلوب منه
     * @param deliveryAddress عنوان التوصيل الخاص بالطلب
     */
    public Order(int orderId, Customer customer, Restaurant restaurant, String deliveryAddress) {
        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.deliveryAddress = deliveryAddress;
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING; // الحالة الافتراضية
    }

    /**
     * يجلب معرف الطلب الفريد.
     *
     * @return رقم معرف الطلب
     */
    public int getOrderId() { return orderId; }

    /**
     * يجلب كائن العميل المرتبط بهذا الطلب.
     *
     * @return العميل صاحب الطلب
     */
    public Customer getCustomer() { return customer; }

    /**
     * يجلب كائن المطعم الذي تم طلب الطعام منه.
     *
     * @return المطعم المرتبط بالطلب
     */
    public Restaurant getRestaurant() { return restaurant; }

    /**
     * يجلب قائمة الأصناف الموجودة داخل الطلب.
     *
     * @return قائمة عناصر الطلب (List of OrderItem)
     */
    public List<OrderItem> getItems() { return items; }

    /**
     * يجلب الحالة الحالية للطلب.
     *
     * @return حالة الطلب الحالية (OrderStatus)
     */
    public OrderStatus getStatus() { return status; }

    /**
     * يحدد حالة جديدة للطلب.
     *
     * @param status الحالة المراد تعيينها
     */
    public void setStatus(OrderStatus status) { this.status = status; }

    /**
     * يجلب عنوان التوصيل الخاص بالطلب.
     *
     * @return نص عنوان التوصيل
     */
    public String getDeliveryAddress() { return deliveryAddress; }

    /**
     * يضيف عنصراً جديداً إلى قائمة أصناف الطلب.
     *
     * @param item العنصر المراد إضافته (OrderItem)
     */
    public void addItem(OrderItem item) {
        items.add(item);
    }

    /**
     * يحسب المجموع الكلي لسعر الطلب بناءً على الأصناف المضافة (US2.1).
     *
     * @return المجموع الإجمالي لسعر الطلب
     */
    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * دالة مساعدة لجلب المبلغ الإجمالي للطلب.
     *
     * @return المبلغ الإجمالي للطلب
     */
    public double getTotalAmount() {
        return calculateTotal();
    }
}