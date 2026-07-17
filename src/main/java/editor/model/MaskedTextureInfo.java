package editor.model;

public final class MaskedTextureInfo {
   private final int mask;
   private final int texPoint1;
   private final int texPoint2;
   private final int texPoint3;

   public MaskedTextureInfo(int mask, int texPoint1, int texPoint2, int texPoint3) {
      this.mask = mask;
      this.texPoint1 = texPoint1;
      this.texPoint2 = texPoint2;
      this.texPoint3 = texPoint3;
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

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof MaskedTextureInfo)) {
         return false;
      } else {
         MaskedTextureInfo other = (MaskedTextureInfo)o;
         if (this.getMask() != other.getMask()) {
            return false;
         } else if (this.getTexPoint1() != other.getTexPoint1()) {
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
      result = result * 59 + this.getMask();
      result = result * 59 + this.getTexPoint1();
      result = result * 59 + this.getTexPoint2();
      return result * 59 + this.getTexPoint3();
   }

   @Override
   public String toString() {
      return "MaskedTextureInfo(mask="
         + this.getMask()
         + ", texPoint1="
         + this.getTexPoint1()
         + ", texPoint2="
         + this.getTexPoint2()
         + ", texPoint3="
         + this.getTexPoint3()
         + ")";
   }
}
