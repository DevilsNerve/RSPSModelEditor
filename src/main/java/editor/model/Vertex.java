package editor.model;

import javafx.geometry.Point3D;

public record Vertex(Point3D position, double u, double v, int index) {
}
