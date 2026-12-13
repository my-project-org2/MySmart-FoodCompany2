package pk1.DomainLayer;

public class BicycleDriver extends Driver {

    private static final double MAX_DISTANCE_KM = 5.0;

    public BicycleDriver(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override
    public boolean canDeliver(double distance) {

        return super.canDeliver(distance)
                && distance <= MAX_DISTANCE_KM;
    }

    @Override
    public String getVehicleType() {
        return "Bicycle";
    }

    @Override
    public int getMaxOrderCapacity() {
        return 5;
    }
}