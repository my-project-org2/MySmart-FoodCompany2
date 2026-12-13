package pk1.DomainLayer;

import java.util.ArrayList;
import java.util.List;

public class Driver {

    private int id;
    private String name;
    private String phone;
    private boolean available;

    private double distanceKm = Double.POSITIVE_INFINITY;
    private double etaMinutes = Double.POSITIVE_INFINITY;

    private List<Double> ratings = new ArrayList<>();
    private double rating = 4.8;

    public Driver(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.available = true;
    }

    public void addRating(double newRating) {

        if (newRating >= 1.0 && newRating <= 5.0) {

            ratings.add(newRating);
            double sum = 0;

            for (double r : ratings) {
                sum += r;
            }

            this.rating = Math.round(
                    (sum / ratings.size()) * 10.0
            ) / 10.0;
        }
    }

    public double getRating() {
        return rating;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public double getEtaMinutes() {
        return etaMinutes;
    }

    public void setEtaMinutes(double etaMinutes) {
        this.etaMinutes = etaMinutes;
    }

    // ================= DRIVER POLYMORPHISM =================

    public boolean canDeliver(double distance) {

        return isAvailable()
                && Double.isFinite(distance)
                && distance >= 0;
    }

    public String getVehicleType() {
        return "General Driver";
    }

    public int getMaxOrderCapacity() {
        return Integer.MAX_VALUE;
    }

    public boolean canDeliver(Order order) {

        if (order == null) {
            return false;
        }

        return canDeliver(order.getDeliveryDistance())
                && order.getTotalQuantity() <= getMaxOrderCapacity();
    }
}