package editor.model;

public final class IndexedMask {
   private final int index;
   private final int mask;

   public IndexedMask(int index, int mask) {
      this.index = index;
      this.mask = mask;
   }

   public int getIndex() {
      return this.index;
   }

   public int getMask() {
      return this.mask;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof IndexedMask)) {
         return false;
      }

      IndexedMask other = (IndexedMask)o;
      return this.getIndex() != other.getIndex() ? false : this.getMask() == other.getMask();
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getIndex();
      return result * 59 + this.getMask();
   }

   @Override
   public String toString() {
      return "IndexedMask(index=" + this.getIndex() + ", mask=" + this.getMask() + ")";
   }
}
