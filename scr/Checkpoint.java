public class Checkpoint {

    private final int index;
    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Checkpoint(int index, double x, double y, double width, double height) {
        this.index = index;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean touchesCar(Vehicle v) {
        double r = Math.max(v.getWidth(), v.getHeight()) * 0.5;
        double nearX = Math.max(x, Math.min(v.getX(), x + width));
        double nearY = Math.max(y, Math.min(v.getY(), y + height));
        double dx = v.getX() - nearX;
        double dy = v.getY() - nearY;
        return dx * dx + dy * dy <= r * r;
    }

    public int getIndex() {
        return index;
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
