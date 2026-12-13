
package pk1.DomainLayer;

import java.util.List;

/**
 * Selects the nearest eligible delivery driver.
 */
public class NearestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> availableDrivers, Order order) {

        if (availableDrivers == null || availableDrivers.isEmpty()
                || order == null) {
            return null;
        }

        Driver nearestDriver = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (Driver driver : availableDrivers) {

            if (driver != null && driver.canDeliver(order)) {

                double distance = driver.getDistanceKm();

                if (Double.isFinite(distance)
                        && distance >= 0
                        && distance < minDistance) {

                    minDistance = distance;
                    nearestDriver = driver;
                }
            }
        }

        return nearestDriver;
    }
}
