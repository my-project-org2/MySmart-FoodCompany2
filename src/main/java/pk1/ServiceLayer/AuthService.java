package pk1.ServiceLayer;

import pk1.DomainLayer.Customer;
import pk1.DomainLayer.Driver;
import pk1.DomainLayer.Manager;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/** In-memory demo authentication. Accounts reset when the application restarts. */
public class AuthService {
    private static final Map<String, Customer> customers = new HashMap<>();
    private static final Map<String, Manager> managers = new HashMap<>();
    private static final Map<String, Driver> drivers = new HashMap<>();
    private static final Map<String, String> passwords = new HashMap<>();
    private static final Map<String, String> displayNames = new HashMap<>();
    private static int nextId = 100;

    // مرجع لحفظ السائق الذي سجل دخوله حالياً لربط بياناته حقيقياً
    private static Driver currentLoggedInDriver;

    static {
        register("Customer", "Noor Shakhsher", "customer@roast.com", "12345");
        register("Manager", "Admin Manager", "manager@roast.com", "12345");
    }

    private static String normalize(String type, String identifier) {
        if (identifier == null) return "";
        String value = identifier.trim();
        return "Delivery Driver".equals(type) ? value : value.toLowerCase(Locale.ROOT);
    }

    private static String key(String type, String identifier) {
        return type + ":" + normalize(type, identifier);
    }

    public static synchronized boolean register(String type, String name,
                                                String identifier, String password) {
        if (type == null || name == null || name.trim().isEmpty() ||
                password == null || password.isEmpty()) return false;
        String id = normalize(type, identifier);
        if (id.isEmpty()) return false;
        if ("Delivery Driver".equals(type)) {
            if (!id.matches("[0-9+ -]{7,20}") || drivers.containsKey(id)) return false;
            drivers.put(id, new Driver(nextId++, name.trim(), id));
        } else if ("Customer".equals(type)) {
            if (!(id.contains("@") && id.substring(id.indexOf("@") + 1).contains(".") && !id.contains(" ")) || customers.containsKey(id)) return false;
            customers.put(id, new Customer(nextId++, name.trim(), id, "Nablus"));
        } else if ("Manager".equals(type)) {
            if (!(id.contains("@") && id.substring(id.indexOf("@") + 1).contains(".") && !id.contains(" ")) || managers.containsKey(id)) return false;
            managers.put(id, new Manager(nextId++, name.trim(), id));
        } else return false;
        passwords.put(key(type, id), password);
        displayNames.put(key(type, id), name.trim());
        return true;
    }

    public static synchronized Object authenticate(String type, String identifier, String password) {
        if (type == null || password == null) return null;
        String id = normalize(type, identifier);
        Object account;
        switch (type) {
            case "Customer": account = customers.get(id); break;
            case "Manager": account = managers.get(id); break;
            case "Delivery Driver":
                account = drivers.get(id);
                if (account != null && password.equals(passwords.get(key(type, id)))) {
                    currentLoggedInDriver = (Driver) account; // حفظ السائق الحالي عند تسجيل الدخول الناجح
                }
                break;
            default: return null;
        }
        if (account == null || !password.equals(passwords.get(key(type, id)))) return null;
        return account;
    }

    public static synchronized Driver getCurrentLoggedInDriver() {
        return currentLoggedInDriver;
    }

    public static synchronized boolean changePassword(String type, String identifier,
                                                      String oldPassword, String newPassword) {
        if (type == null || oldPassword == null || newPassword == null || newPassword.length() < 8)
            return false;
        String k = key(type, identifier);
        if (!oldPassword.equals(passwords.get(k))) return false;
        passwords.put(k, newPassword);
        return true;
    }

    public static synchronized String getDisplayName(String type, String identifier) {
        String name = displayNames.get(key(type, identifier));
        return name == null ? "Guest" : name;
    }

    public static synchronized void updateDisplayName(String type, String identifier, String newName) {
        if (newName != null && !newName.trim().isEmpty() &&
                passwords.containsKey(key(type, identifier))) {
            displayNames.put(key(type, identifier), newName.trim());
        }
    }

    // دالة حقيقية لحساب عدد السائقين المتاحين من خريطة الذاكرة الفعلية
    public static synchronized int getAvailableDriversCount() {
        int count = 0;
        for (Driver driver : drivers.values()) {
            if (driver.isAvailable()) {
                count++;
            }
        }
        return count;
    }
}