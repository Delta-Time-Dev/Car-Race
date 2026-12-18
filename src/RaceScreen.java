import java.util.ArrayList;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;

public class RaceScreen {

    private final Player p1;
    private final Player p2;
    private final int totalLaps;

    private final Pane root;
    private final Track track;
    private final TrackView trackView;
    private final HudBar hudBar;
    private final RaceOverlays overlays;
    private final InputHandler input;

    private final ArrayList<ObjectView> objectViews;
    private CarView p1View;
    private CarView p2View;

    private AnimationTimer timer;
    private long lastTime;
    private double countdownTime;
    private double goTime;
    private double raceTime;

    private boolean paused;
    private boolean finished;
    private boolean showCheckpoints;

    public RaceScreen(GameApp app, Player p1, Player p2, int totalLaps) {
        this.p1 = p1;
        this.p2 = p2;
        this.totalLaps = totalLaps;

        this.root = new Pane();
        this.root.setPrefSize(Settings.WIDTH, Settings.HEIGHT);
        this.root.setMinSize(Settings.WIDTH, Settings.HEIGHT);
        this.root.setMaxSize(Settings.WIDTH, Settings.HEIGHT);
        this.root.setStyle("-fx-background-color: #10151F;");

        this.track = new Track();
        this.trackView = new TrackView(track);
        this.hudBar = new HudBar();
        this.overlays = new RaceOverlays(this, app);
        this.input = new InputHandler();
        this.objectViews = ObjectView.createAll(track.getObjects(), trackView.getPane());

        this.root.getChildren().addAll(hudBar.getBar(), trackView.getPane());
        this.overlays.addToPane(this.root);

        restartRace();
    }

    public void restartRace() {
        stopGame();
        input.clear();
        track.resetObjects();
        ObjectView.refreshAll(objectViews);

        p1.resetForRace(track.getP1StartX(), track.getP1StartY(), track.getStartAngle());
        p2.resetForRace(track.getP2StartX(), track.getP2StartY(), track.getStartAngle());

        if (p1View != null) {
            p1View.removeFromPane(trackView.getPane());
        }
        if (p2View != null) {
            p2View.removeFromPane(trackView.getPane());
        }

        p1View = new CarView(p1.getVehicle(), "P1", p1.getColor());
        p2View = new CarView(p2.getVehicle(), "P2", p2.getColor());
        p1View.addToPane(trackView.getPane());
        p2View.addToPane(trackView.getPane());

        countdownTime = 3.0;
        goTime = 0.0;
        raceTime = 0.0;
        paused = false;
        finished = false;

        overlays.hidePopups();
        overlays.updateCountdown(countdownTime, goTime);
        hudBar.refresh(p1, p2, totalLaps, raceTime, showCheckpoints);

        lastTime = 0L;
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateFrame(now);
            }
        };
        timer.start();
        root.requestFocus();
    }

    private void updateFrame(long now) {
        if (lastTime == 0L) {
            lastTime = now;
            return;
        }
        double dt = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;
        if (dt > 0.05) {
            dt = 0.05;
        }

        if (paused || finished) {
            return;
        }

        if (countdownTime > 0.0) {
            countdownTime -= dt;
            if (countdownTime <= 0.0) {
                countdownTime = 0.0;
                goTime = 0.75;
            }
            overlays.updateCountdown(countdownTime, goTime);
            hudBar.refresh(p1, p2, totalLaps, raceTime, showCheckpoints);
            return;
        }

        if (goTime > 0.0) {
            goTime -= dt;
            if (goTime < 0.0) {
                goTime = 0.0;
            }
            overlays.updateCountdown(countdownTime, goTime);
        }

        raceTime += dt;

        Vehicle c1 = p1.getVehicle();
        Vehicle c2 = p2.getVehicle();

        input.updatePlayer1(c1, dt);
        input.updatePlayer2(c2, dt);

        c1.update(dt, !track.isOnRoad(c1.getX(), c1.getY()));
        c2.update(dt, !track.isOnRoad(c2.getX(), c2.getY()));

        track.checkWallCollision(c1);
        track.checkWallCollision(c2);
        track.checkCarsCollision(c1, c2);

        p1View.sync();
        p2View.sync();

        ObjectView.checkAllCollisions(objectViews, p1View, c1, p2View, c2);

        checkProgress(p1, p1View);
        if (!finished) {
            checkProgress(p2, p2View);
        }

        hudBar.refresh(p1, p2, totalLaps, raceTime, showCheckpoints);
    }

    private void checkProgress(Player player, CarView carView) {
        Vehicle car = player.getVehicle();
        int totalCps = track.getCheckpoints().size();
        for (int i = 0; i < totalCps; i++) {
            if (track.getCheckpoints().get(i).touchesCar(car)) {
                player.passCheckpoint(i, totalCps);
            }
        }

        boolean onFinish = track.touchesFinishLine(car);
        double finishMaxX = track.getFinishLine().getX() + track.getFinishLine().getWidth();
        if (player.crossFinishLine(onFinish, finishMaxX, totalCps)) {
            if (player.getLaps() >= totalLaps) {
                finished = true;
                overlays.showWinner(player, raceTime);
            }
        }
    }

    public void resumeRace() {
        paused = false;
        overlays.setPausedVisible(false);
        root.requestFocus();
    }

    public void onKeyPressed(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code == null) {
            return;
        }
        input.press(code);

        if (code == KeyCode.ESCAPE && !finished) {
            paused = !paused;
            overlays.setPausedVisible(paused);
            event.consume();
            return;
        }

        if (code == KeyCode.F3) {
            showCheckpoints = !showCheckpoints;
            trackView.setCheckpointsVisible(showCheckpoints);
            hudBar.refresh(p1, p2, totalLaps, raceTime, showCheckpoints);
            event.consume();
            return;
        }

        if (!paused && !finished && input.isArrowKey(code)) {
            event.consume();
        }
    }

    public void onKeyReleased(KeyEvent event) {
        input.release(event.getCode());
    }

    public void stopGame() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public Pane getRoot() {
        return root;
    }
}
