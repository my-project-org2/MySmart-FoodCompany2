
package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.MenuItem;
import pk1.DomainLayer.Restaurant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RestaurantTest {

    @Test
    public void testConstructorAndGetters() {
        MenuItem item1 = new MenuItem(1, "Burger", 10.0, true, "Food");
        MenuItem item2 = new MenuItem(2, "Pizza", 15.0, false, "Food");

        List<MenuItem> menu = Arrays.asList(item1, item2);

        Restaurant restaurant = new Restaurant(
                1, "Midnight Roast", true, menu
        );

        assertEquals(1, restaurant.getId());
        assertEquals("Midnight Roast", restaurant.getName());
        assertTrue(restaurant.isOpen());
        assertEquals(menu, restaurant.getFullMenu());
    }

    @Test
    public void testRestaurantInitiallyClosed() {
        Restaurant restaurant = new Restaurant(
                2, "Test Restaurant", false, Collections.emptyList()
        );

        assertFalse(restaurant.isOpen());
    }

    @Test
    public void testSetOpen() {
        Restaurant restaurant = new Restaurant(
                3, "Test Restaurant", false, Collections.emptyList()
        );

        restaurant.setOpen(true);
        assertTrue(restaurant.isOpen());

        restaurant.setOpen(false);
        assertFalse(restaurant.isOpen());
    }

    @Test
    public void testGetAvailableMenu() {
        MenuItem item1 = new MenuItem(1, "Burger", 10.0, true, "Food");
        MenuItem item2 = new MenuItem(2, "Pizza", 15.0, false, "Food");
        MenuItem item3 = new MenuItem(3, "Coffee", 5.0, true, "Drinks");

        Restaurant restaurant = new Restaurant(
                4, "Test Restaurant", true,
                Arrays.asList(item1, item2, item3)
        );

        List<MenuItem> available = restaurant.getAvailableMenu();

        assertEquals(2, available.size());
        assertTrue(available.contains(item1));
        assertTrue(available.contains(item3));
        assertFalse(available.contains(item2));
    }

    @Test
    public void testGetAvailableMenuWhenAllItemsUnavailable() {
        MenuItem item1 = new MenuItem(1, "Burger", 10.0, false, "Food");
        MenuItem item2 = new MenuItem(2, "Pizza", 15.0, false, "Food");

        Restaurant restaurant = new Restaurant(
                5, "Test Restaurant", true,
                Arrays.asList(item1, item2)
        );

        assertTrue(restaurant.getAvailableMenu().isEmpty());
    }

    @Test
    public void testGetAvailableMenuWhenMenuIsEmpty() {
        Restaurant restaurant = new Restaurant(
                6, "Empty Restaurant", true, Collections.emptyList()
        );

        assertTrue(restaurant.getAvailableMenu().isEmpty());
    }

    @Test
    public void testGetFullMenuReturnsOriginalMenu() {
        List<MenuItem> menu = new ArrayList<>();

        MenuItem item = new MenuItem(7, "Coffee", 5.0, true, "Drinks");
        menu.add(item);

        Restaurant restaurant = new Restaurant(
                7, "Test Restaurant", true, menu
        );

        assertSame(menu, restaurant.getFullMenu());
    }
}
