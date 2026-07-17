package editor.model.mesh;

import java.util.Objects;
import javafx.scene.paint.Material;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;

public class RSTriangleMeshView extends MeshView {
   private Material originalMaterial;
   private boolean modified;

   public RSTriangleMeshView(RSTriangleMesh mesh) {
      super(mesh);
   }

   public void resetColor() {
      this.setMaterial(this.originalMaterial);
   }

   public RSTriangleMesh toRSTriangleMesh() {
      return (RSTriangleMesh)this.getMesh();
   }

   public PhongMaterial getPhongMaterial() {
      return (PhongMaterial)this.getMaterial();
   }

   public PhongMaterial getOriginalPhongMaterial() {
      return (PhongMaterial)this.originalMaterial;
   }

   public RSTriangleMeshView copy() {
      RSTriangleMeshView copy = new RSTriangleMeshView(this.toRSTriangleMesh().copy());
      copy.setOriginalMaterial(this.originalMaterial);
      copy.setMaterial(this.getMaterial());
      return copy;
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         RSTriangleMeshView that = (RSTriangleMeshView)o;
         return this.toRSTriangleMesh().getTriangleIndex() == that.toRSTriangleMesh().getTriangleIndex();
      } else {
         return false;
      }
   }

   public int hashCode() {
      return Objects.hash(this.toRSTriangleMesh().getTriangleIndex());
   }

   public Material getOriginalMaterial() {
      return this.originalMaterial;
   }

   public boolean isModified() {
      return this.modified;
   }

   public void setOriginalMaterial(Material originalMaterial) {
      this.originalMaterial = originalMaterial;
   }

   public void setModified(boolean modified) {
      this.modified = modified;
   }
}
