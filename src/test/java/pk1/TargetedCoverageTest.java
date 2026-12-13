package pk1;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.LoginFrame;
import pk1.PresentationLayer.OrdersPage;
import pk1.PresentationLayer.DeliveryDriverDashboard;
import pk1.DomainLayer.Order;
import pk1.ServiceLayer.AuthService;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TargetedCoverageTest {
    @BeforeAll static void startFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try { Platform.startup(latch::countDown); }
        catch (IllegalStateException alreadyStarted) { latch.countDown(); }
        assertTrue(latch.await(10, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }
    private static void fx(Callable<Void> action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action);
        Platform.runLater(task);
        task.get(25, TimeUnit.SECONDS);
    }
    private static Object call(Object target, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(name, types);
        m.setAccessible(true);
        return m.invoke(target, args);
    }
    private static List<String> labels(Node node) {
        List<String> result = new ArrayList<>();
        if (node instanceof Label label) result.add(label.getText());
        if (node instanceof Parent parent)
            for (Node child : parent.getChildrenUnmodifiable()) result.addAll(labels(child));
        return result;
    }
    private static void dialog(String title, String... expected) throws Exception {
        // Called from the nested JavaFX event loop of showAndWait.
        Stage stage = Window.getWindows().stream().filter(w -> w instanceof Stage s && title.equals(s.getTitle()))
                .map(w -> (Stage) w).findFirst().orElseThrow();
        try {
            List<String> texts = labels(stage.getScene().getRoot());
            for (String text : expected) assertTrue(texts.stream().anyMatch(t -> t != null && t.contains(text)), texts.toString());
        } finally { stage.hide(); }
    }
    private static void inspectDialog(String title, Callable<Void> show, String... expected) throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        List<Window> existing = new ArrayList<>(Window.getWindows());
        Platform.runLater(() -> {
            try { dialog(title, expected); }
            catch (Throwable t) { failure.set(t); }
            finally {
                for (Window w : new ArrayList<>(Window.getWindows()))
                    if (!existing.contains(w)) w.hide();
            }
        });
        show.call();
        if (failure.get() != null) throw new AssertionError(failure.get());
    }
    @Test void standardOrderConfirmationDisplaysPaidBill() throws Exception {
        fx(() -> {
            OrdersPage page = new OrdersPage();
            inspectDialog("Order Confirmation", () -> {
                call(page,"showOrderSuccessDialog",new Class<?>[]{int.class,int.class,double.class,double.class,String.class,double.class,String.class,LocalDateTime.class}, 801,2,4.0,29.0,"Normal",0.0,"Standard",null);
                return null;
            }, "Order #801", "Payment: Cash - PAID", "$29.00", "Order Type: Standard");
            return null;
        });
    }
    @Test void scheduledConfirmationDisplaysFreeDeliveryAndDate() throws Exception {
        fx(() -> {
            OrdersPage page = new OrdersPage();
            inspectDialog("Order Confirmation", () -> {
                call(page,"showOrderSuccessDialog",new Class<?>[]{int.class,int.class,double.class,double.class,String.class,double.class,String.class,LocalDateTime.class}, 802,3,0.0,34.0,"Promotional",-6.0,"Scheduled",LocalDateTime.of(2030,1,1,12,0));
                return null;
            }, "FREE", "Order Type: Scheduled", "2030-01-01 12:00", "$34.00");
            return null;
        });
    }
    @Test void registrationConfirmationDisplaysAccountDetails() throws Exception {
        fx(() -> {
            Stage owner = new Stage();
            try {
                inspectDialog("Registration Successful", () -> {
                    call(new LoginFrame(),"showRegistrationSuccess",new Class<?>[]{Stage.class,String.class,String.class},owner,"Coverage User","coverage@gmail.com");
                    return null;
                }, "Account Created Successfully!", "Coverage User", "coverage@gmail.com");
            } finally { owner.hide(); }
            return null;
        });
    }
    @Test void invalidEmailDialogExplainsGmailRequirement() throws Exception {
        fx(() -> {
            inspectDialog("Invalid Email", () -> {
                call(new LoginFrame(),"showGmailError",new Class<?>[0]); return null;
            }, "Invalid Email Address", "Please enter a valid Gmail address.");
            return null;
        });
    }
    @Test void driverOrderCardDisplaysOrderAndBill() throws Exception {
        fx(() -> {
            Order order = mock(Order.class);
            when(order.getOrderId()).thenReturn(803);
            when(order.getStatus()).thenReturn(Order.OrderStatus.OUT_FOR_DELIVERY);
            when(order.calculateTotal()).thenReturn(25.0);
            Parent card = (Parent) call(new DeliveryDriverDashboard(),"createOrderCard",new Class<?>[]{Order.class},order);
            assertTrue(labels(card).contains("Order #803"));
            assertTrue(labels(card).contains("Status: OUT_FOR_DELIVERY"));
            assertTrue(labels(card).contains("Bill Total: $25.00"));
            return null;
        });
    }
    @Test void accountPasswordAndDisplayNameUpdates() {
        String email = UUID.randomUUID()+"@example.com";
        assertTrue(AuthService.register("Customer","Coverage User",email,"oldPassword"));
        assertEquals("Coverage User",AuthService.getDisplayName("Customer",email));
        assertFalse(AuthService.changePassword("Customer",email,"wrong","newPassword"));
        assertFalse(AuthService.changePassword("Customer",email,"oldPassword","short"));
        assertTrue(AuthService.changePassword("Customer",email,"oldPassword","newPassword"));
        assertNull(AuthService.authenticate("Customer",email,"oldPassword"));
        assertNotNull(AuthService.authenticate("Customer",email,"newPassword"));
        AuthService.updateDisplayName("Customer",email," Updated Name ");
        assertEquals("Updated Name",AuthService.getDisplayName("Customer",email));
        AuthService.updateDisplayName("Customer",email," ");
        assertEquals("Updated Name",AuthService.getDisplayName("Customer",email));
        assertEquals("Guest",AuthService.getDisplayName("Customer","unknown-"+email));
    }
}
