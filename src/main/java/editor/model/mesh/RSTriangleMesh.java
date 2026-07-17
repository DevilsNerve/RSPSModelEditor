package editor.model.mesh;

import editor.math.Vector3i;
import editor.model.Skeleton;
import editor.model.TextureInfo;
import java.util.HashMap;
import java.util.Map;
import javafx.geometry.Point3D;
import javafx.scene.shape.TriangleMesh;

public class RSTriangleMesh extends TriangleMesh {
   private int vertexIndex1;
   private int vertexIndex2;
   private int vertexIndex3;
   private int triangleIndex;
   private int materialId;
   private int mask;
   private int texPoint1;
   private int texPoint2;
   private int texPoint3;
   private boolean textured;
   private int priority;
   private int alpha;
   private Map<Point3D, Vector3i> indicesMap = new HashMap<>();
   private final Map<Integer, Integer> vertexMap = new HashMap<>();
   private final Map<Integer, Integer> triangleMap = new HashMap<>();

   public void setVertexIndices(int vertexIndex1, int vertexIndex2, int vertexIndex3) {
      this.vertexIndex1 = vertexIndex1;
      this.vertexIndex2 = vertexIndex2;
      this.vertexIndex3 = vertexIndex3;
   }

   public void setTexPoints(int texPoint1, int texPoint2, int texPoint3) {
      this.texPoint1 = texPoint1;
      this.texPoint2 = texPoint2;
      this.texPoint3 = texPoint3;
   }

   public TextureInfo toTextureInfo() {
      return new TextureInfo(this.texPoint1, this.texPoint2, this.texPoint3);
   }

   public RSTriangleMesh copy() {
      RSTriangleMesh mesh = new RSTriangleMesh();
      mesh.getTexCoords().setAll(this.getTexCoords());
      mesh.getNormals().setAll(this.getNormals());
      mesh.getPoints().setAll(this.getPoints());
      mesh.getFaces().setAll(this.getFaces());
      mesh.getFaceSmoothingGroups().setAll(this.getFaceSmoothingGroups());
      mesh.setVertexIndices(this.vertexIndex1, this.vertexIndex2, this.vertexIndex3);
      mesh.setTriangleIndex(this.triangleIndex);
      mesh.setMaterialId(this.materialId);
      mesh.setMask(this.mask);
      mesh.setTexPoints(this.texPoint1, this.texPoint2, this.texPoint3);
      mesh.setTextured(this.textured);
      mesh.setPriority(this.priority);
      mesh.setAlpha(this.alpha);
      return mesh;
   }

   public int addVertex(int vertex, int x, int y, int z) {
      int onset = this.getPoints().size() / 3;
      this.getPoints().addAll(new float[]{x, y, z});
      this.vertexMap.putIfAbsent(vertex, onset);
      return this.vertexMap.getOrDefault(vertex, 0);
   }

   public void addTriangle(int triangle) {
      this.triangleMap.putIfAbsent(triangle, this.triangleMap.size() * 9);
   }

   public int addUV(float u, float v) {
      int onset = this.getTexCoords().size() / 2;
      this.getTexCoords().addAll(new float[]{u, v});
      return onset;
   }

   public void clear() {
      this.getTexCoords().clear();
      this.getPoints().clear();
      this.getFaces().clear();
      this.getFaceSmoothingGroups().clear();
   }

   public void updatePoints(Skeleton skeleton) {
      this.vertexMap.forEach((vertex, localVertex) -> {
         int x = skeleton.getX(vertex);
         int y = skeleton.getY(vertex);
         int z = skeleton.getZ(vertex);
         int dx = localVertex * 3;
         if (this.getPoints().get(dx) != x) {
            this.getPoints().set(dx, x);
         }

         int dy = localVertex * 3 + 1;
         if (this.getPoints().get(dy) != y) {
            this.getPoints().set(dy, y);
         }

         int dz = localVertex * 3 + 2;
         if (this.getPoints().get(dz) != z) {
            this.getPoints().set(dz, z);
         }
      });
   }

   public int getVertexIndex1() {
      return this.vertexIndex1;
   }

   public int getVertexIndex2() {
      return this.vertexIndex2;
   }

   public int getVertexIndex3() {
      return this.vertexIndex3;
   }

   public int getTriangleIndex() {
      return this.triangleIndex;
   }

   public int getMaterialId() {
      return this.materialId;
   }

   public int getMask() {
      return this.mask;
   }

   public int getTexPoint1() {
      return this.texPoint1;
   }

   public int getTexPoint2() {
      return this.texPoint2;
   }

   public int getTexPoint3() {
      return this.texPoint3;
   }

   public boolean isTextured() {
      return this.textured;
   }

   public int getPriority() {
      return this.priority;
   }

   public int getAlpha() {
      return this.alpha;
   }

   public Map<Point3D, Vector3i> getIndicesMap() {
      return this.indicesMap;
   }

   public Map<Integer, Integer> getVertexMap() {
      return this.vertexMap;
   }

   public Map<Integer, Integer> getTriangleMap() {
      return this.triangleMap;
   }

   public void setVertexIndex1(int vertexIndex1) {
      this.vertexIndex1 = vertexIndex1;
   }

   public void setVertexIndex2(int vertexIndex2) {
      this.vertexIndex2 = vertexIndex2;
   }

   public void setVertexIndex3(int vertexIndex3) {
      this.vertexIndex3 = vertexIndex3;
   }

   public void setTriangleIndex(int triangleIndex) {
      this.triangleIndex = triangleIndex;
   }

   public void setMaterialId(int materialId) {
      this.materialId = materialId;
   }

   public void setMask(int mask) {
      this.mask = mask;
   }

   public void setTexPoint1(int texPoint1) {
      this.texPoint1 = texPoint1;
   }

   public void setTexPoint2(int texPoint2) {
      this.texPoint2 = texPoint2;
   }

   public void setTexPoint3(int texPoint3) {
      this.texPoint3 = texPoint3;
   }

   public void setTextured(boolean textured) {
      this.textured = textured;
   }

   public void setPriority(int priority) {
      this.priority = priority;
   }

   public void setAlpha(int alpha) {
      this.alpha = alpha;
   }

   public void setIndicesMap(Map<Point3D, Vector3i> indicesMap) {
      this.indicesMap = indicesMap;
   }
}
