package editor.math;

public class Vector3i {
   int x;
   int y;
   int z;

   public Vector3i multiply(float scalar) {
      return new Vector3i((int)(this.x * scalar), (int)(this.y * scalar), (int)(this.z * scalar));
   }

   public Vector3i decrement(int value) {
      return new Vector3i(this.x - value, this.y - value, this.z - value);
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public void setX(int x) {
      this.x = x;
   }

   public void setY(int y) {
      this.y = y;
   }

   public void setZ(int z) {
      this.z = z;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Vector3i)) {
         return false;
      } else {
         Vector3i other = (Vector3i)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getX() != other.getX()) {
            return false;
         } else {
            return this.getY() != other.getY() ? false : this.getZ() == other.getZ();
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof Vector3i;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getX();
      result = result * 59 + this.getY();
      return result * 59 + this.getZ();
   }

   @Override
   public String toString() {
      return "Vector3i(x=" + this.getX() + ", y=" + this.getY() + ", z=" + this.getZ() + ")";
   }

   public Vector3i(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }
}
