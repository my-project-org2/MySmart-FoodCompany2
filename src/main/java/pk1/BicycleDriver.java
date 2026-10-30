package pk1;

public class BicycleDriver extends Driver {
    private static final double MAX_DISTANCE_KM = 5.0; // مسافة محدودة (US5.4)

    public BicycleDriver(int id, String name, String phone) {
        super(id, name, phone);
    }

    public boolean canDeliver(double distance) {
        return distance <= MAX_DISTANCE_KM && isAvailable();
    }
}