package pk1;

import org.junit.jupiter.api.Test;
import pk1.DomainLayer.Driver;
import pk1.DomainLayer.Manager;
import pk1.ServiceLayer.AuthService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest3 {

    private String uniqueEmail() {
        return "test" + UUID.randomUUID().toString().replace("-", "")
                + "@example.com";
    }

    private String uniquePhone() {
        String digits = UUID.randomUUID().toString()
                .replace("-", "")
                .replaceAll("[a-f]", "1");

        return digits.substring(0, 10);
    }

    @Test
    void testRegisterCustomerSuccessfully() {
        String email = uniqueEmail();

        assertTrue(AuthService.register(
                "Customer", "Test Customer", email, "CustomerPass123"
        ));

        Object account = AuthService.authenticate(
                "Customer", email, "CustomerPass123"
        );

        assertNotNull(account);

        assertEquals(
                "Test Customer",
                AuthService.getDisplayName("Customer", email)
        );
    }

    @Test
    void testRegisterRejectsInvalidInputs() {
        assertFalse(AuthService.register(
                null, "Test", uniqueEmail(), "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", null, uniqueEmail(), "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "   ", uniqueEmail(), "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Test", uniqueEmail(), null
        ));

        assertFalse(AuthService.register(
                "Customer", "Test", uniqueEmail(), ""
        ));

        assertFalse(AuthService.register(
                "Customer", "Test", null, "password123"
        ));

        assertFalse(AuthService.register(
                "Unknown", "Test", uniqueEmail(), "password123"
        ));
    }

    @Test
    void testRegisterRejectsInvalidAndDuplicateCustomerEmails() {
        assertFalse(AuthService.register(
                "Customer", "Test", "invalid-email", "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Test", "missingdomain@", "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Test", "missingdot@example", "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Test", "invalid email@example.com", "password123"
        ));

        String email = uniqueEmail();

        assertTrue(AuthService.register(
                "Customer", "Test Customer", email, "password123"
        ));

        assertFalse(AuthService.register(
                "Customer", "Another Customer", email, "DifferentPassword123"
        ));
    }

    @Test
    void testAuthenticateCustomer() {
        assertNotNull(AuthService.authenticate(
                "Customer", "CUSTOMER@ROAST.COM", "12345"
        ));

        assertNull(AuthService.authenticate(
                "Customer", "customer@roast.com", "wrong-password"
        ));

        assertNull(AuthService.authenticate(
                "Customer", "unknown@example.com", "password123"
        ));

        assertNull(AuthService.authenticate(
                null, "customer@roast.com", "12345"
        ));

        assertNull(AuthService.authenticate(
                "Customer", "customer@roast.com", null
        ));

        assertNull(AuthService.authenticate(
                "Unknown", "unknown@example.com", "password123"
        ));
    }

    @Test
    void testChangePassword() {
        String email = uniqueEmail();

        assertTrue(AuthService.register(
                "Customer", "Password Test", email, "OldPassword123"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, "WrongPassword", "NewPassword123"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, "OldPassword123", "short"
        ));

        assertFalse(AuthService.changePassword(
                null, email, "OldPassword123", "NewPassword123"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, null, "NewPassword123"
        ));

        assertFalse(AuthService.changePassword(
                "Customer", email, "OldPassword123", null
        ));

        assertTrue(AuthService.changePassword(
                "Customer", email, "OldPassword123", "NewPassword123"
        ));

        assertNull(AuthService.authenticate(
                "Customer", email, "OldPassword123"
        ));

        assertNotNull(AuthService.authenticate(
                "Customer", email, "NewPassword123"
        ));
    }

    @Test
    void testDisplayNameOperations() {
        String email = uniqueEmail();

        assertTrue(AuthService.register(
                "Customer", "Original Name", email, "DisplayPass123"
        ));

        assertEquals(
                "Original Name",
                AuthService.getDisplayName("Customer", email)
        );

        AuthService.updateDisplayName(
                "Customer", email, "Updated Name"
        );

        assertEquals(
                "Updated Name",
                AuthService.getDisplayName("Customer", email)
        );

        AuthService.updateDisplayName(
                "Customer", email, "   "
        );

        assertEquals(
                "Updated Name",
                AuthService.getDisplayName("Customer", email)
        );

        AuthService.updateDisplayName(
                "Customer", email, null
        );

        assertEquals(
                "Updated Name",
                AuthService.getDisplayName("Customer", email)
        );

        AuthService.updateDisplayName(
                "Customer", "unknown@example.com", "Unknown Name"
        );

        assertEquals(
                "Guest",
                AuthService.getDisplayName("Customer", "unknown@example.com")
        );
    }

    @Test
    void testRegisterAndAuthenticateDriver() {
        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Test Driver", phone, "DriverPass123"
        ));

        Object account = AuthService.authenticate(
                "Delivery Driver", phone, "DriverPass123"
        );

        assertNotNull(account);
        assertTrue(account instanceof Driver);

        assertSame(
                account,
                AuthService.getCurrentLoggedInDriver()
        );

        assertNull(AuthService.authenticate(
                "Delivery Driver", phone, "WrongPassword"
        ));
    }

    @Test
    void testRegisterRejectsInvalidAndDuplicateDriverPhone() {
        assertFalse(AuthService.register(
                "Delivery Driver", "Invalid Driver", "ABC12345", "DriverPass123"
        ));

        assertFalse(AuthService.register(
                "Delivery Driver", "Invalid Driver", "123456", "DriverPass123"
        ));

        assertFalse(AuthService.register(
                "Delivery Driver", "Invalid Driver",
                "123456789012345678901", "DriverPass123"
        ));

        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Test Driver", phone, "DriverPass123"
        ));

        assertFalse(AuthService.register(
                "Delivery Driver", "Duplicate Driver",
                phone, "DifferentPassword123"
        ));
    }

    @Test
    void testRegisterAndAuthenticateManager() {
        String email = uniqueEmail();

        assertTrue(AuthService.register(
                "Manager", "Test Manager", email, "ManagerPass123"
        ));

        Object account = AuthService.authenticate(
                "Manager", email, "ManagerPass123"
        );

        assertNotNull(account);
        assertTrue(account instanceof Manager);

        assertNull(AuthService.authenticate(
                "Manager", email, "WrongPassword"
        ));
    }

    @Test
    void testAvailableDriversCount() {
        int before = AuthService.getAvailableDriversCount();

        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Available Driver", phone, "password123"
        ));

        assertEquals(
                before + 1,
                AuthService.getAvailableDriversCount()
        );

        Driver driver = (Driver) AuthService.authenticate(
                "Delivery Driver", phone, "password123"
        );

        assertNotNull(driver);

        driver.setAvailable(false);

        assertEquals(
                before,
                AuthService.getAvailableDriversCount()
        );
    }

    @Test
    void testManagerInvalidEmailCases() {
        assertFalse(AuthService.register(
                "Manager", "Manager", "invalidemail", "password123"
        ));

        assertFalse(AuthService.register(
                "Manager", "Manager", "manager@", "password123"
        ));

        assertFalse(AuthService.register(
                "Manager", "Manager", "manager@domain", "password123"
        ));

        assertFalse(AuthService.register(
                "Manager", "Manager", "manager name@example.com", "password123"
        ));
    }

    @Test
    void testDriverIdentifierTrimming() {
        String phone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "Trim Test",
                "  " + phone + "  ", "password123"
        ));

        assertNotNull(AuthService.authenticate(
                "Delivery Driver", phone, "password123"
        ));
    }

    @Test
    void testFailedDriverLoginDoesNotReplaceCurrentDriver() {
        String firstPhone = uniquePhone();
        String secondPhone = uniquePhone();

        assertTrue(AuthService.register(
                "Delivery Driver", "First Driver",
                firstPhone, "password123"
        ));

        assertTrue(AuthService.register(
                "Delivery Driver", "Second Driver",
                secondPhone, "password123"
        ));

        Driver firstDriver = (Driver) AuthService.authenticate(
                "Delivery Driver", firstPhone, "password123"
        );

        assertNotNull(firstDriver);

        assertNull(AuthService.authenticate(
                "Delivery Driver", secondPhone, "wrongpassword"
        ));

        assertSame(
                firstDriver,
                AuthService.getCurrentLoggedInDriver()
        );
    }
}