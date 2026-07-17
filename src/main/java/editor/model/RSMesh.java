package editor.model;

import editor.math.Vector2f;
import editor.math.Vector3i;
import editor.rs.Model;
import editor.util.buffer.ByteBufferUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleIntegerProperty;
import one.util.streamex.IntStreamEx;

public class RSMesh {
   private List<Vector3i> vertices;
   private List<Vector3i> indices;
   private List<Vector2f> texCoords;

   public Map<Integer, RSMesh> buildGroupsDebug(Model model) {
      this.init(model);
      return Map.of(500, this);
   }

   public Map<Integer, RSMesh> buildGroups(Model model) {
      model.computeUVCoordinates();
      Map<Integer, RSMesh> groups = new HashMap<>();
      Map<Vector3i, Integer> newVertices = new LinkedHashMap<>();
      List<Vector3i> newIndices = new ArrayList<>();
      List<Vector2f> texCoords = new ArrayList<>();
      SimpleIntegerProperty counter = new SimpleIntegerProperty();
      Set<RSMaterial> materials = IntStreamEx.range(model.triangleCount)
         .mapToObj(i -> new RSMaterial(model.triangleColors[i], model.triangleAlpha == null ? 255 : model.triangleAlpha[i], model.isTextured(i)))
         .toSet();
      Map<Integer, float[]> triangleToUv = (Map<Integer, float[]>)IntStreamEx.range(model.triangleCount)
         .boxed()
         .collect(Collectors.toMap(Function.identity(), i -> {
            float u1 = model.textureUCoordinates[i][0];
            float u2 = model.textureUCoordinates[i][1];
            float u3 = model.textureUCoordinates[i][2];
            float v1 = model.textureVCoordinates[i][0];
            float v2 = model.textureVCoordinates[i][1];
            float v3 = model.textureVCoordinates[i][2];
            return new float[]{u1, v1, u2, v2, u3, v3};
         }));
      materials.forEach(material -> {
         for (int i = 0; i < model.triangleCount; i++) {
            int c = model.triangleColors[i];
            if (material.id() == c) {
               int v1X = model.verticesXCoordinate[model.faceIndicesA[i]];
               int v1Y = model.verticesYCoordinate[model.faceIndicesA[i]];
               int v1Z = model.verticesZCoordinate[model.faceIndicesA[i]];
               int v2X = model.verticesXCoordinate[model.faceIndicesB[i]];
               int v2Y = model.verticesYCoordinate[model.faceIndicesB[i]];
               int v2Z = model.verticesZCoordinate[model.faceIndicesB[i]];
               int v3X = model.verticesXCoordinate[model.faceIndicesC[i]];
               int v3Y = model.verticesYCoordinate[model.faceIndicesC[i]];
               int v3Z = model.verticesZCoordinate[model.faceIndicesC[i]];
               int newA = this.getNewIndex(new Vector3i(v1X, v1Y, v1Z), newVertices, counter);
               int newB = this.getNewIndex(new Vector3i(v2X, v2Y, v2Z), newVertices, counter);
               int newC = this.getNewIndex(new Vector3i(v3X, v3Y, v3Z), newVertices, counter);
               Vector3i newIndex = new Vector3i(newA, newB, newC);
               newIndices.add(newIndex);
               float[] uv = triangleToUv.get(i);
               if (c == 40) {
                  texCoords.addAll(List.of(new Vector2f(uv[5], uv[4]), new Vector2f(uv[3], uv[2]), new Vector2f(uv[1], uv[0])));
               }
            }
         }

         RSMesh mesh = new RSMesh(new ArrayList<>(newVertices.keySet()), new ArrayList<>(newIndices), texCoords);
         groups.put(material.id(), mesh);
         newVertices.clear();
         newIndices.clear();
         counter.set(0);
      });
      return groups;
   }

