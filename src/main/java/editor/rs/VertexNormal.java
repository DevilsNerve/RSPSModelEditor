package editor.rs;

import editor.math.Vector3f;

public class VertexNormal {
   public int x;
   public int y;
   public int z;
   public int magnitude;

   public Vector3f normalize() {
      Vector3f v = new Vector3f();
      int length = (int)Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
      if (length == 0) {
         length = 1;
      }

      v.x = (float)this.x / length;
      v.y = (float)this.y / length;
      v.z = (float)this.z / length;
      assert v.x >= -1.0F && v.x <= 1.0F;
      assert v.y >= -1.0F && v.y <= 1.0F;
      assert v.z >= -1.0F && v.z <= 1.0F;
      return v;
   }

   @Override
   public String toString() {
      return "VertexNormal{x=" + this.x + ", y=" + this.y + ", z=" + this.z + ", magnitude=" + this.magnitude + "}";
   }
}
