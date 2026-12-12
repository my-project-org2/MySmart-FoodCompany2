package pk1;

import java.util.List;

public class NearestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> availableDrivers, Order order) {

        if (availableDrivers == null || availableDrivers.isEmpty()) {
            return null;
        }

        Driver nearestDriver = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (Driver driver : availableDrivers) {

            if (driver != null && driver.isAvailable()) {

                double distance = driver.getDistanceKm();

                if (distance >= 0 && distance < minDistance) {
                    minDistance = distance;
                    nearestDriver = driver;
                }
            }
        }

        return nearestDriver;
    }
}