package pk1;

import java.util.List;

public class NearestDriverStrategy implements DriverSelectionStrategy {
    @Override
    public Driver selectDriver(List<Driver> availableDrivers, Order order) {
        if (availableDrivers == null || availableDrivers.isEmpty()) {
            return null;
        }
        // افتراض اختيار أول سائق متاح كأقرب سائق (أو تطبيق حساب المسافة الفعلي إن وجد)
        return availableDrivers.get(0);
    }
}