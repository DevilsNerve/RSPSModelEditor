package editor.polygonalmesh;

public class OriginalPointArray extends SymbolicPointArray {
   PolygonMesh mesh;

   public OriginalPointArray(PolygonMesh mesh) {
      super(new float[mesh.getPoints().size()]);
      this.mesh = mesh;
   }

   @Override
   public void update() {
      this.mesh.getPoints().copyTo(0, this.data, 0, this.data.length);
   }
}
