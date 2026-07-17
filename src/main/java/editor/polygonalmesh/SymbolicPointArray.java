package editor.polygonalmesh;

public abstract class SymbolicPointArray {
   public final float[] data;
   public final int numPoints;
   static final int NUM_COMPONENTS_PER_POINT = 3;

   protected SymbolicPointArray(float[] data) {
      this.data = data;
      this.numPoints = data.length / 3;
   }

   public abstract void update();
}