   public void init(Model model) {
      model.computeUVCoordinates();
      this.indices = new ArrayList<>();
      this.texCoords = new ArrayList<>();
      this.vertices = new ArrayList<>();

      for (int i = 0; i < model.triangleCount; i++) {
         int faceA = model.faceIndicesA[i];
         int faceB = model.faceIndicesB[i];
         int faceC = model.faceIndicesC[i];
         Vector2f v1UV = new Vector2f(model.textureUCoordinates[i][0], model.textureVCoordinates[i][0]);
         Vector2f v2UV = new Vector2f(model.textureUCoordinates[i][1], model.textureVCoordinates[i][1]);
         Vector2f v3UV = new Vector2f(model.textureUCoordinates[i][2], model.textureVCoordinates[i][2]);
         this.indices.add(new Vector3i(faceA, faceB, faceC));
         this.texCoords.addAll(List.of(v1UV, v2UV, v3UV));
      }

      for (int i = 0; i < model.vertexCount; i++) {
         Vector3i v = new Vector3i(model.verticesXCoordinate[i], model.verticesYCoordinate[i], model.verticesZCoordinate[i]);
         this.vertices.add(v);
      }
   }

   private int getNewIndex(Vector3i vertex, Map<Vector3i, Integer> newVertices, SimpleIntegerProperty counter) {
      int idx = newVertices.getOrDefault(vertex, -1);
      if (idx == -1) {
         newVertices.put(vertex, counter.get());
         counter.set(counter.get() + 1);
         return newVertices.get(vertex);
      } else {
         return idx;
      }
   }

   public FloatBuffer getVertices() {
      FloatBuffer buffer = ByteBufferUtils.createDirectFloatBuffer(this.vertices.size() * 3);
      this.getVertices(buffer);
      buffer.position(0);
      return buffer;
   }

   public IntBuffer getJoints() {
      IntBuffer buffer = ByteBufferUtils.createDirectIntBuffer(this.vertices.size() * 4);

      for (int vertex = 0; vertex < this.vertices.size(); vertex++) {
         buffer.put(vertex);
         buffer.put(0);
         buffer.put(0);
         buffer.put(0);
      }

      buffer.position(0);
      return buffer;
   }

   public FloatBuffer getWeights() {
      FloatBuffer buffer = ByteBufferUtils.createDirectFloatBuffer(this.vertices.size() * 4);

      for (Vector3i vertex : this.vertices) {
         buffer.put(1.0F);
         buffer.put(0.0F);
         buffer.put(0.0F);
         buffer.put(0.0F);
      }

      buffer.position(0);
      return buffer;
   }

   public void getVertices(FloatBuffer target) {
      for (Vector3i vertex : this.vertices) {
         target.put(vertex.getX());
         target.put(vertex.getY() * -1);
         target.put(vertex.getZ() * -1);
      }
   }

   public FloatBuffer getTexCoords() {
      FloatBuffer buffer = ByteBufferUtils.createDirectFloatBuffer(this.texCoords.size() * 2);
      this.getTexCoords(buffer);
      buffer.position(0);
      return buffer;
   }

   public void getTexCoords(FloatBuffer target) {
      for (Vector2f tuple : this.texCoords) {
         target.put(tuple.getX());
         target.put(1.0F - tuple.getY());
      }
   }

   public IntBuffer getFaceVertexIndices() {
      IntBuffer buffer = ByteBufferUtils.createDirectIntBuffer(this.indices.size() * 3);
      this.getFaceVertexIndices(buffer);
      buffer.position(0);
      return buffer;
   }

   public void getFaceVertexIndices(IntBuffer target) {
      for (Vector3i index : this.indices) {
         target.put(index.getX());
         target.put(index.getY());
         target.put(index.getZ());
      }
   }

   public RSMesh() {
   }

   public RSMesh(List<Vector3i> vertices, List<Vector3i> indices, List<Vector2f> texCoords) {
      this.vertices = vertices;
      this.indices = indices;
      this.texCoords = texCoords;
   }
}
