public class Player {

    private final int id;
    private final String name;
    private final String color;

    private String carType;
    private Vehicle vehicle;

    private int laps;
    private int currentCheckpoint;
    private boolean onFinishLine;

    public Player(int id, String name, String color, String defaultCar) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.carType = defaultCar;
        this.vehicle = Settings.createCar(defaultCar);
        this.laps = 0;
        this.currentCheckpoint = 0;
        this.onFinishLine = false;
    }

    public void setCarType(String type) {
        if (type != null) {
            this.carType = type;
            this.vehicle = Settings.createCar(type);
        }
    }

    public void resetForRace(double startX, double startY, double startAngle) {
        this.vehicle = Settings.createCar(carType);
        this.vehicle.reset(startX, startY, startAngle);
        this.laps = 0;
        this.currentCheckpoint = 0;
        this.onFinishLine = false;
    }

    public void passCheckpoint(int index, int totalCheckpoints) {
        if (index == currentCheckpoint && currentCheckpoint < totalCheckpoints) {
            currentCheckpoint++;
        }
    }

    public boolean crossFinishLine(boolean touching, double finishMaxX, int totalCheckpoints) {
        if (!touching) {
            onFinishLine = false;
            return false;
        }
        double forwardX = Math.cos(Math.toRadians(vehicle.getHeading())) * vehicle.getSpeed();
        if (!onFinishLine
                && currentCheckpoint >= totalCheckpoints
                && forwardX > 8.0
                && vehicle.getX() <= finishMaxX) {
            laps++;
            currentCheckpoint = 0;
            onFinishLine = true;
            return true;
        }
        return false;
    }

    public int getShownLap(int totalLaps) {
        int shown = laps + 1;
        if (shown > totalLaps) {
            return totalLaps;
        }
        return shown;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public String getCarType() {
        return carType;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getLaps() {
        return laps;
    }

    public int getCurrentCheckpoint() {
        return currentCheckpoint;
    }
}
