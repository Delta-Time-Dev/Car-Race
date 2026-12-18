import java.util.ArrayList;

public class Track {

    private final Zone outerRoad;
    private final Zone innerGrass;
    private final Zone finishLine;

    private final ArrayList<Zone> walls;
    private final ArrayList<Checkpoint> checkpoints;
    private final ArrayList<TrackObject> objects;

    private final double p1StartX;
    private final double p1StartY;
    private final double p2StartX;
    private final double p2StartY;
    private final double startAngle;

    public Track() {
        this.walls = new ArrayList<Zone>();
        this.checkpoints = new ArrayList<Checkpoint>();
        this.objects = new ArrayList<TrackObject>();

        this.outerRoad = new Zone(56.0, 44.0, 1168.0, 550.0);
        this.innerGrass = new Zone(206.0, 194.0, 868.0, 250.0);
        this.finishLine = new Zone(624.0, 44.0, 32.0, 150.0);

        double w = 16.0;
        double areaW = Settings.WIDTH;
        double areaH = Settings.TRACK_HEIGHT;
        walls.add(new Zone(0.0, 0.0, areaW, w));
        walls.add(new Zone(0.0, areaH - w, areaW, w));
        walls.add(new Zone(0.0, 0.0, w, areaH));
        walls.add(new Zone(areaW - w, 0.0, w, areaH));
        walls.add(new Zone(238.0, 226.0, 804.0, 186.0));

        this.p1StartX = 535.0;
        this.p1StartY = 82.0;
        this.p2StartX = 495.0;
        this.p2StartY = 156.0;
        this.startAngle = 0.0;

        checkpoints.add(new Checkpoint(0, 985.0, 28.0, 44.0, 182.0));
        checkpoints.add(new Checkpoint(1, 1058.0, 297.0, 182.0, 44.0));
        checkpoints.add(new Checkpoint(2, 855.0, 428.0, 44.0, 182.0));
        checkpoints.add(new Checkpoint(3, 225.0, 428.0, 44.0, 182.0));
        checkpoints.add(new Checkpoint(4, 40.0, 297.0, 182.0, 44.0));

        objects.add(new Boost(770.0, 82.0, 0.0));
        objects.add(new Obstacle(915.0, 156.0));

        objects.add(new OilSpill(1112.0, 235.0));
        objects.add(new Boost(1186.0, 390.0, 90.0));

        objects.add(new Obstacle(980.0, 556.0));
        objects.add(new Boost(755.0, 482.0, 180.0));
        objects.add(new OilSpill(530.0, 556.0));
        objects.add(new Obstacle(305.0, 482.0));

        objects.add(new OilSpill(168.0, 390.0));
        objects.add(new Boost(94.0, 235.0, -90.0));

        objects.add(new Obstacle(310.0, 82.0));
    }

    public boolean touchesFinishLine(Vehicle v) {
        double r = Math.max(v.getWidth(), v.getHeight()) * 0.5;
        return finishLine.touchesCircle(v.getX(), v.getY(), r, 16.0);
    }

    public boolean isOnRoad(double x, double y) {
        return outerRoad.contains(x, y) && !innerGrass.contains(x, y);
    }

    public void checkWallCollision(Vehicle car) {
        double r = car.getRadius();
        double cx = car.getX();
        double cy = car.getY();
        boolean hit = false;

        for (int i = 0; i < walls.size(); i++) {
            Zone wall = walls.get(i);
            double nearX = Math.max(wall.getX(), Math.min(cx, wall.getX() + wall.getWidth()));
            double nearY = Math.max(wall.getY(), Math.min(cy, wall.getY() + wall.getHeight()));

            double dx = cx - nearX;
            double dy = cy - nearY;
            double distSq = dx * dx + dy * dy;

            if (distSq < r * r) {
                hit = true;
                double dist = Math.sqrt(distSq);
                if (dist > 0.001) {
                    double push = (r - dist) + 0.5;
                    cx += (dx / dist) * push;
                    cy += (dy / dist) * push;
                } else {
                    double rad = Math.toRadians(car.getHeading());
                    cx -= Math.cos(rad) * 5.0;
                    cy -= Math.sin(rad) * 5.0;
                }
            }
        }

        double minX = 16.0 + r;
        double maxX = Settings.WIDTH - 16.0 - r;
        double minY = 16.0 + r;
        double maxY = Settings.TRACK_HEIGHT - 16.0 - r;

        if (cx < minX) {
            cx = minX;
            hit = true;
        } else if (cx > maxX) {
            cx = maxX;
            hit = true;
        }
        if (cy < minY) {
            cy = minY;
            hit = true;
        } else if (cy > maxY) {
            cy = maxY;
            hit = true;
        }

        if (hit) {
            car.setPosition(cx, cy);
            car.hitWall();
        }
    }

    public void checkCarsCollision(Vehicle c1, Vehicle c2) {
        double dx = c2.getX() - c1.getX();
        double dy = c2.getY() - c1.getY();
        double minDist = c1.getRadius() + c2.getRadius();
        double distSq = dx * dx + dy * dy;

        if (distSq < minDist * minDist) {
            double dist = Math.sqrt(distSq);
            double nx = (dist > 0.001) ? (dx / dist) : 1.0;
            double ny = (dist > 0.001) ? (dy / dist) : 0.0;
            double push = (minDist - dist) / 2.0 + 0.5;

            c1.setPosition(c1.getX() - nx * push, c1.getY() - ny * push);
            c2.setPosition(c2.getX() + nx * push, c2.getY() + ny * push);
            c1.hitOtherCar();
            c2.hitOtherCar();
        }
    }

    public void resetObjects() {
        for (int i = 0; i < objects.size(); i++) {
            objects.get(i).reset();
        }
    }

    public Zone getOuterRoad() {
        return outerRoad;
    }

    public Zone getInnerGrass() {
        return innerGrass;
    }

    public Zone getFinishLine() {
        return finishLine;
    }

    public ArrayList<Zone> getWalls() {
        return walls;
    }

    public ArrayList<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public ArrayList<TrackObject> getObjects() {
        return objects;
    }

    public double getP1StartX() {
        return p1StartX;
    }

    public double getP1StartY() {
        return p1StartY;
    }

    public double getP2StartX() {
        return p2StartX;
    }

    public double getP2StartY() {
        return p2StartY;
    }

    public double getStartAngle() {
        return startAngle;
    }
}
