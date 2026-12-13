package pk1.DomainLayer;

import java.util.List;

public interface DriverSelectionStrategy {
    Driver selectDriver(List<Driver> availableDrivers, Order order);
}