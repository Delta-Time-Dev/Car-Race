public class Truck extends Vehicle {

    public Truck() {
        super(
            Settings.TRUCK_NAME,
            Settings.TRUCK_IMG,
            Settings.TRUCK_COLOR,
            Settings.TRUCK_SPEED,
            Settings.TRUCK_ACCEL,
            Settings.TRUCK_TURN,
            Settings.TRUCK_W,
            Settings.TRUCK_H
        );
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.80);
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles slow it down much less";
    }
}
