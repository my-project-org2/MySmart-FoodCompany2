package pk1.ServiceLayer;

import pk1.DomainLayer.Customer;
import pk1.DomainLayer.Driver;
import pk1.DomainLayer.Manager;
import pk1.PersistenceLayer.AccountRepository;
import java.util.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {
    private static final Map<String, Customer> customers = new HashMap<>();
    private static final Map<String, Manager> managers = new HashMap<>();
    private static final Map<String, Driver> drivers = new HashMap<>();
    private static final Map<String, String> passwords = new HashMap<>();
    private static final Map<String, String> displayNames = new HashMap<>();
    private static final AccountRepository repository = new AccountRepository();
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static Properties data;
    private static int nextId = 100;
    private static Driver currentLoggedInDriver;

    private static void load() {
        if (data != null) return;
        Properties stored = repository.load();
        for (String k : stored.stringPropertyNames()) {
            if (!k.endsWith(".password")) continue;
            String accountKey = k.substring(0, k.length() - 9);
            int split = accountKey.indexOf(':');
            String type = accountKey.substring(0, split), id = accountKey.substring(split + 1);
            String name = stored.getProperty(accountKey + ".name");
            int number = Integer.parseInt(stored.getProperty(accountKey + ".id"));
            addAccount(type, id, name, number);
            passwords.put(accountKey, stored.getProperty(k));
            displayNames.put(accountKey, name);
            nextId = Math.max(nextId, number + 1);
        }
        data = stored;
    }

    private static void addAccount(String type, String id, String name, int number) {
        switch (type) {
            case "Customer": customers.put(id, new Customer(number, name, id, "Nablus")); break;
            case "Manager": managers.put(id, new Manager(number, name, id)); break;
            case "Delivery Driver": drivers.put(id, new Driver(number, name, id)); break;
            default: throw new IllegalArgumentException("Invalid account type");
        }
    }

    private static String normalize(String type, String identifier) {
        if (identifier == null) return "";
        String value = identifier.trim();
        return "Delivery Driver".equals(type) ? value : value.toLowerCase(Locale.ROOT);
    }
    private static String key(String type, String identifier) { return type + ":" + normalize(type, identifier); }

    public static boolean isValidIdentifier(String type, String identifier) {
        String id = normalize(type, identifier);
        if (id.isEmpty() || id.length() > 254) return false;

        if ("Delivery Driver".equals(type)) {
            int digits = 0;
            for (int i = 0; i < id.length(); i++) {
                char ch = id.charAt(i);
                if (Character.isDigit(ch)) {
                    digits++;
                } else if (!(ch == ' ' || ch == '-' || (ch == '+' && i == 0))) {
                    return false;
                }
            }
            char first = id.charAt(0);
            char last = id.charAt(id.length() - 1);
            return (Character.isDigit(first) || first == '+')
                    && Character.isDigit(last)
                    && id.length() >= 7
                    && id.length() <= 20
                    && digits >= 7;
        }

        if (!("Customer".equals(type) || "Manager".equals(type))) {
            return false;
        }

        int atIndex = id.indexOf('@');
        if (atIndex <= 0 || atIndex != id.lastIndexOf('@') || atIndex == id.length() - 1) {
            return false;
        }

        String localPart = id.substring(0, atIndex);
        String domainPart = id.substring(atIndex + 1);
        if (localPart.chars().anyMatch(Character::isWhitespace)
                || domainPart.chars().anyMatch(Character::isWhitespace)
                || domainPart.startsWith(".")
                || domainPart.endsWith(".")
                || domainPart.contains("..")) {
            return false;
        }

        int dotAfterAt = domainPart.indexOf('.');
        return dotAfterAt > 0 && dotAfterAt < domainPart.length() - 1;
    }

    public static synchronized boolean accountExists(String type, String identifier) {
        load(); return passwords.containsKey(key(type, identifier));
    }
    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("Password hashing unavailable", e); }
        finally { spec.clearPassword(); }
    }
    private static String hash(String password) {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(derive(password, salt));
    }
    private static boolean matches(String password, String encoded) {
        if (password == null || encoded == null) return false;
        String[] parts = encoded.split(":", 2);
        return MessageDigest.isEqual(derive(password, Base64.getDecoder().decode(parts[0])), Base64.getDecoder().decode(parts[1]));
    }
    private static void persist(String k, String name, String passwordHash, int number) {
        Properties updated = new Properties(); updated.putAll(data);
        updated.setProperty(k + ".name", name);
        updated.setProperty(k + ".password", passwordHash);
        updated.setProperty(k + ".id", Integer.toString(number));
        repository.save(updated); data = updated;
    }
    public static synchronized boolean register(String type, String name, String identifier, String password) {
        if (name == null || name.isBlank() || password == null || password.length() < 8 || !isValidIdentifier(type, identifier)) return false;
        load(); String id = normalize(type, identifier), k = key(type, id);
        if (passwords.containsKey(k)) return false;
        String encoded = hash(password);
        persist(k, name.trim(), encoded, nextId);
        addAccount(type, id, name.trim(), nextId++);
        passwords.put(k, encoded); displayNames.put(k, name.trim()); return true;
    }
    public static synchronized Object authenticate(String type, String identifier, String password) {
        currentLoggedInDriver = null;
        if (type == null || password == null) return null;
        load(); String id = normalize(type, identifier);
        if (!matches(password, passwords.get(key(type, id)))) return null;
        switch (type) {
            case "Customer": return customers.get(id);
            case "Manager": return managers.get(id);
            case "Delivery Driver": currentLoggedInDriver = drivers.get(id); return currentLoggedInDriver;
            default: return null;
        }
    }
    public static synchronized Driver getCurrentLoggedInDriver() { return currentLoggedInDriver; }
    public static synchronized boolean changePassword(String type, String identifier, String oldPassword, String newPassword) {
        if (type == null || newPassword == null || newPassword.length() < 8) return false;
        load(); String k = key(type, identifier);
        if (!matches(oldPassword, passwords.get(k))) return false;
        String encoded = hash(newPassword);
        persist(k, displayNames.get(k), encoded, Integer.parseInt(data.getProperty(k + ".id")));
        passwords.put(k, encoded); return true;
    }
    public static synchronized String getDisplayName(String type, String identifier) {
        load(); return displayNames.getOrDefault(key(type, identifier), "Guest");
    }
    public static synchronized void updateDisplayName(String type, String identifier, String newName) {
        load(); String k = key(type, identifier);
        if (newName != null && !newName.isBlank() && passwords.containsKey(k)) {
            persist(k, newName.trim(), passwords.get(k), Integer.parseInt(data.getProperty(k + ".id")));
            displayNames.put(k, newName.trim());
        }
    }
    public static synchronized int getAvailableDriversCount() {
        load(); int count = 0;
        for (Driver driver : drivers.values()) if (driver.isAvailable()) count++;
        return count;
    }
}