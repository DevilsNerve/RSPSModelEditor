package editor.model;

import editor.util.Perspective;

public class RSSkin {
   private final Skeleton skeleton;
   private int originX = 0;
   private int originY = 0;
   private int originZ = 0;
   private final int SET_OFFSET = 0;
   private final int APPLY_TRANSLATION = 1;
   private final int APPLY_ROTATION = 2;
   private final int APPLY_SCALING = 3;

   public RSSkin(Skeleton skeleton) {
      this.skeleton = skeleton;
   }

   public int getOriginX() {
      return this.originX;
   }

   public int getOriginY() {
      return this.originY;
   }

   public int getOriginZ() {
      return this.originZ;
   }

   public void animate(int type, int[] labels, int dx, int dy, int dz) {
      this.skeleton.cacheVertexPositions();
      switch (type) {
         case 0:
            this.setOrigin(labels, dx, dy, dz);
            break;
         case 1:
            this.applyTranslation(labels, dx, dy, dz);
            break;
         case 2:
            this.applyRotation(labels, dx, dy, dz);
            break;
         case 3:
            this.applyScaling(labels, dx, dy, dz);
      }
   }

   private void applyScaling(int[] labels, int dx, int dy, int dz) {
      for (int label : labels) {
         if (this.skeleton.getVertexGroup(label) != null) {
            for (int vertex : this.skeleton.getVertexGroup(label)) {
               this.skeleton.translate(vertex, -this.originX, -this.originY, -this.originZ);
               this.skeleton.scale(vertex, dx, dy, dz);
               this.skeleton.translate(vertex, this.originX, this.originY, this.originZ);
            }
         }
      }
   }

   private void applyRotation(int[] labels, int dx, int dy, int dz) {
      for (int label : labels) {
         if (this.skeleton.getVertexGroup(label) != null) {
            for (int vertex : this.skeleton.getVertexGroup(label)) {
               this.skeleton.translate(vertex, -this.originX, -this.originY, -this.originZ);
               if (dz != 0) {
                  this.skeleton.rotateXY(vertex, Perspective.SINE[dz], Perspective.COSINE[dz]);
               }

               if (dx != 0) {
                  this.skeleton.rotateZY(vertex, Perspective.SINE[dx], Perspective.COSINE[dx]);
               }

               if (dy != 0) {
                  this.skeleton.rotateXZ(vertex, Perspective.SINE[dy], Perspective.COSINE[dy]);
               }

               this.skeleton.translate(vertex, this.originX, this.originY, this.originZ);
            }
         }
      }
   }

   private void applyTranslation(int[] labels, int dx, int dy, int dz) {
      for (int label : labels) {
         if (this.skeleton.getVertexGroup(label) != null) {
            for (int vertex : this.skeleton.getVertexGroup(label)) {
               this.skeleton.translate(vertex, dx, dy, dz);
            }
         }
      }
   }

   private void setOrigin(int[] labels, int dx, int dy, int dz) {
      int displacedVertexCount = 0;
      this.resetOffset();

      for (int label : labels) {
         if (this.skeleton.getVertexGroup(label) != null) {
            for (int vertex : this.skeleton.getVertexGroup(label)) {
               this.originX = this.originX + this.skeleton.getX(vertex);
               this.originY = this.originY + this.skeleton.getY(vertex);
               this.originZ = this.originZ + this.skeleton.getZ(vertex);
               displacedVertexCount++;
            }
         }
      }

      if (displacedVertexCount > 0) {
         this.originX = dx + this.originX / displacedVertexCount;
         this.originY = dy + this.originY / displacedVertexCount;
         this.originZ = dz + this.originZ / displacedVertexCount;
      } else {
         this.originX = dx;
         this.originY = dy;
         this.originZ = dz;
      }
   }

   public void resetOffset() {
      this.originX = 0;
      this.originY = 0;
      this.originZ = 0;
   }
}
