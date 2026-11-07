package pk1;

import java.util.List;

public interface DriverSelectionStrategy {
    Driver selectDriver(List<Driver> availableDrivers, Order order);
}