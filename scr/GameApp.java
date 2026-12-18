import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class GameApp extends Application {

    private Stage stage;
    private Scene scene;
    private StackPane rootHolder;
    private Pane currentPane;

    private Player player1;
    private Player player2;

    private MenuScreen menuScreen;
    private RaceScreen raceScreen;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setTitle("Top-Down Racing Game");
        this.stage.setFullScreenExitHint("");
        this.stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        this.player1 = new Player(1, "Player 1", Settings.P1_COLOR, Settings.SPORTS_NAME);
        this.player2 = new Player(2, "Player 2", Settings.P2_COLOR, Settings.TRUCK_NAME);

        this.rootHolder = new StackPane();
        this.rootHolder.setStyle("-fx-background-color: #0B0F17;");

        this.scene = new Scene(this.rootHolder, Settings.WINDOW_WIDTH, Settings.WINDOW_HEIGHT, Color.BLACK);

        ChangeListener<Number> sizeListener = new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldV, Number newV) {
                updateScale();
            }
        };
        this.scene.widthProperty().addListener(sizeListener);
        this.scene.heightProperty().addListener(sizeListener);

        this.scene.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (raceScreen != null) {
                    raceScreen.onKeyPressed(event);
                }
            }
        });

        this.scene.addEventFilter(KeyEvent.KEY_RELEASED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (raceScreen != null) {
                    raceScreen.onKeyReleased(event);
                }
            }
        });

        this.stage.setScene(this.scene);
        showMenu();
        applyScreenMode();
        this.stage.show();
        updateScale();
    }

    public void showMenu() {
        if (raceScreen != null) {
            raceScreen.stopGame();
            raceScreen = null;
        }
        if (menuScreen == null) {
            menuScreen = new MenuScreen(this, player1, player2);
        } else {
            menuScreen.refreshScreenButton();
        }
        setRootPane(menuScreen.getRoot());
    }

    public void startRace(int laps) {
        if (raceScreen != null) {
            raceScreen.stopGame();
        }
        raceScreen = new RaceScreen(this, player1, player2, laps);
        setRootPane(raceScreen.getRoot());
    }

    private void setRootPane(Pane pane) {
        this.currentPane = pane;
        this.rootHolder.getChildren().clear();
        this.rootHolder.getChildren().add(pane);
        updateScale();
        pane.requestFocus();
    }

    private void updateScale() {
        if (currentPane == null || scene == null) {
            return;
        }
        double w = scene.getWidth();
        double h = scene.getHeight();
        if (w <= 0.0 || h <= 0.0) {
            return;
        }
        double scale = Math.min(w / Settings.WIDTH, h / Settings.HEIGHT);
        currentPane.setScaleX(scale);
        currentPane.setScaleY(scale);
    }

    public void applyScreenMode() {
        if (stage == null) {
            return;
        }
        if (Settings.isFullScreen()) {
            stage.setResizable(true);
            stage.setFullScreen(true);
        } else {
            stage.setFullScreen(false);
            stage.setResizable(true);
            stage.setWidth(Settings.WINDOW_WIDTH + 16.0);
            stage.setHeight(Settings.WINDOW_HEIGHT + 39.0);
            stage.centerOnScreen();
        }
        updateScale();
    }
}
