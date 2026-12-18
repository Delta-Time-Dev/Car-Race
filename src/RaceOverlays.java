import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RaceOverlays {

    private final StackPane countdownBox;
    private final Label countdownText;

    private final StackPane pauseBox;
    private final StackPane winnerBox;
    private final Label winnerHeading;
    private final Label winnerInfo;

    public RaceOverlays(final RaceScreen raceScreen, final GameApp app) {

        this.countdownText = new Label("3");
        this.countdownText.setFont(Font.font("SansSerif", FontWeight.BOLD, 80.0));
        this.countdownText.setTextFill(Color.web("#FFD83B"));

        this.countdownBox = new StackPane(countdownText);
        this.countdownBox.setPrefSize(240.0, 125.0);
        this.countdownBox.setLayoutX((Settings.WIDTH - 240.0) / 2.0);
        this.countdownBox.setLayoutY((Settings.HEIGHT - 125.0) / 2.0 + 25.0);
        this.countdownBox.setMouseTransparent(true);

        this.pauseBox = makeBackdrop();
        VBox pauseCard = makeCard("#5FB8FF", 400.0, 330.0);

        Label pauseTitle = new Label("Paused");
        pauseTitle.setFont(Font.font("SansSerif", FontWeight.BOLD, 30.0));
        pauseTitle.setTextFill(Color.WHITE);

        Button resumeBtn = makeButton("Resume", "#2484D8");
        resumeBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                raceScreen.resumeRace();
            }
        });

        Button restartBtn1 = makeButton("Restart", "#229A5C");
        restartBtn1.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                raceScreen.restartRace();
            }
        });

        Button menuBtn1 = makeButton("Back to Menu", "#364660");
        menuBtn1.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                raceScreen.stopGame();
                app.showMenu();
            }
        });

        Button exitBtn = makeButton("Exit", "#8E2B2B");
        exitBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                raceScreen.stopGame();
                Platform.exit();
            }
        });

        pauseCard.getChildren().addAll(pauseTitle, resumeBtn, restartBtn1, menuBtn1, exitBtn);
        this.pauseBox.getChildren().add(pauseCard);
        this.pauseBox.setVisible(false);

        this.winnerBox = makeBackdrop();
        VBox winCard = makeCard("#FFD83B", 490.0, 310.0);

        this.winnerHeading = new Label("Winner: Player 1");
        this.winnerHeading.setFont(Font.font("SansSerif", FontWeight.BOLD, 32.0));
        this.winnerHeading.setTextFill(Color.web("#FFD83B"));

        this.winnerInfo = new Label();
        this.winnerInfo.setFont(Font.font("SansSerif", FontWeight.BOLD, 19.0));
        this.winnerInfo.setTextFill(Color.WHITE);
        this.winnerInfo.setAlignment(Pos.CENTER);

        Button restartBtn2 = makeButton("Restart", "#229A5C");
        restartBtn2.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                raceScreen.restartRace();
            }
        });

        Button menuBtn2 = makeButton("Back to Menu", "#2484D8");
        menuBtn2.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                raceScreen.stopGame();
                app.showMenu();
            }
        });

        winCard.getChildren().addAll(winnerHeading, winnerInfo, restartBtn2, menuBtn2);
        this.winnerBox.getChildren().add(winCard);
        this.winnerBox.setVisible(false);
    }

    private StackPane makeBackdrop() {
        StackPane pane = new StackPane();
        pane.setPrefSize(Settings.WIDTH, Settings.HEIGHT);
        pane.setStyle("-fx-background-color: rgba(0, 0, 0, 0.72);");
        return pane;
    }

    private VBox makeCard(String borderHex, double w, double h) {
        VBox card = new VBox(15.0);
        card.setPrefSize(w, h);
        card.setMaxSize(w, h);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(22.0));
        card.setStyle(
            "-fx-background-color: #182030; -fx-background-radius: 18; "
            + "-fx-border-color: " + borderHex + "; -fx-border-width: 2.5; -fx-border-radius: 18;"
        );
        return card;
    }

    private Button makeButton(String label, String colorHex) {
        Button btn = new Button(label);
        btn.setPrefSize(270.0, 44.0);
        btn.setFont(Font.font("SansSerif", FontWeight.BOLD, 18.0));
        btn.setTextFill(Color.WHITE);
        btn.setFocusTraversable(false);
        btn.setStyle(
            "-fx-background-color: " + colorHex + "; -fx-background-radius: 10; "
            + "-fx-border-color: #C8DCF5; -fx-border-radius: 10;"
        );
        return btn;
    }

    public void addToPane(Pane root) {
        root.getChildren().addAll(countdownBox, pauseBox, winnerBox);
    }

    public void updateCountdown(double countdownTime, double goTime) {
        if (countdownTime > 0.0) {
            int num = Math.max(1, (int) Math.ceil(countdownTime));
            countdownText.setText(String.valueOf(num));
            countdownText.setTextFill(Color.web("#FFD83B"));
            countdownBox.setStyle(
                "-fx-background-color: rgba(12,16,24,0.88); -fx-background-radius: 20; "
                + "-fx-border-color: #FFD83B; -fx-border-width: 3; -fx-border-radius: 20;"
            );
            countdownBox.setVisible(true);
        } else if (goTime > 0.0) {
            countdownText.setText("GO");
            countdownText.setTextFill(Color.web("#42F078"));
            countdownBox.setStyle(
                "-fx-background-color: rgba(12,16,24,0.88); -fx-background-radius: 20; "
                + "-fx-border-color: #42F078; -fx-border-width: 3; -fx-border-radius: 20;"
            );
            countdownBox.setVisible(true);
        } else {
            countdownBox.setVisible(false);
        }
    }

    public void setPausedVisible(boolean visible) {
        pauseBox.setVisible(visible);
    }

    public void showWinner(Player winner, double totalTime) {
        winnerHeading.setText("Winner: " + winner.getName());
        winnerInfo.setText(
            "Vehicle: " + winner.getVehicle().getName()
            + "\nTime: " + HudBar.formatTime(totalTime)
        );
        winnerBox.setVisible(true);
    }

    public void hidePopups() {
        pauseBox.setVisible(false);
        winnerBox.setVisible(false);
    }
}
