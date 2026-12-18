import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class HudBar {

    private final HBox bar;

    private final Label p1Title;
    private final Label p1Lap;
    private final Label p1Speed;
    private final ProgressBar p1Bar;

    private final Label p2Title;
    private final Label p2Lap;
    private final Label p2Speed;
    private final ProgressBar p2Bar;

    private final Label timeLabel;
    private final Label infoLabel;

    public HudBar() {
        this.bar = new HBox(18.0);
        this.bar.setPrefSize(Settings.WIDTH, Settings.HUD_HEIGHT);
        this.bar.setMinSize(Settings.WIDTH, Settings.HUD_HEIGHT);
        this.bar.setMaxSize(Settings.WIDTH, Settings.HUD_HEIGHT);
        this.bar.setAlignment(Pos.CENTER);
        this.bar.setPadding(new Insets(7.0, 16.0, 7.0, 16.0));
        this.bar.setFocusTraversable(false);
        this.bar.setStyle("-fx-background-color: #10151F; -fx-border-color: #3C506E; -fx-border-width: 0 0 2 0;");

        this.p1Title = makeLabel(15.0, Settings.P1_COLOR);
        this.p1Lap = makeLabel(15.0, "#FFFFFF");
        this.p1Speed = makeLabel(14.0, "#DCE6F5");
        this.p1Bar = new ProgressBar(0.0);
        this.p1Bar.setPrefSize(265.0, 16.0);
        this.p1Bar.setFocusTraversable(false);
        VBox leftCard = makePlayerCard(Settings.P1_COLOR, p1Title, p1Lap, p1Speed, p1Bar);

        VBox centerBox = new VBox(2.0);
        centerBox.setPrefWidth(270.0);
        centerBox.setAlignment(Pos.CENTER);
        Label clockHeader = makeLabel(12.0, "#A8BDD8");
        clockHeader.setText("Race Time");
        this.timeLabel = new Label("00:00.0");
        this.timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 24.0));
        this.timeLabel.setTextFill(Color.WHITE);
        this.infoLabel = makeLabel(11.0, "#94A8C4");
        centerBox.getChildren().addAll(clockHeader, timeLabel, infoLabel);

        this.p2Title = makeLabel(15.0, Settings.P2_COLOR);
        this.p2Lap = makeLabel(15.0, "#FFFFFF");
        this.p2Speed = makeLabel(14.0, "#DCE6F5");
        this.p2Bar = new ProgressBar(0.0);
        this.p2Bar.setPrefSize(265.0, 16.0);
        this.p2Bar.setFocusTraversable(false);
        VBox rightCard = makePlayerCard(Settings.P2_COLOR, p2Title, p2Lap, p2Speed, p2Bar);

        this.bar.getChildren().addAll(leftCard, centerBox, rightCard);
    }

    private VBox makePlayerCard(String borderHex, Label title, Label lap, Label speed, ProgressBar prog) {
        VBox card = new VBox(6.0);
        card.setPrefSize(470.0, 66.0);
        card.setPadding(new Insets(6.0, 14.0, 6.0, 14.0));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
            "-fx-background-color: #192232; -fx-background-radius: 10; "
            + "-fx-border-color: " + borderHex + "; -fx-border-radius: 10;"
        );

        HBox row1 = new HBox(20.0);
        row1.setAlignment(Pos.CENTER_LEFT);
        title.setPrefWidth(260.0);
        row1.getChildren().addAll(title, lap);

        HBox row2 = new HBox(14.0);
        row2.setAlignment(Pos.CENTER_LEFT);
        speed.setPrefWidth(155.0);
        row2.getChildren().addAll(speed, prog);

        card.getChildren().addAll(row1, row2);
        return card;
    }

    private Label makeLabel(double size, String color) {
        Label lbl = new Label();
        lbl.setFont(Font.font("SansSerif", FontWeight.BOLD, size));
        lbl.setTextFill(Color.web(color));
        return lbl;
    }

    public void refresh(Player p1, Player p2, int totalLaps, double seconds, boolean debugOn) {
        refreshPlayerBox(p1, totalLaps, p1Title, p1Lap, p1Speed, p1Bar);
        refreshPlayerBox(p2, totalLaps, p2Title, p2Lap, p2Speed, p2Bar);

        timeLabel.setText(formatTime(seconds));
        infoLabel.setText(debugOn ? "ESC: Pause | F3: Checkpoints (ON)" : "ESC: Pause | F3: Checkpoints");
        infoLabel.setTextFill(debugOn ? Color.web("#00FFD2") : Color.web("#94A8C4"));
    }

    private void refreshPlayerBox(
            Player p,
            int totalLaps,
            Label title,
            Label lap,
            Label speedLbl,
            ProgressBar speedBar) {
        Vehicle car = p.getVehicle();
        String state = "";
        if (car.hasBoost()) {
            state = " (Boost)";
        } else if (car.isSlidingOnOil()) {
            state = " (Oil)";
        }

        title.setText(p.getName() + " - " + car.getName() + state);
        lap.setText("Lap " + p.getShownLap(totalLaps) + "/" + totalLaps);

        double abs = Math.abs(car.getSpeed());
        int kmh = (int) Math.round(abs);
        speedLbl.setText("Speed: " + kmh + " km/h");

        double ratio = Math.min(1.0, abs / Settings.MAX_SPEED_BAR);
        speedBar.setProgress(ratio);
        speedBar.setStyle(car.hasBoost() ? "-fx-accent: #00EBFF;" : "-fx-accent: #42B4FF;");
    }

    public static String formatTime(double totalSeconds) {
        if (totalSeconds <= 0.0) {
            return "00:00.0";
        }
        int mins = (int) (totalSeconds / 60.0);
        int secs = ((int) totalSeconds) % 60;
        int tenths = ((int) (totalSeconds * 10.0)) % 10;
        return String.format("%02d:%02d.%d", Integer.valueOf(mins), Integer.valueOf(secs), Integer.valueOf(tenths));
    }

    public HBox getBar() {
        return bar;
    }
}
