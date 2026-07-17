package editor.model;

import editor.model.mesh.RSMeshGroup;
import editor.model.mesh.RSTriangleMesh;
import editor.model.mesh.RSTriangleMeshView;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Saveable {
   Set<RSTriangleMeshView> modifiedMeshes;
   List<RSTriangleMeshView> undoMeshes = new ArrayList<>();

   public Saveable(Set<RSTriangleMeshView> modifiedMeshes) {
      this.modifiedMeshes = modifiedMeshes;
   }

   public void reset(editor.SharedProperties sharedProperties, boolean redo) {
      RSMeshGroup meshGroup = (RSMeshGroup)sharedProperties.getMeshGroup().get();
      int index = 0;

      for (RSTriangleMeshView modifiedView : this.modifiedMeshes) {
         int triangleIndex = modifiedView.toRSTriangleMesh().getTriangleIndex();
         RSTriangleMeshView existingView = meshGroup.getMeshes().get(triangleIndex);
         RSTriangleMesh existingMesh = existingView.toRSTriangleMesh();
         RSTriangleMesh modifiedMesh = modifiedView.toRSTriangleMesh();
         if (redo) {
            if (this.undoMeshes.size() == 0) {
               return;
            }

            RSTriangleMeshView undoView = this.undoMeshes.get(index);
            RSTriangleMesh undoMesh = undoView.toRSTriangleMesh();
            existingMesh.getTexCoords().setAll(undoMesh.getTexCoords());
            existingMesh.setTextured(undoMesh.isTextured());
            existingMesh.setTexPoints(undoMesh.getTexPoint1(), undoMesh.getTexPoint2(), undoMesh.getTexPoint3());
            existingMesh.setPriority(undoMesh.getPriority());
            existingMesh.setAlpha(undoMesh.getAlpha());
            existingView.setMaterial(undoView.getMaterial());
            existingView.setOriginalMaterial(undoView.getOriginalMaterial());
            existingView.setModified(undoView.isModified());
            existingMesh.setMaterialId(undoMesh.getMaterialId());
         } else {
            this.undoMeshes.add(existingView.copy());
            existingMesh.getTexCoords().setAll(modifiedMesh.getTexCoords());
            existingMesh.setTextured(modifiedMesh.isTextured());
            existingMesh.setTexPoints(modifiedMesh.getTexPoint1(), modifiedMesh.getTexPoint2(), modifiedMesh.getTexPoint3());
            existingMesh.setPriority(modifiedMesh.getPriority());
            existingMesh.setAlpha(modifiedMesh.getAlpha());
            existingView.setMaterial(modifiedView.getMaterial());
            existingView.setOriginalMaterial(modifiedView.getOriginalMaterial());
            existingView.setModified(modifiedView.isModified());
            existingMesh.setMaterialId(modifiedMesh.getMaterialId());
         }

         if (!existingView.equals(sharedProperties.getSelectedMesh().get())) {
            existingView.resetColor();
         }

         meshGroup.setLastHoveredMesh(null);
         index++;
         sharedProperties.getSelectedPriority().set(existingMesh.getPriority());
         sharedProperties.getSelectedAlpha().set(existingMesh.getAlpha());
      }
   }

   public Set<RSTriangleMeshView> getModifiedMeshes() {
      return this.modifiedMeshes;
   }

   public List<RSTriangleMeshView> getUndoMeshes() {
      return this.undoMeshes;
   }

   public void setModifiedMeshes(Set<RSTriangleMeshView> modifiedMeshes) {
      this.modifiedMeshes = modifiedMeshes;
   }

   public void setUndoMeshes(List<RSTriangleMeshView> undoMeshes) {
      this.undoMeshes = undoMeshes;
   }
}
