package editor.model;

import editor.math.Vector3i;
import java.util.List;

public record TriMesh(List<Vector3i> vertices, List<Vector3i> indices, List<Integer> triangleIndices) {
}
