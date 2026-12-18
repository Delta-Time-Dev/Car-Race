import java.io.File;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MenuScreen {

    private final GameApp app;
    private final Player[] players;
    private final Pane root;

    private ComboBox<Integer> lapsBox;
    private Button screenBtn;

    private final StackPane[] previews;
    private final ProgressBar[] speedBars;
    private final ProgressBar[] accelBars;
    private final ProgressBar[] turnBars;
    private final Label[] noteLabels;

    public MenuScreen(GameApp app, Player p1, Player p2) {
        this.app = app;
        this.players = new Player[] { p1, p2 };
        this.previews = new StackPane[2];
        this.speedBars = new ProgressBar[2];
        this.accelBars = new ProgressBar[2];
        this.turnBars = new ProgressBar[2];
        this.noteLabels = new Label[2];

        this.root = new Pane();
        this.root.setPrefSize(Settings.WIDTH, Settings.HEIGHT);
        this.root.setMinSize(Settings.WIDTH, Settings.HEIGHT);
        this.root.setMaxSize(Settings.WIDTH, Settings.HEIGHT);
        this.root.setStyle("-fx-background-color: #131924;");

        buildMenu();
        updateCard(0);
        updateCard(1);
    }

    private void buildMenu() {
        VBox layout = new VBox(20.0);
        layout.setPrefSize(Settings.WIDTH, Settings.HEIGHT);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(28.0, 48.0, 24.0, 48.0));

        Label title = new Label("Top-Down Racing Game");
        title.setFont(Font.font("SansSerif", FontWeight.BOLD, 34.0));
        title.setTextFill(Color.web("#55D2FF"));

        HBox cardsRow = new HBox(36.0);
        cardsRow.setAlignment(Pos.CENTER);
        VBox card1 = buildPlayerCard(0, "Player 1 (W, A, S, D)");
        VBox card2 = buildPlayerCard(1, "Player 2 (Arrow Keys)");
        cardsRow.getChildren().addAll(card1, card2);

        HBox optionsRow = new HBox(24.0);
        optionsRow.setAlignment(Pos.CENTER);
        optionsRow.setPadding(new Insets(10.0, 20.0, 10.0, 20.0));
        optionsRow.setStyle(
            "-fx-background-color: #1B2333; -fx-background-radius: 10; "
            + "-fx-border-color: #3C5070; -fx-border-radius: 10;"
        );

        Label lapsLbl = new Label("Laps:");
        lapsLbl.setFont(Font.font("SansSerif", FontWeight.BOLD, 18.0));
        lapsLbl.setTextFill(Color.WHITE);

        lapsBox = new ComboBox<Integer>();
        for (int i = 0; i < Settings.LAP_CHOICES.length; i++) {
            lapsBox.getItems().add(Integer.valueOf(Settings.LAP_CHOICES[i]));
        }
        lapsBox.setValue(Integer.valueOf(Settings.DEFAULT_LAPS));
        lapsBox.setPrefWidth(100.0);
        lapsBox.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        screenBtn = new Button();
        screenBtn.setPrefHeight(36.0);
        screenBtn.setFont(Font.font("SansSerif", FontWeight.BOLD, 14.0));
        screenBtn.setTextFill(Color.WHITE);
        screenBtn.setStyle(
            "-fx-background-color: #28354C; -fx-background-radius: 8; "
            + "-fx-border-color: #6588B8; -fx-border-radius: 8;"
        );
        refreshScreenButton();
        screenBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                Settings.toggleFullScreen();
                refreshScreenButton();
                app.applyScreenMode();
            }
        });

        optionsRow.getChildren().addAll(lapsLbl, lapsBox, screenBtn);

        HBox buttonsRow = new HBox(22.0);
        buttonsRow.setAlignment(Pos.CENTER);

        Button startBtn = new Button("Start Race");
        startBtn.setPrefSize(290.0, 54.0);
        startBtn.setFont(Font.font("SansSerif", FontWeight.BOLD, 22.0));
        startBtn.setTextFill(Color.WHITE);
        startBtn.setStyle(
            "-fx-background-color: #22A65C; -fx-background-radius: 10; "
            + "-fx-border-color: #98FFB8; -fx-border-width: 2; -fx-border-radius: 10;"
        );
        startBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                Integer val = lapsBox.getValue();
                int laps = (val != null) ? val.intValue() : Settings.DEFAULT_LAPS;
                app.startRace(laps);
            }
        });

        Button exitBtn = new Button("Exit");
        exitBtn.setPrefSize(140.0, 54.0);
        exitBtn.setFont(Font.font("SansSerif", FontWeight.BOLD, 18.0));
        exitBtn.setTextFill(Color.WHITE);
        exitBtn.setStyle(
            "-fx-background-color: #8E2B2B; -fx-background-radius: 10; "
            + "-fx-border-color: #E88585; -fx-border-radius: 10;"
        );
        exitBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                Platform.exit();
            }
        });

        buttonsRow.getChildren().addAll(startBtn, exitBtn);
        layout.getChildren().addAll(title, cardsRow, optionsRow, buttonsRow);
        root.getChildren().add(layout);
    }

    private VBox buildPlayerCard(final int idx, String heading) {
        final Player player = players[idx];
        VBox card = new VBox(14.0);
        card.setPrefSize(555.0, 405.0);
        card.setPadding(new Insets(20.0));
        card.setStyle(
            "-fx-background-color: #1A2232; -fx-background-radius: 14; "
            + "-fx-border-color: " + player.getColor() + "; -fx-border-width: 2; -fx-border-radius: 14;"
        );

        Label header = new Label(heading);
        header.setFont(Font.font("SansSerif", FontWeight.BOLD, 20.0));
        header.setTextFill(Color.web(player.getColor()));

        HBox topRow = new HBox(20.0);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox chooseBox = new VBox(8.0);
        Label chooseLbl = new Label("Vehicle:");
        chooseLbl.setFont(Font.font("SansSerif", FontWeight.BOLD, 15.0));
        chooseLbl.setTextFill(Color.LIGHTGRAY);

        final ComboBox<String> carBox = new ComboBox<String>();
        for (int i = 0; i < Settings.CAR_NAMES.length; i++) {
            carBox.getItems().add(Settings.CAR_NAMES[i]);
        }
        carBox.setValue(player.getCarType());
        carBox.setPrefWidth(210.0);
        carBox.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        carBox.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                player.setCarType(carBox.getValue());
                updateCard(idx);
            }
        });
        chooseBox.getChildren().addAll(chooseLbl, carBox);

        previews[idx] = new StackPane();
        previews[idx].setPrefSize(170.0, 94.0);
        previews[idx].setStyle(
            "-fx-background-color: #101520; -fx-background-radius: 10; "
            + "-fx-border-color: #465875; -fx-border-radius: 10;"
        );
        topRow.getChildren().addAll(chooseBox, previews[idx]);

        speedBars[idx] = createBar("#46C3FF");
        accelBars[idx] = createBar("#4BE182");
        turnBars[idx] = createBar("#FFCD42");

        noteLabels[idx] = new Label();
        noteLabels[idx].setFont(Font.font("SansSerif", FontWeight.BOLD, 14.0));
        noteLabels[idx].setTextFill(Color.web("#DCE6F5"));
        noteLabels[idx].setWrapText(true);

        card.getChildren().addAll(
            header,
            topRow,
            createStatRow("Top Speed", speedBars[idx]),
            createStatRow("Acceleration", accelBars[idx]),
            createStatRow("Handling", turnBars[idx]),
            noteLabels[idx]
        );
        return card;
    }

    private ProgressBar createBar(String hex) {
        ProgressBar bar = new ProgressBar(0.5);
        bar.setPrefSize(355.0, 18.0);
        bar.setStyle("-fx-accent: " + hex + ";");
        return bar;
    }

    private HBox createStatRow(String name, ProgressBar bar) {
        HBox row = new HBox(14.0);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(name + ":");
        lbl.setPrefWidth(115.0);
        lbl.setFont(Font.font("SansSerif", FontWeight.BOLD, 15.0));
        lbl.setTextFill(Color.WHITE);
        row.getChildren().addAll(lbl, bar);
        return row;
    }

    private void updateCard(int idx) {
        Vehicle car = players[idx].getVehicle();
        previews[idx].getChildren().clear();
        previews[idx].getChildren().add(buildPreviewIcon(car));
        speedBars[idx].setProgress(Math.min(1.0, car.getMaxSpeed() / Settings.MAX_SPEED_BAR));
        accelBars[idx].setProgress(Math.min(1.0, car.getAcceleration() / Settings.MAX_ACCEL_BAR));
        turnBars[idx].setProgress(Math.min(1.0, car.getHandling() / Settings.MAX_TURN_BAR));
        noteLabels[idx].setText(
            "Speed: " + (int) car.getMaxSpeed()
            + " | Acceleration: " + (int) car.getAcceleration()
            + " | Handling: " + (int) car.getHandling()
            + "\nNote: " + car.getSpecialEffect());
    }

    private Node buildPreviewIcon(Vehicle car) {
        File file = Settings.getFile(car.getImagePath());
        double w = car.getWidth() * 1.35;
        double h = car.getHeight() * 1.35;
        if (file.exists()) {
            Image img = new Image(file.toURI().toString());
            if (!img.isError()) {
                ImageView view = new ImageView(img);
                view.setFitWidth(w);
                view.setFitHeight(h);
                view.setSmooth(true);
                return view;
            }
        }
        Rectangle box = new Rectangle(w, h, Color.web(car.getColor()));
        box.setArcWidth(10.0);
        box.setArcHeight(10.0);
        return box;
    }

    public void refreshScreenButton() {
        if (screenBtn != null) {
            screenBtn.setText(Settings.isFullScreen() ? "Full Screen: ON" : "Full Screen: OFF");
        }
    }

    public Pane getRoot() {
        return root;
    }
}
