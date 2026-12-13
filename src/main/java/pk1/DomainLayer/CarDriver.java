package pk1.DomainLayer;

public class CarDriver extends Driver {

    public CarDriver(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override
    public boolean canDeliver(double distance) {
        return super.canDeliver(distance);
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }

    @Override
    public int getMaxOrderCapacity() {
        return 30;
    }

    public boolean supportsLargeOrders() {
        return true;
    }
}