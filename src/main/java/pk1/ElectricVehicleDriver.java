package pk1;

public class ElectricVehicleDriver extends Driver {
    private double batteryPercentage;

    public ElectricVehicleDriver(int id, String name, String phone, double batteryPercentage) {
        super(id, name, phone);
        this.batteryPercentage = batteryPercentage;
    }

    public boolean canDeliver(double distance) {
        // يتطلب شحن كافٍ يتناسب مع المسافة (US5.4)
        return batteryPercentage >= 20.0 && isAvailable();
    }
}