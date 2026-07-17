package editor.model;

public final class TextureInfo {
   private final int texPoint1;
   private final int texPoint2;
   private final int texPoint3;

   public TextureInfo(int texPoint1, int texPoint2, int texPoint3) {
      this.texPoint1 = texPoint1;
      this.texPoint2 = texPoint2;
      this.texPoint3 = texPoint3;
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

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof TextureInfo)) {
         return false;
      } else {
         TextureInfo other = (TextureInfo)o;
         if (this.getTexPoint1() != other.getTexPoint1()) {
            return false;
         } else {
            return this.getTexPoint2() != other.getTexPoint2() ? false : this.getTexPoint3() == other.getTexPoint3();
         }
      }
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getTexPoint1();
      result = result * 59 + this.getTexPoint2();
      return result * 59 + this.getTexPoint3();
   }

   @Override
   public String toString() {
      return "TextureInfo(texPoint1=" + this.getTexPoint1() + ", texPoint2=" + this.getTexPoint2() + ", texPoint3=" + this.getTexPoint3() + ")";
   }
}
