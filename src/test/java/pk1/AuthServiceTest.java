package pk1;

import java.util.Arrays;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Customer;
import pk1.DomainLayer.MenuItem;
import pk1.DomainLayer.Restaurant;
import pk1.ServiceLayer.AuthService;

public class AuthServiceTest {
    private String registerCustomer() {
        String email = "test-" + UUID.randomUUID() + "@example.com";
        Assertions.assertTrue(AuthService.register("Customer", "Test Customer", email, "Test12345"));
        return email;
    }

    @Test
    public void testValidCustomerLogin() {
        String email = registerCustomer();
        Object user = AuthService.authenticate("Customer", email, "Test12345");
        Assertions.assertNotNull(user, "Valid customer should log in successfully (US1.1)");
        Assertions.assertTrue(user instanceof Customer);
    }

    @Test
    public void testInvalidPasswordLogin() {
        String email = registerCustomer();
        Assertions.assertNull(AuthService.authenticate("Customer", email, "wrong_password"));
    }

    @Test
    public void testUnknownAccountRejected() {
        String email = UUID.randomUUID() + "@example.com";
        Assertions.assertFalse(AuthService.accountExists("Customer", email));
        Assertions.assertNull(AuthService.authenticate("Customer", email, "Test12345"));
    }

    @Test
    public void testDuplicateAndShortPasswordRejected() {
        String email = registerCustomer();
        Assertions.assertFalse(AuthService.register("Customer", "Duplicate", email, "Test12345"));
        Assertions.assertFalse(AuthService.register("Customer", "Test", UUID.randomUUID() + "@example.com", "12345"));
    }

    @Test
    public void testRestaurantAvailabilityAndMenu() {
        MenuItem item1 = new MenuItem(1, "Espresso", 15.0, true);
        MenuItem item2 = new MenuItem(2, "Croissant", 10.0, false);
        Restaurant restaurant = new Restaurant(1, "Midnight Cafe", true, Arrays.asList(item1, item2));
        Assertions.assertTrue(restaurant.isOpen(), "Open restaurant should be displayed (US1.2)");
        Assertions.assertEquals(1, restaurant.getAvailableMenu().size(), "Only available menu items should be displayed (US1.3)");
        Assertions.assertEquals("Espresso", restaurant.getAvailableMenu().get(0).getName());
    }
}
