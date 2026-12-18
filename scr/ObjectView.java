import java.io.File;
import java.util.ArrayList;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

public class ObjectView {

    private final TrackObject item;
    private final Node node;

    public ObjectView(TrackObject item) {
        this.item = item;
        this.node = buildNode(item);
    }

    private Node buildNode(TrackObject obj) {
        File file = Settings.getFile(obj.getImagePath());
        Node visual = null;
        if (file.exists()) {
            Image img = new Image(file.toURI().toString());
            if (!img.isError()) {
                ImageView view = new ImageView(img);
                view.setFitWidth(obj.getWidth());
                view.setFitHeight(obj.getHeight());
                view.setSmooth(true);
                visual = view;
            }
        }
        if (visual == null) {
            visual = buildFallbackShape(obj);
        }

        visual.setLayoutX(obj.getLeft());
        visual.setLayoutY(obj.getTop());
        visual.setRotate(obj.getAngle());
        return visual;
    }

    private Node buildFallbackShape(TrackObject obj) {
        Pane holder = new Pane();
        double w = obj.getWidth();
        double h = obj.getHeight();
        holder.setPrefSize(w, h);

        Rectangle base = new Rectangle(w, h, Color.web(obj.getColor()));
        base.setArcWidth(12.0);
        base.setArcHeight(12.0);
        base.setStroke(Color.WHITE);
        base.setStrokeWidth(1.8);

        if (w > h + 8.0) {
            Polygon arrow = new Polygon(
                w * 0.28, h * 0.22,
                w * 0.76, h * 0.50,
                w * 0.28, h * 0.78
            );
            arrow.setFill(Color.YELLOW);
            holder.getChildren().addAll(base, arrow);
        } else {
            Circle inner = new Circle(Math.min(w, h) * 0.26, Color.TRANSPARENT);
            inner.setCenterX(w / 2.0);
            inner.setCenterY(h / 2.0);
            inner.setStroke(Color.WHITE);
            inner.setStrokeWidth(2.0);
            holder.getChildren().addAll(base, inner);
        }
        return holder;
    }

    public void addToPane(Pane pane) {
        pane.getChildren().add(node);
    }

    public void checkAndApply(CarView carView, Vehicle vehicle) {
        if (!item.isActive()) {
            return;
        }
        if (item.touchesCar(vehicle)) {
            item.applyEffect(vehicle);
            node.setVisible(item.isActive());
        }
    }

    public void refreshVisibility() {
        node.setVisible(item.isActive());
    }

    public Node getNode() {
        return node;
    }

    public static ArrayList<ObjectView> createAll(ArrayList<TrackObject> objects, Pane trackPane) {
        ArrayList<ObjectView> list = new ArrayList<ObjectView>();
        for (int i = 0; i < objects.size(); i++) {
            ObjectView view = new ObjectView(objects.get(i));
            view.addToPane(trackPane);
            list.add(view);
        }
        return list;
    }

    public static void refreshAll(ArrayList<ObjectView> views) {
        for (int i = 0; i < views.size(); i++) {
            views.get(i).refreshVisibility();
        }
    }

    public static void checkAllCollisions(
            ArrayList<ObjectView> views,
            CarView p1View,
            Vehicle c1,
            CarView p2View,
            Vehicle c2) {
        for (int i = 0; i < views.size(); i++) {
            ObjectView view = views.get(i);
            view.checkAndApply(p1View, c1);
            view.checkAndApply(p2View, c2);
        }
    }
}
