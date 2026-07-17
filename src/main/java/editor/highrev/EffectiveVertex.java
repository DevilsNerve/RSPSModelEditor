package editor.highrev;

public class EffectiveVertex {
   int effector;
   int vertex;

   public int getEffector() {
      return this.effector;
   }

   public int getVertex() {
      return this.vertex;
   }

   public void setEffector(int effector) {
      this.effector = effector;
   }

   public void setVertex(int vertex) {
      this.vertex = vertex;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EffectiveVertex)) {
         return false;
      } else {
         EffectiveVertex other = (EffectiveVertex)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            return this.getEffector() != other.getEffector() ? false : this.getVertex() == other.getVertex();
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof EffectiveVertex;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getEffector();
      return result * 59 + this.getVertex();
   }

   @Override
   public String toString() {
      return "EffectiveVertex(effector=" + this.getEffector() + ", vertex=" + this.getVertex() + ")";
   }

   public EffectiveVertex(int effector, int vertex) {
      this.effector = effector;
      this.vertex = vertex;
   }
}
