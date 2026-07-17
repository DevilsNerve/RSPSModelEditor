package editor.model.texture;

import java.util.Objects;

public class TexturePoint {
   private int triangleIndex;
   private int texPoint1;
   private int texPoint2;
   private int texPoint3;

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         TexturePoint that = (TexturePoint)o;
         return this.texPoint1 == that.texPoint1 && this.texPoint2 == that.texPoint2 && this.texPoint3 == that.texPoint3;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.texPoint1, this.texPoint2, this.texPoint3);
   }

   @Override
   public String toString() {
      return "TexturePoint{triangleIndex="
         + this.triangleIndex
         + ", texPoint1="
         + this.texPoint1
         + ", texPoint2="
         + this.texPoint2
         + ", texPoint3="
         + this.texPoint3
         + "}";
   }

   public int getTriangleIndex() {
      return this.triangleIndex;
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

   public void setTriangleIndex(int triangleIndex) {
      this.triangleIndex = triangleIndex;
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

   public TexturePoint(int triangleIndex, int texPoint1, int texPoint2, int texPoint3) {
      this.triangleIndex = triangleIndex;
      this.texPoint1 = texPoint1;
      this.texPoint2 = texPoint2;
      this.texPoint3 = texPoint3;
   }
}
