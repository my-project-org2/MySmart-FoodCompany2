
package pk1.DomainLayer;

import java.util.List;

/**
 * Selects the fastest eligible delivery driver.
 */
public class FastestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> availableDrivers, Order order) {

        if (availableDrivers == null || availableDrivers.isEmpty()
                || order == null) {
            return null;
        }

        Driver fastestDriver = null;
        double minEta = Double.POSITIVE_INFINITY;

        for (Driver driver : availableDrivers) {

            if (driver != null && driver.canDeliver(order)) {

                double eta = driver.getEtaMinutes();

                if (Double.isFinite(eta)
                        && eta >= 0
                        && eta < minEta) {

                    minEta = eta;
                    fastestDriver = driver;
                }
            }
        }

        return fastestDriver;
    }
}
