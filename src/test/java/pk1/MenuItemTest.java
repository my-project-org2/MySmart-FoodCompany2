
package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.MenuItem;

import static org.junit.jupiter.api.Assertions.*;

public class MenuItemTest {

    @Test
    public void testMenuItemFullConstructor() {
        MenuItem item = new MenuItem(
                1, "Burger", 25.0, true, "Fast Food"
        );

        assertEquals(1, item.getId());
        assertEquals("Burger", item.getName());
        assertEquals(25.0, item.getPrice(), 0.001);
        assertTrue(item.isAvailable());
        assertEquals("Fast Food", item.getCategory());
    }

    @Test
    public void testMenuItemOldConstructor() {
        MenuItem item = new MenuItem(
                2, "Pizza", 30.0, false
        );

        assertEquals(2, item.getId());
        assertEquals("Pizza", item.getName());
        assertEquals(30.0, item.getPrice(), 0.001);
        assertFalse(item.isAvailable());
        assertEquals("General", item.getCategory());
    }

    @Test
    public void testSetAvailable() {
        MenuItem item = new MenuItem(
                1, "Burger", 25.0, true, "Fast Food"
        );

        item.setAvailable(false);
        assertFalse(item.isAvailable());

        item.setAvailable(true);
        assertTrue(item.isAvailable());
    }

    @Test
    public void testSetCategory() {
        MenuItem item = new MenuItem(
                1, "Burger", 25.0, true
        );

        item.setCategory("Meals");

        assertEquals("Meals", item.getCategory());
    }

    @Test
    public void testSetCategoryToNull() {
        MenuItem item = new MenuItem(
                1, "Burger", 25.0, true
        );

        item.setCategory(null);

        assertNull(item.getCategory());
    }
}
