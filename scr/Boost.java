public class Boost extends TrackObject {

    public Boost(double x, double y, double angle) {
        super(
            x,
            y,
            Settings.BOOST_W,
            Settings.BOOST_H,
            angle,
            0.78,
            Settings.BOOST_IMG,
            "#00E1FF"
        );
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.startBoost(Settings.BOOST_TIME, Settings.BOOST_FACTOR);
    }
}
