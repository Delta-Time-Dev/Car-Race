import java.util.ArrayList;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TrackView {

    private final Pane pane;
    private Rectangle finishNode;
    private final ArrayList<Rectangle> checkpointBoxes;
    private final ArrayList<Label> checkpointTags;

    public TrackView(Track track) {
        this.pane = new Pane();
        this.pane.setLayoutX(0.0);
        this.pane.setLayoutY(Settings.HUD_HEIGHT);
        this.pane.setPrefSize(Settings.WIDTH, Settings.TRACK_HEIGHT);

        this.checkpointBoxes = new ArrayList<Rectangle>();
        this.checkpointTags = new ArrayList<Label>();

        drawTrackShapes(track);
    }

    private void drawTrackShapes(Track track) {

        int step = 32;
        int maxH = (int) Math.ceil(Settings.TRACK_HEIGHT);
        for (int y = 0; y < maxH; y += step) {
            Color c = ((y / step) % 2 == 0) ? Color.web("#2E8A3C") : Color.web("#297E36");
            pane.getChildren().add(makeRect(0.0, y, Settings.WIDTH, Math.min(step, maxH - y), c));
        }

        Zone outer = track.getOuterRoad();
        drawCurb(outer.getX() - 8.0, outer.getY() - 8.0, outer.getWidth() + 16.0, outer.getHeight() + 16.0);
        pane.getChildren().add(makeRect(
            outer.getX(), outer.getY(), outer.getWidth(), outer.getHeight(), Color.web("#464C56")
        ));

        Zone inner = track.getInnerGrass();
        drawCurb(inner.getX(), inner.getY(), inner.getWidth(), inner.getHeight());
        pane.getChildren().add(makeRect(
            inner.getX() + 8.0, inner.getY() + 8.0,
            inner.getWidth() - 16.0, inner.getHeight() - 16.0, Color.web("#2C8439")
        ));

        Rectangle centerLine = new Rectangle(
            outer.getX() + 75.0, outer.getY() + 75.0,
            outer.getWidth() - 150.0, outer.getHeight() - 150.0
        );
        centerLine.setFill(Color.TRANSPARENT);
        centerLine.setStroke(Color.rgb(225, 232, 242, 0.55));
        centerLine.setStrokeWidth(2.5);
        centerLine.setArcWidth(36.0);
        centerLine.setArcHeight(36.0);
        centerLine.getStrokeDashArray().addAll(Double.valueOf(18.0), Double.valueOf(16.0));
        pane.getChildren().add(centerLine);

        Zone fin = track.getFinishLine();
        int cell = 16;
        int fw = (int) Math.round(fin.getWidth());
        int fh = (int) Math.round(fin.getHeight());
        for (int ry = 0; ry < fh; ry += cell) {
            for (int cx = 0; cx < fw; cx += cell) {
                boolean white = (((ry / cell) + (cx / cell)) % 2 == 0);
                pane.getChildren().add(makeRect(
                    fin.getX() + cx, fin.getY() + ry,
                    Math.min(cell, fw - cx), Math.min(cell, fh - ry),
                    white ? Color.WHITE : Color.web("#16181C")
                ));
            }
        }

        finishNode = new Rectangle(fin.getX(), fin.getY() - 16.0, fin.getWidth(), fin.getHeight() + 32.0);
        finishNode.setFill(Color.TRANSPARENT);
        pane.getChildren().add(finishNode);

        ArrayList<Zone> walls = track.getWalls();
        for (int i = 0; i < walls.size(); i++) {
            Zone w = walls.get(i);
            Rectangle wallRect = makeRect(w.getX(), w.getY(), w.getWidth(), w.getHeight(), Color.web("#343A44"));
            wallRect.setStroke(Color.web("#D73A3A"));
            wallRect.setStrokeWidth(2.0);
            wallRect.setArcWidth(8.0);
            wallRect.setArcHeight(8.0);
            pane.getChildren().add(wallRect);
        }

        ArrayList<Checkpoint> cps = track.getCheckpoints();
        for (int i = 0; i < cps.size(); i++) {
            Checkpoint cp = cps.get(i);
            Rectangle cpBox = new Rectangle(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
            cpBox.setFill(Color.rgb(0, 255, 210, 0.28));
            cpBox.setStroke(Color.web("#00FFD2"));
            cpBox.setStrokeWidth(2.0);
            cpBox.setVisible(false);

            Label tag = new Label("CP " + (i + 1));
            tag.setFont(Font.font("SansSerif", FontWeight.BOLD, 14.0));
            tag.setTextFill(Color.WHITE);
            tag.setLayoutX(cp.getX() + 6.0);
            tag.setLayoutY(cp.getY() + 6.0);
            tag.setVisible(false);

            checkpointBoxes.add(cpBox);
            checkpointTags.add(tag);
            pane.getChildren().addAll(cpBox, tag);
        }
    }

    private Rectangle makeRect(double x, double y, double w, double h, Paint fill) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(fill);
        return r;
    }

    private void drawCurb(double x, double y, double w, double h) {
        int seg = 24;
        int iw = (int) Math.round(w);
        int ih = (int) Math.round(h);
        for (int dx = 0; dx < iw; dx += seg) {
            Color c = (((dx / seg) % 2) == 0) ? Color.web("#D73030") : Color.web("#F0F2F6");
            double sw = Math.min(seg, iw - dx);
            pane.getChildren().add(makeRect(x + dx, y, sw, 8.0, c));
            pane.getChildren().add(makeRect(x + dx, y + h - 8.0, sw, 8.0, c));
        }
        for (int dy = 0; dy < ih; dy += seg) {
            Color c = (((dy / seg) % 2) == 0) ? Color.web("#D73030") : Color.web("#F0F2F6");
            double sh = Math.min(seg, ih - dy);
            pane.getChildren().add(makeRect(x, y + dy, 8.0, sh, c));
            pane.getChildren().add(makeRect(x + w - 8.0, y + dy, 8.0, sh, c));
        }
    }

    public void setCheckpointsVisible(boolean visible) {
        for (int i = 0; i < checkpointBoxes.size(); i++) {
            checkpointBoxes.get(i).setVisible(visible);
            checkpointTags.get(i).setVisible(visible);
        }
    }

    public boolean touchesCheckpoint(int index, Node carNode) {
        return carNode.getBoundsInParent().intersects(checkpointBoxes.get(index).getBoundsInParent());
    }

    public boolean touchesFinishLine(Node carNode) {
        return carNode.getBoundsInParent().intersects(finishNode.getBoundsInParent());
    }

    public int getCheckpointCount() {
        return checkpointBoxes.size();
    }

    public Pane getPane() {
        return pane;
    }
}
