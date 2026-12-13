
package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Driver;

import static org.junit.jupiter.api.Assertions.*;

public class DriverTest {

    @Test
    public void testDriverCreation() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        assertEquals(1, driver.getId());
        assertEquals("Ahmad", driver.getName());
        assertEquals("0599999999", driver.getPhone());
        assertTrue(driver.isAvailable());
        assertEquals(4.8, driver.getRating(), 0.001);
    }

    @Test
    public void testSetAvailable() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        driver.setAvailable(false);
        assertFalse(driver.isAvailable());

        driver.setAvailable(true);
        assertTrue(driver.isAvailable());
    }

    @Test
    public void testAddOneRating() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        driver.addRating(3.5);

        assertEquals(3.5, driver.getRating(), 0.001);
    }

    @Test
    public void testAddMultipleRatings() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        driver.addRating(4.0);
        driver.addRating(5.0);
        driver.addRating(3.0);

        assertEquals(4.0, driver.getRating(), 0.001);
    }

    @Test
    public void testAddMinimumRating() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        driver.addRating(1.0);

        assertEquals(1.0, driver.getRating(), 0.001);
    }

    @Test
    public void testAddMaximumRating() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        driver.addRating(5.0);

        assertEquals(5.0, driver.getRating(), 0.001);
    }

    @Test
    public void testRejectInvalidRatings() {
        Driver driver = new Driver(1, "Ahmad", "0599999999");

        driver.addRating(0.0);
        assertEquals(4.8, driver.getRating(), 0.001);

        driver.addRating(6.0);
        assertEquals(4.8, driver.getRating(), 0.001);
    }
}
