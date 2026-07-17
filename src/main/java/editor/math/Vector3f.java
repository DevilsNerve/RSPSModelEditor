package editor.math;

public class Vector3f {
   public float x;
   public float y;
   public float z;

   public Vector3f() {
   }

   public Vector3f(float x, float y, float z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public Vector3f(Vector3f other) {
      this.x = other.x;
      this.y = other.y;
      this.z = other.z;
   }

   @Override
   public String toString() {
      return "Vector3f{x=" + this.x + ", y=" + this.y + ", z=" + this.z + "}";
   }

   @Override
   public int hashCode() {
      int hash = 7;
      hash = 23 * hash + Float.floatToIntBits(this.x);
      hash = 23 * hash + Float.floatToIntBits(this.y);
      return 23 * hash + Float.floatToIntBits(this.z);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj == null) {
         return false;
      } else if (this.getClass() != obj.getClass()) {
         return false;
      } else {
         Vector3f other = (Vector3f)obj;
         if (Float.floatToIntBits(this.x) != Float.floatToIntBits(other.x)) {
            return false;
         } else {
            return Float.floatToIntBits(this.y) != Float.floatToIntBits(other.y) ? false : Float.floatToIntBits(this.z) == Float.floatToIntBits(other.z);
         }
      }
   }

   public float getX() {
      return this.x;
   }

   public void setX(float x) {
      this.x = x;
   }

   public float getY() {
      return this.y;
   }

   public void setY(float y) {
      this.y = y;
   }

   public float getZ() {
      return this.z;
   }

   public void setZ(float z) {
      this.z = z;
   }
}
