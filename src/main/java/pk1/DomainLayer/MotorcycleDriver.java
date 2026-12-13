package pk1.DomainLayer;

public class MotorcycleDriver extends Driver {

    private static final double MAX_DISTANCE_KM = 20.0;

    public MotorcycleDriver(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override
    public boolean canDeliver(double distance) {

        return super.canDeliver(distance)
                && distance <= MAX_DISTANCE_KM;
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }

    @Override
    public int getMaxOrderCapacity() {
        return 10;
    }
}