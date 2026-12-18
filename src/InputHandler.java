import java.util.HashSet;
import java.util.Set;
import javafx.scene.input.KeyCode;

public class InputHandler {

    private final Set<KeyCode> activeKeys;

    public InputHandler() {
        this.activeKeys = new HashSet<KeyCode>();
    }

    public void press(KeyCode code) {
        if (code != null) {
            activeKeys.add(code);
        }
    }

    public void release(KeyCode code) {
        if (code != null) {
            activeKeys.remove(code);
        }
    }

    public void clear() {
        activeKeys.clear();
    }

    public boolean isArrowKey(KeyCode code) {
        return code == KeyCode.UP || code == KeyCode.DOWN
            || code == KeyCode.LEFT || code == KeyCode.RIGHT;
    }

    public void updatePlayer1(Vehicle car, double dt) {
        if (activeKeys.contains(KeyCode.W)) {
            car.accelerate(dt);
        }
        if (activeKeys.contains(KeyCode.S)) {
            car.brakeOrReverse(dt);
        }
        if (activeKeys.contains(KeyCode.A)) {
            car.steerLeft(dt);
        }
        if (activeKeys.contains(KeyCode.D)) {
            car.steerRight(dt);
        }
    }

    public void updatePlayer2(Vehicle car, double dt) {
        if (activeKeys.contains(KeyCode.UP)) {
            car.accelerate(dt);
        }
        if (activeKeys.contains(KeyCode.DOWN)) {
            car.brakeOrReverse(dt);
        }
        if (activeKeys.contains(KeyCode.LEFT)) {
            car.steerLeft(dt);
        }
        if (activeKeys.contains(KeyCode.RIGHT)) {
            car.steerRight(dt);
        }
    }
}
