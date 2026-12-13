
package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Customer;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerTest {

    @Test
    public void testConstructorAndGetters() {
        Customer customer = new Customer(
                1,
                "Ahmad",
                "ahmad@gmail.com",
                "Ramallah"
        );

        assertEquals(1, customer.getId());
        assertEquals("Ahmad", customer.getName());
        assertEquals("ahmad@gmail.com", customer.getEmail());
        assertEquals("Ramallah", customer.getAddress());
    }

    @Test
    public void testSetAddress() {
        Customer customer = new Customer(
                2,
                "Sara",
                "sara@gmail.com",
                "Nablus"
        );

        customer.setAddress("Ramallah");

        assertEquals("Ramallah", customer.getAddress());
    }

    @Test
    public void testSetAddressToNull() {
        Customer customer = new Customer(
                3,
                "Lina",
                "lina@gmail.com",
                "Jerusalem"
        );

        customer.setAddress(null);

        assertNull(customer.getAddress());
    }
}
