package editor.model;

import javafx.scene.shape.Sphere;

public class SelectedVertexWrapper extends Sphere {
   private int triangleIndex;
   private int vertexIndex;

   public SelectedVertexWrapper(double radius, int triangleIndex, int vertexIndex) {
      super(radius);
      this.triangleIndex = triangleIndex;
      this.vertexIndex = vertexIndex;
   }

   public int getTriangleIndex() {
      return this.triangleIndex;
   }

   public int getVertexIndex() {
      return this.vertexIndex;
   }

   public void setTriangleIndex(int triangleIndex) {
      this.triangleIndex = triangleIndex;
   }

   public void setVertexIndex(int vertexIndex) {
      this.vertexIndex = vertexIndex;
   }

   public String toString() {
      return "SelectedVertexWrapper(triangleIndex=" + this.getTriangleIndex() + ", vertexIndex=" + this.getVertexIndex() + ")";
   }
}
