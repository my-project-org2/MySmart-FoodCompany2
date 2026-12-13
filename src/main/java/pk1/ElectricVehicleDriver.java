package pk1;

public class ElectricVehicleDriver extends Driver {

    private double batteryPercentage;

    private static final double MIN_BATTERY = 20.0;
    private static final double FULL_RANGE_KM = 200.0;

    public ElectricVehicleDriver(int id, String name,
                                 String phone,
                                 double batteryPercentage) {

        super(id, name, phone);
        setBatteryPercentage(batteryPercentage);
    }

    public double getBatteryPercentage() {
        return batteryPercentage;
    }

    public void setBatteryPercentage(double batteryPercentage) {

        if (!Double.isFinite(batteryPercentage)
                || batteryPercentage < 0
                || batteryPercentage > 100) {

            throw new IllegalArgumentException(
                    "Invalid battery percentage."
            );
        }

        this.batteryPercentage = batteryPercentage;
    }

    public double getRemainingRange() {
        return FULL_RANGE_KM * batteryPercentage / 100.0;
    }

    @Override
    public boolean canDeliver(double distance) {

        return super.canDeliver(distance)
                && batteryPercentage >= MIN_BATTERY
                && distance <= getRemainingRange();
    }

    @Override
    public String getVehicleType() {
        return "Electric Car";
    }
    @Override
    public int getMaxOrderCapacity() {
        return 30;
    }
    @Override
    public int getMaxOrderCapacity() {
        return 30;
    }
}