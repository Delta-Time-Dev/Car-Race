public abstract class TrackObject {

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final double angle;
    private final double hitScale;
    private final String imagePath;
    private final String color;
    private boolean active;

    public TrackObject(
            double x,
            double y,
            double width,
            double height,
            double angle,
            double hitScale,
            String imagePath,
            String color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.angle = angle;
        this.hitScale = hitScale;
        this.imagePath = imagePath;
        this.color = color;
        this.active = true;
    }

    public abstract void applyEffect(Vehicle v);

    public boolean touchesCar(Vehicle v) {
        if (!active) {
            return false;
        }
        double dx = x - v.getX();
        double dy = y - v.getY();
        double rad = Math.toRadians(v.getHeading());
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        double localX = Math.abs(dx * cos + dy * sin);
        double localY = Math.abs(-dx * sin + dy * cos);

        double objW = (Math.abs(angle) > 45.0 && Math.abs(angle) < 135.0) ? height : width;
        double objH = (Math.abs(angle) > 45.0 && Math.abs(angle) < 135.0) ? width : height;

        double maxDx = (v.getWidth() * 0.42) + (objW * hitScale * 0.5);
        double maxDy = (v.getHeight() * 0.42) + (objH * hitScale * 0.5);
        return localX <= maxDx && localY <= maxDy;
    }

    public void reset() {
        this.active = true;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLeft() {
        return x - width / 2.0;
    }

    public double getTop() {
        return y - height / 2.0;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getAngle() {
        return angle;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getColor() {
        return color;
    }

    public boolean isActive() {
        return active;
    }

    protected void setActive(boolean active) {
        this.active = active;
    }
}
