package editor.math;

public class Vector2f {
   float x;
   float y;

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public void setX(float x) {
      this.x = x;
   }

   public void setY(float y) {
      this.y = y;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Vector2f)) {
         return false;
      } else {
         Vector2f other = (Vector2f)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            return Float.compare(this.getX(), other.getX()) != 0 ? false : Float.compare(this.getY(), other.getY()) == 0;
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof Vector2f;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + Float.floatToIntBits(this.getX());
      return result * 59 + Float.floatToIntBits(this.getY());
   }

   @Override
   public String toString() {
      return "Vector2f(x=" + this.getX() + ", y=" + this.getY() + ")";
   }

   public Vector2f(float x, float y) {
      this.x = x;
      this.y = y;
   }
}
