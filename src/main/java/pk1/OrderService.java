package pk1;

public class OrderService {

    private double minOrderValue = 20.0; // حد أدنى للطلب 20

    // US2.1 & US2.2 & US2.3: إنشاء طلب مع التحقق من الشروط
    public Order placeOrder(int orderId, Customer customer, Restaurant restaurant, String deliveryAddress) throws IllegalArgumentException {

        // التحقق من أن المطعم مفتوح
        if (!restaurant.isOpen()) {
            throw new IllegalArgumentException("Cannot place order from a closed restaurant.");
        }

        // التحقق من صحة العنوان
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid delivery address.");
        }

        return new Order(orderId, customer, restaurant, deliveryAddress);
    }

    // إضافة الأصناف للطلب مع التحقق
    public void addItemToOrder(Order order, MenuItem item, int quantity) throws IllegalArgumentException {
        // رفض الكميات غير الصالحة (US2.2)
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        // رفض الأصناف غير المتوفرة (US2.2)
        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Item " + item.getName() + " is currently unavailable.");
        }

        order.addItem(new OrderItem(item, quantity));
    }

    // تأكيد الطلب والتحقق من الشروط النهائية
    public void confirmOrder(Order order) throws IllegalArgumentException {
        // رفض الطلبات الفارغة (US2.2)
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot confirm an empty order.");
        }

        // رفض الطلبات أقل من الحد الأدنى (US2.3)
        if (order.calculateTotal() < minOrderValue) {
            throw new IllegalArgumentException("Order total is below the minimum required value of " + minOrderValue);
        }

        order.setStatus(Order.OrderStatus.CONFIRMED);
    }

    // US2.4: إلغاء الطلب
    public boolean cancelOrder(Order order) {
        // يمكن إلغاء الطلبات في حالة Pending فقط
        if (order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            return true;
        }
        // لا يمكن إلغاء الطلب بعد دخوله مرحلة التحضير أو بعدها
        return false;
    }
}