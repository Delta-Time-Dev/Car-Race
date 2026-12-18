public class Zone {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Zone(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= (x + width) && py >= y && py <= (y + height);
    }

    public boolean touchesCircle(double cx, double cy, double r, double margin) {
        double nearX = Math.max(x, Math.min(cx, x + width));
        double nearY = Math.max(y - margin, Math.min(cy, y + height + margin));
        double dx = cx - nearX;
        double dy = cy - nearY;
        return dx * dx + dy * dy <= r * r;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
