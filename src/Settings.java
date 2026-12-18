import java.io.File;
import java.net.URI;
import java.security.CodeSource;

public class Settings {

    public static final double WIDTH = 1280.0;
    public static final double HEIGHT = 720.0;
    public static final double HUD_HEIGHT = 82.0;
    public static final double TRACK_HEIGHT = HEIGHT - HUD_HEIGHT;

    public static final double WINDOW_WIDTH = 1152.0;
    public static final double WINDOW_HEIGHT = 648.0;
    private static boolean fullScreen = true;

    public static boolean isFullScreen() {
        return fullScreen;
    }

    public static void toggleFullScreen() {
        fullScreen = !fullScreen;
    }

    public static final int[] LAP_CHOICES = new int[] { 1, 3, 5 };
    public static final int DEFAULT_LAPS = 3;

    public static final String SPORTS_NAME = "Sports Car";
    public static final String TRUCK_NAME = "Truck";
    public static final String BIKE_NAME = "Bike";
    public static final String[] CAR_NAMES = new String[] {
        SPORTS_NAME,
        TRUCK_NAME,
        BIKE_NAME
    };

    public static final double SPORTS_SPEED = 185.0;
    public static final double SPORTS_ACCEL = 125.0;
    public static final double SPORTS_TURN = 135.0;
    public static final double SPORTS_W = 72.0;
    public static final double SPORTS_H = 40.0;
    public static final String SPORTS_IMG = "assets/sports_car.png";
    public static final String SPORTS_COLOR = "#E42A2A";

    public static final double TRUCK_SPEED = 130.0;
    public static final double TRUCK_ACCEL = 80.0;
    public static final double TRUCK_TURN = 95.0;
    public static final double TRUCK_W = 82.0;
    public static final double TRUCK_H = 46.0;
    public static final String TRUCK_IMG = "assets/truck.png";
    public static final String TRUCK_COLOR = "#F09E24";

    public static final double BIKE_SPEED = 160.0;
    public static final double BIKE_ACCEL = 105.0;
    public static final double BIKE_TURN = 170.0;
    public static final double BIKE_W = 60.0;
    public static final double BIKE_H = 28.0;
    public static final String BIKE_IMG = "assets/bike.png";
    public static final String BIKE_COLOR = "#2ED072";

    public static final double MAX_SPEED_BAR = 200.0;
    public static final double MAX_ACCEL_BAR = 140.0;
    public static final double MAX_TURN_BAR = 185.0;

    public static final double FRICTION = 85.0;
    public static final double BRAKE_POWER = 1.8;
    public static final double REVERSE_FACTOR = 0.40;
    public static final double GRASS_FACTOR = 0.50;
    public static final double WALL_BOUNCE = -0.25;

    public static final double BOOST_TIME = 2.0;
    public static final double BOOST_FACTOR = 1.35;
    public static final double OIL_TIME = 1.0;

    public static final double OBSTACLE_SIZE = 40.0;
    public static final double OIL_SIZE = 36.0;
    public static final double BOOST_W = 62.0;
    public static final double BOOST_H = 38.0;

    public static final String OBSTACLE_IMG = "assets/obstacle.png";
    public static final String BOOST_IMG = "assets/boost.png";
    public static final String OIL_IMG = "assets/oil_spill.png";

    public static final String P1_COLOR = "#46BEFF";
    public static final String P2_COLOR = "#FFC837";

    public static Vehicle createCar(String type) {
        if (TRUCK_NAME.equals(type)) {
            return new Truck();
        }
        if (BIKE_NAME.equals(type)) {
            return new Bike();
        }
        return new SportsCar();
    }

    public static File getFile(String path) {
        String clean = path.replace('/', File.separatorChar).replace('\\', File.separatorChar);
        String[] prefixes = new String[] {
            "",
            ".." + File.separator,
            "TopDownRacingGame" + File.separator
        };
        for (int i = 0; i < prefixes.length; i++) {
            File f = new File(prefixes[i] + clean);
            if (f.exists()) {
                return f;
            }
        }
        try {
            CodeSource src = Settings.class.getProtectionDomain().getCodeSource();
            if (src != null && src.getLocation() != null) {
                URI uri = src.getLocation().toURI();
                File dir = new File(uri);
                for (int up = 0; up < 3 && dir != null; up++) {
                    File f = new File(dir, clean);
                    if (f.exists()) {
                        return f;
                    }
                    dir = dir.getParentFile();
                }
            }
        } catch (Exception e) {

        }
        return new File(clean);
    }
}
