import java.io.File;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CarView {

    private final Vehicle vehicle;
    private final Node bodyNode;
    private final Polygon boostFlame;
    private final Circle oilRing;
    private final Label tagLabel;

    public CarView(Vehicle vehicle, String tagText, String accentColor) {
        this.vehicle = vehicle;
        this.oilRing = createOilRing(vehicle);
        this.boostFlame = createFlame();
        this.bodyNode = createCarBody(vehicle);
        this.tagLabel = createTag(tagText, accentColor);
        sync();
    }

    private Node createCarBody(Vehicle v) {
        File file = Settings.getFile(v.getImagePath());
        if (file.exists()) {
            Image img = new Image(file.toURI().toString());
            if (!img.isError()) {
                ImageView view = new ImageView(img);
                view.setFitWidth(v.getWidth());
                view.setFitHeight(v.getHeight());
                view.setSmooth(true);
                return view;
            }
        }
        Rectangle box = new Rectangle(v.getWidth(), v.getHeight(), Color.web(v.getColor()));
        box.setArcWidth(12.0);
        box.setArcHeight(12.0);
        box.setStroke(Color.WHITE);
        return box;
    }

    private Polygon createFlame() {
        Polygon flame = new Polygon(0.0, 8.0, 22.0, 1.0, 22.0, 15.0);
        flame.setFill(Color.web("#00E5FF"));
        flame.setStroke(Color.web("#FFF078"));
        flame.setStrokeWidth(2.0);
        flame.setVisible(false);
        return flame;
    }

    private Circle createOilRing(Vehicle v) {
        double r = Math.min(v.getWidth(), v.getHeight()) * 0.50;
        Circle ring = new Circle(r, Color.TRANSPARENT);
        ring.setStroke(Color.web("#B975FF"));
        ring.setStrokeWidth(2.5);
        ring.setVisible(false);
        return ring;
    }

    private Label createTag(String text, String accentColor) {
        Label lbl = new Label(text);
        lbl.setPrefSize(34.0, 20.0);
        lbl.setAlignment(Pos.CENTER);
        lbl.setFont(Font.font("SansSerif", FontWeight.BOLD, 12.0));
        lbl.setTextFill(Color.WHITE);
        lbl.setMouseTransparent(true);
        lbl.setStyle(
            "-fx-background-color: rgba(15,18,26,0.85); -fx-background-radius: 6; "
            + "-fx-border-color: " + accentColor + "; -fx-border-radius: 6;"
        );
        return lbl;
    }

    public void addToPane(Pane pane) {
        pane.getChildren().addAll(oilRing, boostFlame, bodyNode, tagLabel);
    }

    public void removeFromPane(Pane pane) {
        pane.getChildren().remove(oilRing);
        pane.getChildren().remove(boostFlame);
        pane.getChildren().remove(bodyNode);
        pane.getChildren().remove(tagLabel);
    }

    public void sync() {
        double cx = vehicle.getX();
        double cy = vehicle.getY();
        double angle = vehicle.getHeading();
        double rad = Math.toRadians(angle);

        bodyNode.setLayoutX(cx - vehicle.getWidth() / 2.0);
        bodyNode.setLayoutY(cy - vehicle.getHeight() / 2.0);
        bodyNode.setRotate(angle);

        boolean boosting = vehicle.hasBoost() && vehicle.getSpeed() > 15.0;
        boostFlame.setVisible(boosting);
        if (boosting) {
            double dist = vehicle.getWidth() / 2.0 + 7.0;
            boostFlame.setLayoutX(cx - Math.cos(rad) * dist - 11.0);
            boostFlame.setLayoutY(cy - Math.sin(rad) * dist - 8.0);
            boostFlame.setRotate(angle);
        }

        oilRing.setVisible(vehicle.isSlidingOnOil());
        if (vehicle.isSlidingOnOil()) {
            oilRing.setCenterX(cx);
            oilRing.setCenterY(cy);
        }

        tagLabel.setLayoutX(cx - 17.0);
        tagLabel.setLayoutY(cy - vehicle.getHeight() * 0.65 - 22.0);
    }

    public Node getBodyNode() {
        return bodyNode;
    }
}
