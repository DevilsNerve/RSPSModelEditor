package editor.model;

import java.util.List;
import javafx.geometry.Point3D;

public class InformativeTriangle {
   Point3D v1;
   Point3D v2;
   Point3D v3;
   int triangleIndex;
   int v1Index;
   int v2Index;
   int v3Index;
   TriangleUV triangleUvCoordinates;

   public List<Vertex> getVertices() {
      return List.of(
         new Vertex(this.v1, this.triangleUvCoordinates.u1(), this.triangleUvCoordinates.v1(), this.v1Index),
         new Vertex(this.v2, this.triangleUvCoordinates.u2(), this.triangleUvCoordinates.v2(), this.v2Index),
         new Vertex(this.v3, this.triangleUvCoordinates.u3(), this.triangleUvCoordinates.v3(), this.v1Index)
      );
   }

   public Point3D getV1() {
      return this.v1;
   }

   public Point3D getV2() {
      return this.v2;
   }

   public Point3D getV3() {
      return this.v3;
   }

   public int getTriangleIndex() {
      return this.triangleIndex;
   }

   public int getV1Index() {
      return this.v1Index;
   }

   public int getV2Index() {
      return this.v2Index;
   }

   public int getV3Index() {
      return this.v3Index;
   }

   public TriangleUV getTriangleUvCoordinates() {
      return this.triangleUvCoordinates;
   }

   public void setV1(Point3D v1) {
      this.v1 = v1;
   }

   public void setV2(Point3D v2) {
      this.v2 = v2;
   }

   public void setV3(Point3D v3) {
      this.v3 = v3;
   }

   public void setTriangleIndex(int triangleIndex) {
      this.triangleIndex = triangleIndex;
   }

   public void setV1Index(int v1Index) {
      this.v1Index = v1Index;
   }

   public void setV2Index(int v2Index) {
      this.v2Index = v2Index;
   }

   public void setV3Index(int v3Index) {
      this.v3Index = v3Index;
   }

   public void setTriangleUvCoordinates(TriangleUV triangleUvCoordinates) {
      this.triangleUvCoordinates = triangleUvCoordinates;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof InformativeTriangle)) {
         return false;
      }

      InformativeTriangle other = (InformativeTriangle)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (this.getTriangleIndex() != other.getTriangleIndex()) {
         return false;
      }

      if (this.getV1Index() != other.getV1Index()) {
         return false;
      }

      if (this.getV2Index() != other.getV2Index()) {
         return false;
      }

      if (this.getV3Index() != other.getV3Index()) {
         return false;
      }

      Object this$v1 = this.getV1();
      Object other$v1 = other.getV1();
      if (this$v1 == null ? other$v1 == null : this$v1.equals(other$v1)) {
         Object this$v2 = this.getV2();
         Object other$v2 = other.getV2();
         if (this$v2 == null ? other$v2 == null : this$v2.equals(other$v2)) {
            Object this$v3 = this.getV3();
            Object other$v3 = other.getV3();
            if (this$v3 == null ? other$v3 == null : this$v3.equals(other$v3)) {
               Object this$triangleUvCoordinates = this.getTriangleUvCoordinates();
               Object other$triangleUvCoordinates = other.getTriangleUvCoordinates();
               return this$triangleUvCoordinates == null ? other$triangleUvCoordinates == null : this$triangleUvCoordinates.equals(other$triangleUvCoordinates);
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof InformativeTriangle;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getTriangleIndex();
      result = result * 59 + this.getV1Index();
      result = result * 59 + this.getV2Index();
      result = result * 59 + this.getV3Index();
      Object $v1 = this.getV1();
      result = result * 59 + ($v1 == null ? 43 : $v1.hashCode());
      Object $v2 = this.getV2();
      result = result * 59 + ($v2 == null ? 43 : $v2.hashCode());
      Object $v3 = this.getV3();
      result = result * 59 + ($v3 == null ? 43 : $v3.hashCode());
      Object $triangleUvCoordinates = this.getTriangleUvCoordinates();
      return result * 59 + ($triangleUvCoordinates == null ? 43 : $triangleUvCoordinates.hashCode());
   }

   @Override
   public String toString() {
      return "InformativeTriangle(v1="
         + this.getV1()
         + ", v2="
         + this.getV2()
         + ", v3="
         + this.getV3()
         + ", triangleIndex="
         + this.getTriangleIndex()
         + ", v1Index="
         + this.getV1Index()
         + ", v2Index="
         + this.getV2Index()
         + ", v3Index="
         + this.getV3Index()
         + ", triangleUvCoordinates="
         + this.getTriangleUvCoordinates()
         + ")";
   }

   public InformativeTriangle(Point3D v1, Point3D v2, Point3D v3, int triangleIndex, int v1Index, int v2Index, int v3Index, TriangleUV triangleUvCoordinates) {
      this.v1 = v1;
      this.v2 = v2;
      this.v3 = v3;
      this.triangleIndex = triangleIndex;
      this.v1Index = v1Index;
      this.v2Index = v2Index;
      this.v3Index = v3Index;
      this.triangleUvCoordinates = triangleUvCoordinates;
   }
}
