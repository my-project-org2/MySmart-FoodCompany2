package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Customer;
import pk1.DomainLayer.MenuItem;
import pk1.DomainLayer.Restaurant;
import pk1.ServiceLayer.AuthService;

import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    @Test
    public void testValidCustomerLogin() {
        Object user = AuthService.authenticate("Customer", "customer@roast.com", "12345");
        assertNotNull(user, "Valid customer should log in successfully (US1.1)");
        assertTrue(user instanceof Customer);
    }

    @Test
    public void testInvalidPasswordLogin() {
        Object user = AuthService.authenticate("Customer", "customer@roast.com", "wrong_password");
        assertNull(user, "Invalid password should be rejected with error (US1.1)");
    }

    @Test
    public void testRestaurantAvailabilityAndMenu() {
        MenuItem item1 = new MenuItem(1, "Espresso", 15.0, true);
        MenuItem item2 = new MenuItem(2, "Croissant", 10.0, false); // غير متوفر يجب إخفاؤه

        Restaurant restaurant = new Restaurant(1, "Midnight Cafe", true, Arrays.asList(item1, item2));

        assertTrue(restaurant.isOpen(), "Open restaurant should be displayed (US1.2)");
        assertEquals(1, restaurant.getAvailableMenu().size(), "Only available menu items should be displayed (US1.3)");
        assertEquals("Espresso", restaurant.getAvailableMenu().get(0).getName());
    }
}