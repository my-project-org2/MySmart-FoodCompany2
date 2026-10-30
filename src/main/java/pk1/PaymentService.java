package pk1;

public class PaymentService {

    public boolean processCashPayment(Order order, double amountPaid) {
        double totalDue = order.calculateTotal();
        if (amountPaid >= totalDue) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
            return true;
        }
        return false; // المبلغ لا يكفي
    }
}