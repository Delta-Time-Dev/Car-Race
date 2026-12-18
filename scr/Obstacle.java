public class Obstacle extends TrackObject {

    public Obstacle(double x, double y) {
        super(
            x,
            y,
            Settings.OBSTACLE_SIZE,
            Settings.OBSTACLE_SIZE,
            0.0,
            0.70,
            Settings.OBSTACLE_IMG,
            "#E86E1C"
        );
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!isActive()) {
            return;
        }
        v.onCollision();
        setActive(false);
    }
}
