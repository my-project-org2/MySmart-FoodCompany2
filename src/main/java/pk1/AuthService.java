package pk1;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    // تخزين تجريبي للمستخدمين (يمكن استبداله لاحقاً بقاعدة بيانات أو ملفات)
    private static final Map<String, Customer> customers = new HashMap<>();
    private static final Map<String, Manager> managers = new HashMap<>();
    private static final Map<String, Driver> drivers = new HashMap<>();

    static {
        // بيانات تجريبية للتجربة
        customers.put("customer@roast.com", new Customer(1, "Noor Shakhsher", "customer@roast.com", "Nablus"));
        managers.put("manager@roast.com", new Manager(1, "Admin Manager", "manager@roast.com"));
        drivers.put("0599123456", new Driver(1, "Ahmed Driver", "0599123456"));
    }

    public static Object authenticate(String accountType, String identifier, String password) {
        // كلمة مرور افتراضية للتجربة لكل الحسابات: "12345"
        if (!"12345".equals(password)) {
            return null;
        }

        switch (accountType) {
            case "Customer":
                return customers.get(identifier);
            case "Manager":
                return managers.get(identifier);
            case "Delivery Driver":
                return drivers.get(identifier);
            default:
                return null;
        }
    }
}