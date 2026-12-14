package pk1;

import javafx.application.Platform;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.*;
import javafx.stage.Window;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pk1.PresentationLayer.ManagerDashboard;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ManagerDashboardDriversUITest {

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }

        assertTrue(latch.await(15, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }

    @Test
    void testDriverManagementActions() throws Exception {

        runOnFxThread(() -> {

            List<ManagerDashboard.ManagedDriver> oldDrivers =
                    new ArrayList<>(ManagerDashboard.getManagedDrivers());

            List<String> oldNotifications =
                    new ArrayList<>(ManagerDashboard.getDriverNotifications());

            List<pk1.DomainLayer.Order> oldOrders = new ArrayList<>(pk1.ServiceLayer.OrderService.allOrders);
            int oldNextId = -1;

            try {
                oldNextId = getNextDriverId();

                ManagerDashboard.getManagedDrivers().clear();
                ManagerDashboard.getDriverNotifications().clear();

                // Add an existing driver to avoid an empty driver list.
                ManagerDashboard.ManagedDriver existingDriver =
                        new ManagerDashboard.ManagedDriver(
                                -999,
                                "Existing Driver",
                                "0500000000",
                                "Bicycle",
                                "OFFLINE",
                                5,
                                20
                        );

                ManagerDashboard.getManagedDrivers().add(existingDriver);

                ManagerDashboard dashboard = new ManagerDashboard();

                Method method = ManagerDashboard.class
                        .getDeclaredMethod("createDriversManagementSection");

                method.setAccessible(true);

                VBox page = (VBox) method.invoke(dashboard);

                // Driver table
                @SuppressWarnings("unchecked")
                TableView<ManagerDashboard.ManagedDriver> table =
                        (TableView<ManagerDashboard.ManagedDriver>)
                                page.getChildren().get(3);

                // First row: name, phone, vehicle
                HBox row1 = (HBox) page.getChildren().get(6);

                TextField name =
                        (TextField) row1.getChildren().get(0);

                TextField phone =
                        (TextField) row1.getChildren().get(1);

                @SuppressWarnings("unchecked")
                ComboBox<String> vehicle =
                        (ComboBox<String>) row1.getChildren().get(2);

                // Second row: distance, ETA, status
                HBox row2 = (HBox) page.getChildren().get(7);

                TextField distance =
                        (TextField) row2.getChildren().get(0);

                TextField eta =
                        (TextField) row2.getChildren().get(1);

                // Driver action buttons
                HBox editActions = (HBox) page.getChildren().get(8);

                Button add =
                        (Button) editActions.getChildren().get(0);

                Button save =
                        (Button) editActions.getChildren().get(1);

                Button delete =
                        (Button) editActions.getChildren().get(2);

                Button clear =
                        (Button) editActions.getChildren().get(3);

                // Assignment controls
                HBox assignmentRow = (HBox) page.getChildren().get(11);

                @SuppressWarnings("unchecked")
                ComboBox<String> strategy =
                        (ComboBox<String>) assignmentRow.getChildren().get(1);

                @SuppressWarnings("unchecked")
                ComboBox<String> vehicleFilter =
                        (ComboBox<String>) assignmentRow.getChildren().get(2);

                HBox assignmentButtons =
                        (HBox) page.getChildren().get(12);

                @SuppressWarnings("unchecked")
                ComboBox<ManagerDashboard.ManagedDriver> driverBox =
                        (ComboBox<ManagerDashboard.ManagedDriver>)
                                assignmentButtons.getChildren().get(0);

                Button recommend =
                        (Button) assignmentButtons.getChildren().get(1);

                // Notification controls
                HBox notificationRow =
                        (HBox) page.getChildren().get(16);

                TextField message =
                        (TextField) notificationRow.getChildren().get(0);

                Button notify =
                        (Button) notificationRow.getChildren().get(1);

                // 1. Add a driver.
                name.setText("Test Driver");
                phone.setText("0599000000");
                distance.setText("2.5");
                eta.setText("10");
                vehicle.setValue("Motorcycle");

                fireAndDismiss(add);

                assertEquals(
                        2,
                        ManagerDashboard.getManagedDrivers().size()
                );

                ManagerDashboard.ManagedDriver driver =
                        ManagerDashboard.getManagedDrivers()
                                .stream()
                                .filter(d -> "Test Driver".equals(d.getName()))
                                .findFirst()
                                .orElseThrow();

                assertEquals("Motorcycle", driver.getVehicle());
                assertEquals("AVAILABLE", driver.getStatus());

                // 2. Select the driver and populate the form.
                table.getSelectionModel().select(driver);

                assertEquals("Test Driver", name.getText());
                assertEquals("0599000000", phone.getText());

                // 3. Edit and save the driver.
                name.setText("Updated Driver");
                phone.setText("0599111111");
                distance.setText("3.5");
                eta.setText("12");
                vehicle.setValue("Car");

                fireAndDismiss(save);

                assertEquals("Updated Driver", driver.getName());
                assertEquals("0599111111", driver.getPhone());
                assertEquals("Car", driver.getVehicle());
                assertEquals(3.5, driver.getDistanceKm(), 0.0001);
                assertEquals(12, driver.getEtaMinutes());

                // 4. Filter by vehicle.
                vehicleFilter.setValue("Bicycle");
                vehicleFilter.fireEvent(
                        new javafx.event.ActionEvent()
                );

                assertTrue(driverBox.getItems().isEmpty());

                vehicleFilter.setValue("Car");
                vehicleFilter.fireEvent(
                        new javafx.event.ActionEvent()
                );

                assertEquals(1, driverBox.getItems().size());

                // 5. Find the recommended driver.
                pk1.DomainLayer.Order testOrder = new pk1.DomainLayer.Order(98765,
                        new pk1.DomainLayer.Customer(1, "Test", "test@example.com", "Nablus"),
                        new pk1.DomainLayer.Restaurant(1, "Test", true, null), "Nablus");
                testOrder.setDeliveryDistance(3);
                testOrder.setStatus(pk1.DomainLayer.Order.OrderStatus.CONFIRMED);
                pk1.ServiceLayer.OrderService.allOrders.add(testOrder);
                @SuppressWarnings("unchecked")
                ComboBox<pk1.DomainLayer.Order> orderBox =
                        (ComboBox<pk1.DomainLayer.Order>) assignmentRow.getChildren().get(0);
                orderBox.setValue(testOrder);
                strategy.setValue("Fastest Driver");

                fireAndDismiss(recommend);

                assertEquals(driver, driverBox.getValue());

                // 6. Clear the form.
                clear.fire();

                assertEquals("", name.getText());
                assertEquals("", phone.getText());
                assertNull(table.getSelectionModel().getSelectedItem());

                // 7. Send a manual notification.
                message.setText("Driver test notification");

                notify.fire();

                assertEquals("", message.getText());

                assertTrue(
                        ManagerDashboard.getDriverNotifications()
                                .stream()
                                .anyMatch(s ->
                                        s.contains("Driver test notification"))
                );

            } catch (Exception ex) {
                throw new RuntimeException(ex);

            } finally {
                closeShowingWindows();
                pk1.ServiceLayer.OrderService.allOrders.setAll(oldOrders);

                ManagerDashboard.getManagedDrivers().clear();
                ManagerDashboard.getManagedDrivers().addAll(oldDrivers);

                ManagerDashboard.getDriverNotifications().clear();
                ManagerDashboard.getDriverNotifications()
                        .addAll(oldNotifications);

                if (oldNextId != -1) {
                    restoreNextDriverId(oldNextId);
                }
            }
        });

    }

    private static void fireAndDismiss(Button button) {
        Platform.runLater(
                ManagerDashboardDriversUITest::closeShowingWindows
        );

        button.fire();
    }

    private static void closeShowingWindows() {
        for (Window window : new ArrayList<>(Window.getWindows())) {
            if (window.isShowing()) {
                window.hide();
            }
        }
    }

    private static int getNextDriverId() throws Exception {
        Field field = ManagerDashboard.class
                .getDeclaredField("nextDriverId");

        field.setAccessible(true);

        return field.getInt(null);
    }

    private static void setNextDriverId(int value) throws Exception {
        Field field = ManagerDashboard.class
                .getDeclaredField("nextDriverId");

        field.setAccessible(true);
        field.setInt(null, value);
    }

    private static void runOnFxThread(Runnable action)
            throws Exception {

        CountDownLatch latch = new CountDownLatch(1);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable ex) {
                error.set(ex);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(
                latch.await(30, TimeUnit.SECONDS),
                "JavaFX test timed out"
        );

        if (error.get() != null) {
            throw new AssertionError(
                    "JavaFX test failed",
                    error.get()
            );
        }
    }

    private static void restoreNextDriverId(int value) {
        try {
            setNextDriverId(value);
        } catch (Exception ex) {
            throw new AssertionError(
                    "Failed to restore next driver ID", ex
            );
        }
    }
}