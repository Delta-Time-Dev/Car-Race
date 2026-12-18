public class SportsCar extends Vehicle {

    public SportsCar() {
        super(
            Settings.SPORTS_NAME,
            Settings.SPORTS_IMG,
            Settings.SPORTS_COLOR,
            Settings.SPORTS_SPEED,
            Settings.SPORTS_ACCEL,
            Settings.SPORTS_TURN,
            Settings.SPORTS_W,
            Settings.SPORTS_H
        );
    }

    @Override
    public void onCollision() {
        reduceSpeed(0.50);
        loseSteering(0.65);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses more control after hitting an obstacle";
    }
}
