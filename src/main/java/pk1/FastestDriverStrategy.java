package pk1;

import java.util.List;

public class FastestDriverStrategy implements DriverSelectionStrategy {
    @Override
    public Driver selectDriver(List<Driver> availableDrivers, Order order) {
        if (availableDrivers == null || availableDrivers.isEmpty()) {
            return null;
        }
        // افتراض اختيار السائق الأسرع بناءً على نوعه أو جاهزيته
        return availableDrivers.get(0);
    }
}