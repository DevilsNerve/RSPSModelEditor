package editor.model;

import java.util.List;

public class TriangleMaterialCoordinate extends TriangleMaterial {
   private final TextureInfo texturePoint;
   private final List<Integer> indices;

   @Override
   public String toString() {
      return this.texturePoint.getTexPoint1() + ", " + this.texturePoint.getTexPoint2() + ", " + this.texturePoint.getTexPoint3();
   }

   public TextureInfo getTexturePoint() {
      return this.texturePoint;
   }

   public List<Integer> getIndices() {
      return this.indices;
   }

   public TriangleMaterialCoordinate(TextureInfo texturePoint, List<Integer> indices) {
      this.texturePoint = texturePoint;
      this.indices = indices;
   }
}
