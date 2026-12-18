public class OilSpill extends TrackObject {

    public OilSpill(double x, double y) {
        super(
            x,
            y,
            Settings.OIL_SIZE,
            Settings.OIL_SIZE,
            0.0,
            0.58,
            Settings.OIL_IMG,
            "#1A1624"
        );
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.startOilSlide(Settings.OIL_TIME);
    }
}
