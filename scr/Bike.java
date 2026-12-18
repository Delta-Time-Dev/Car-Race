public class Bike extends Vehicle {

    public Bike() {
        super(
            Settings.BIKE_NAME,
            Settings.BIKE_IMG,
            Settings.BIKE_COLOR,
            Settings.BIKE_SPEED,
            Settings.BIKE_ACCEL,
            Settings.BIKE_TURN,
            Settings.BIKE_W,
            Settings.BIKE_H
        );
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.25);
    }

    @Override
    public String getSpecialEffect() {
        return "Hitting an obstacle costs more speed";
    }
}
