package editor.loaders;

import java.util.Arrays;

public class SeqTransform {
   int id;
   private int[] types;
   private int[][] groupLabels;
   int length;

   public int getId() {
      return this.id;
   }

   public int[] getTypes() {
      return this.types;
   }

   public int[][] getGroupLabels() {
      return this.groupLabels;
   }

   public int getLength() {
      return this.length;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setTypes(int[] types) {
      this.types = types;
   }

   public void setGroupLabels(int[][] groupLabels) {
      this.groupLabels = groupLabels;
   }

   public void setLength(int length) {
      this.length = length;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SeqTransform)) {
         return false;
      } else {
         SeqTransform other = (SeqTransform)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getId() != other.getId()) {
            return false;
         } else if (this.getLength() != other.getLength()) {
            return false;
         } else {
            return !Arrays.equals(this.getTypes(), other.getTypes()) ? false : Arrays.deepEquals(this.getGroupLabels(), other.getGroupLabels());
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof SeqTransform;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + this.getLength();
      result = result * 59 + Arrays.hashCode(this.getTypes());
      return result * 59 + Arrays.deepHashCode(this.getGroupLabels());
   }

   @Override
   public String toString() {
      return "SeqTransform(id="
         + this.getId()
         + ", types="
         + Arrays.toString(this.getTypes())
         + ", groupLabels="
         + Arrays.deepToString(this.getGroupLabels())
         + ", length="
         + this.getLength()
         + ")";
   }
}
