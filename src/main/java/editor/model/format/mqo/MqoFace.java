package editor.model.format.mqo;

import editor.math.Vector3i;
import editor.model.TriangleUV;

public record MqoFace(Vector3i indices, int materialIndex, TriangleUV uv) {
}
