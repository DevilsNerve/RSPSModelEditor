package editor.model;

import javafx.geometry.Point3D;

public final class VertexWeight {
   private final int vertexIndex;
   private final int weight;
   private final Point3D position;

   public VertexWeight(int vertexIndex, int weight, Point3D position) {
      this.vertexIndex = vertexIndex;
      this.weight = weight;
      this.position = position;
   }

   public int getVertexIndex() {
      return this.vertexIndex;
   }

   public int getWeight() {
      return this.weight;
   }

   public Point3D getPosition() {
      return this.position;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof VertexWeight)) {
         return false;
      }

      VertexWeight other = (VertexWeight)o;
      if (this.getVertexIndex() != other.getVertexIndex()) {
         return false;
      }

      if (this.getWeight() != other.getWeight()) {
         return false;
      }

      Object this$position = this.getPosition();
      Object other$position = other.getPosition();
      return this$position == null ? other$position == null : this$position.equals(other$position);
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getVertexIndex();
      result = result * 59 + this.getWeight();
      Object $position = this.getPosition();
      return result * 59 + ($position == null ? 43 : $position.hashCode());
   }

   @Override
   public String toString() {
      return "VertexWeight(vertexIndex=" + this.getVertexIndex() + ", weight=" + this.getWeight() + ", position=" + this.getPosition() + ")";
   }
}
