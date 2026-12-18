public abstract class Vehicle {

    private final String name;
    private final String imagePath;
    private final String color;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;
    private final double width;
    private final double height;

    private double x;
    private double y;
    private double heading;
    private double speed;
    private boolean gasOrBrakePressed;

    private double boostTime;
    private double oilTime;
    private double oilCooldown;
    private double loseControlTime;

    public Vehicle(
            String name,
            String imagePath,
            String color,
            double maxSpeed,
            double acceleration,
            double handling,
            double width,
            double height) {
        this.name = name;
        this.imagePath = imagePath;
        this.color = color;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.width = width;
        this.height = height;
    }

    public abstract void onCollision();

    public abstract String getSpecialEffect();

    public void accelerate(double dt) {
        if (oilTime > 0.0 && Math.abs(speed) >= 2.0) {
            return;
        }
        gasOrBrakePressed = true;
        double limit = getCurrentTopSpeed();
        if (speed < 0.0) {
            speed += acceleration * Settings.BRAKE_POWER * dt;
        } else {
            speed += acceleration * dt;
        }
        if (speed > limit) {
            speed = limit;
        }
    }

    public void brakeOrReverse(double dt) {
        if (oilTime > 0.0 && Math.abs(speed) >= 2.0) {
            return;
        }
        gasOrBrakePressed = true;
        double minReverse = -getCurrentTopSpeed() * Settings.REVERSE_FACTOR;
        if (speed > 0.0) {
            speed -= acceleration * Settings.BRAKE_POWER * dt;
        } else {
            speed -= acceleration * dt;
        }
        if (speed < minReverse) {
            speed = minReverse;
        }
    }

    public void steerLeft(double dt) {
        if (isControlLocked()) {
            return;
        }
        heading -= handling * dt;
    }

    public void steerRight(double dt) {
        if (isControlLocked()) {
            return;
        }
        heading += handling * dt;
    }

    public void update(double dt, boolean onGrass) {
        if (boostTime > 0.0) {
            boostTime -= dt;
            if (boostTime < 0.0) {
                boostTime = 0.0;
            }
        }
        if (oilTime > 0.0) {
            oilTime -= dt;
            if (oilTime < 0.0) {
                oilTime = 0.0;
            }
        }
        if (oilCooldown > 0.0) {
            oilCooldown -= dt;
            if (oilCooldown < 0.0) {
                oilCooldown = 0.0;
            }
        }
        if (loseControlTime > 0.0) {
            loseControlTime -= dt;
            if (loseControlTime < 0.0) {
                loseControlTime = 0.0;
            }
        }

        if (!gasOrBrakePressed) {
            double slowRate = (oilTime > 0.0) ? (Settings.FRICTION * 0.08) : Settings.FRICTION;
            if (speed > 0.0) {
                speed -= slowRate * dt;
                if (speed < 0.0) {
                    speed = 0.0;
                }
            } else if (speed < 0.0) {
                speed += slowRate * dt;
                if (speed > 0.0) {
                    speed = 0.0;
                }
            }
        }

        double allowedSpeed = getCurrentTopSpeed();
        if (onGrass) {
            allowedSpeed *= Settings.GRASS_FACTOR;
        }
        if (speed > allowedSpeed) {
            speed -= acceleration * 1.4 * dt;
            if (speed < allowedSpeed) {
                speed = allowedSpeed;
            }
        }
        double minReverseAllowed = -allowedSpeed * Settings.REVERSE_FACTOR;
        if (speed < minReverseAllowed) {
            speed += acceleration * 1.4 * dt;
            if (speed > minReverseAllowed) {
                speed = minReverseAllowed;
            }
        }

        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;

        gasOrBrakePressed = false;
    }

    public double getCurrentTopSpeed() {
        if (boostTime > 0.0) {
            return maxSpeed * Settings.BOOST_FACTOR;
        }
        return maxSpeed;
    }

    public boolean isControlLocked() {
        return oilTime > 0.0 || loseControlTime > 0.0;
    }

    public void startBoost(double seconds, double factor) {
        boostTime = seconds;
        if (speed < -1.0) {
            double revTarget = -maxSpeed * Settings.REVERSE_FACTOR * factor;
            if (speed > revTarget * 0.85) {
                speed = revTarget * 0.85;
            }
        } else {
            double target = maxSpeed * factor;
            if (speed < target * 0.85) {
                speed = target * 0.85;
            }
        }
    }

    public void startOilSlide(double seconds) {
        if (Math.abs(speed) < 2.0 || oilCooldown > 0.0) {
            return;
        }
        oilTime = seconds;
        oilCooldown = seconds + 0.45;
    }

    public void hitWall() {
        speed *= Settings.WALL_BOUNCE;
    }

    public void hitOtherCar() {
        speed *= 0.70;
    }

    public void reset(double startX, double startY, double startAngle) {
        this.x = startX;
        this.y = startY;
        this.heading = startAngle;
        this.speed = 0.0;
        this.boostTime = 0.0;
        this.oilTime = 0.0;
        this.oilCooldown = 0.0;
        this.loseControlTime = 0.0;
        this.gasOrBrakePressed = false;
    }

    protected void reduceSpeed(double ratio) {
        speed *= ratio;
    }

    protected void loseSteering(double seconds) {
        if (loseControlTime < seconds) {
            loseControlTime = seconds;
        }
    }

    public String getName() {
        return name;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getColor() {
        return color;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getRadius() {
        return Math.min(width, height) * 0.46;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getHeading() {
        return heading;
    }

    public void setHeading(double heading) {
        this.heading = heading;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean hasBoost() {
        return boostTime > 0.0;
    }

    public boolean isSlidingOnOil() {
        return oilTime > 0.0;
    }
}
