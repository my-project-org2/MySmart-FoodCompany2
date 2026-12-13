
package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Driver;
import pk1.ServiceLayer.AuthService;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest2 {

    private static final AtomicInteger counter = new AtomicInteger(1000);

    private String uniqueEmail(String prefix) {
        return prefix + counter.incrementAndGet() + "@test.com";
    }

    private String uniquePhone() {
        return "1555" + counter.incrementAndGet();
    }

    @Test
    public void testRegisterCustomerSuccessfully() {
        String email = uniqueEmail("customer");

        assertTrue(AuthService.register(
                "Customer", "Test Customer", email, "password123"
        ));

        assertNotNull(AuthService.authenticate(
                "Customer", email, "password123"
        ));

        assertEquals("Test Customer",
                AuthService.getDisplayName("Customer", email));
    }

    @Test
    public void testRegisterManagerSuccessfully() {
        String email = uniqueEmail("manager");

        assertTrue(AuthService.register(
                "Manager", "Test Manager", email, "password123"
        ));

        assertNotNull(AuthService.authenticate(
                "Manager", email, "password123"
        ));
    }

    @Test
    public void testRegisterDriverSuccessfully() {
        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Test Driver", phone, "password123"
        ));

        Object result = AuthService.authenticate(
                "Delivery Driver", phone, "password123"
        );

        assertNotNull(result);
        assertTrue(result instanceof Driver);
        assertSame(result, AuthService.getCurrentLoggedInDriver());
    }

    @Test
    public void testRegisterInvalidInputs() {
        assertFalse(AuthService.register(
                null, "Name", uniqueEmail("a"), "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", null, uniqueEmail("b"), "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "   ", uniqueEmail("c"), "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Name", uniqueEmail("d"), null
        ));

        assertFalse(AuthService.register(
                "Customer", "Name", uniqueEmail("e"), ""
        ));

        assertFalse(AuthService.register(
                "Customer", "Name", null, "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Name", "   ", "password123"
        ));
    }

    @Test
    public void testRegisterInvalidCustomerEmails() {
        assertFalse(AuthService.register(
                "Customer", "Name", "invalidemail", "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Name", "user@domain", "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Name", "user name@test.com", "password123"
        ));
    }

    @Test
    public void testRegisterDuplicateAccounts() {
        String customerEmail = uniqueEmail("duplicate");
        String managerEmail = uniqueEmail("duplicateManager");
        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Customer", "Customer", customerEmail, "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Another Customer", customerEmail, "password123"
        ));

        assertTrue(AuthService.register(
                "Manager", "Manager", managerEmail, "password123"
        ));

        assertFalse(AuthService.register(
                "Manager", "Another Manager", managerEmail, "password123"
        ));

        assertTrue(AuthService.register(
                "Delivery Driver", "Driver", phone, "password123"
        ));

        assertFalse(AuthService.register(
                "Delivery Driver", "Another Driver", phone, "password123"
        ));
    }

    @Test
    public void testRegisterInvalidDriverPhone() {
        assertFalse(AuthService.register(
                "Delivery Driver", "Driver", "ABC12345", "password123"
        ));

        assertFalse(AuthService.register(
                "Delivery Driver", "Driver", "12345", "password123"
        ));
    }

    @Test
    public void testRegisterUnknownAccountType() {
        assertFalse(AuthService.register(
                "Unknown", "Name", uniqueEmail("unknown"), "password123"
        ));
    }

    @Test
    public void testAuthenticateInvalidInputs() {
        String email = uniqueEmail("auth");

        assertNull(AuthService.authenticate(
                null, email, "password123"
        ));

        assertNull(AuthService.authenticate(
                "Customer", email, null
        ));

        assertNull(AuthService.authenticate(
                "Unknown", email, "password123"
        ));

        assertNull(AuthService.authenticate(
                "Customer", email, "wrongpassword"
        ));
    }

    @Test
    public void testAuthenticateCustomerWithNormalizedEmail() {
        String email = uniqueEmail("normalize");

        assertTrue(AuthService.register(
                "Customer", "Normalized Customer", email, "password123"
        ));

        assertNotNull(AuthService.authenticate(
                "Customer", "  " + email.toUpperCase() + "  ", "password123"
        ));
    }

    @Test
    public void testAuthenticateDriverWithWrongPassword() {
        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Driver", phone, "password123"
        ));

        assertNull(AuthService.authenticate(
                "Delivery Driver", phone, "wrongpassword"
        ));
    }

    @Test
    public void testChangePasswordSuccessfully() {
        String email = uniqueEmail("change");

        assertTrue(AuthService.register(
                "Customer", "Customer", email, "oldpassword"
        ));

        assertTrue(AuthService.changePassword(
                "Customer", email, "oldpassword", "newpassword123"
        ));

        assertNull(AuthService.authenticate(
                "Customer", email, "oldpassword"
        ));

        assertNotNull(AuthService.authenticate(
                "Customer", email, "newpassword123"
        ));
    }

    @Test
    public void testChangePasswordInvalidInputs() {
        String email = uniqueEmail("invalidchange");

        assertTrue(AuthService.register(
                "Customer", "Customer", email, "oldpassword"
        ));

        assertFalse(AuthService.changePassword(
                null, email, "oldpassword", "newpassword123"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, null, "newpassword123"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, "oldpassword", null
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, "oldpassword", "short"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, "wrongpassword", "newpassword123"
        ));
    }

    @Test
    public void testGetDisplayNameForUnknownAccount() {
        assertEquals("Guest",
                AuthService.getDisplayName(
                        "Customer", uniqueEmail("guest")
                ));
    }

    @Test
    public void testUpdateDisplayNameSuccessfully() {
        String email = uniqueEmail("display");

        assertTrue(AuthService.register(
                "Customer", "Old Name", email, "password123"
        ));

        AuthService.updateDisplayName(
                "Customer", email, "New Name"
        );

        assertEquals("New Name",
                AuthService.getDisplayName("Customer", email));
    }

    @Test
    public void testUpdateDisplayNameInvalidInputs() {
        String email = uniqueEmail("displayinvalid");

        assertTrue(AuthService.register(
                "Customer", "Original Name", email, "password123"
        ));

        AuthService.updateDisplayName(
                "Customer", email, null
        );

        AuthService.updateDisplayName(
                "Customer", email, ""
        );

        AuthService.updateDisplayName(
                "Customer", email, "   "
        );

        assertEquals("Original Name",
                AuthService.getDisplayName("Customer", email));

        AuthService.updateDisplayName(
                "Customer", uniqueEmail("notregistered"), "New Name"
        );
    }

    @Test
    public void testGetAvailableDriversCount() {
        int before = AuthService.getAvailableDriversCount();

        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Available Driver", phone, "password123"
        ));

        assertEquals(before + 1,
                AuthService.getAvailableDriversCount());

        Driver driver = (Driver) AuthService.authenticate(
                "Delivery Driver", phone, "password123"
        );

        assertNotNull(driver);

        driver.setAvailable(false);

        assertEquals(before,
                AuthService.getAvailableDriversCount());
    }
}
