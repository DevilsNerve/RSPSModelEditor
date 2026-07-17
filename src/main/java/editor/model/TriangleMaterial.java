package editor.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TriangleMaterial {
   private int id;
   private int count;
   private boolean textured;
   private List<Integer> triangleIndices = new ArrayList<>();
   private Map<TextureInfo, List<Integer>> texturePoints = new HashMap<>();

   public TriangleMaterial(int id, boolean textured) {
      this.id = id;
      this.textured = textured;
   }

   public TriangleMaterial() {
   }

   public List<TriangleMaterialCoordinate> toTriangleMaterialCoordinates() {
      List<TriangleMaterialCoordinate> list = new ArrayList<>();
      this.texturePoints.forEach((texturePoint, indices) -> list.add(new TriangleMaterialCoordinate(texturePoint, (List<Integer>)indices)));
      return list;
   }

   public void update(int index, TextureInfo textureInfo) {
      this.count++;
      this.triangleIndices.add(index);
      if (textureInfo.getTexPoint1() != 0 || textureInfo.getTexPoint2() != 0 || textureInfo.getTexPoint3() != 0) {
         if (this.textured) {
            this.texturePoints.computeIfAbsent(textureInfo, k -> new ArrayList<>()).add(index);
         }
      }
   }

   public int getId() {
      return this.id;
   }

   public int getCount() {
      return this.count;
   }

   public boolean isTextured() {
      return this.textured;
   }

   public List<Integer> getTriangleIndices() {
      return this.triangleIndices;
   }

   public Map<TextureInfo, List<Integer>> getTexturePoints() {
      return this.texturePoints;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setCount(int count) {
      this.count = count;
   }

   public void setTextured(boolean textured) {
      this.textured = textured;
   }

   public void setTriangleIndices(List<Integer> triangleIndices) {
      this.triangleIndices = triangleIndices;
   }

   public void setTexturePoints(Map<TextureInfo, List<Integer>> texturePoints) {
      this.texturePoints = texturePoints;
   }

   @Override
   public String toString() {
      return "TriangleMaterial(id="
         + this.getId()
         + ", count="
         + this.getCount()
         + ", textured="
         + this.isTextured()
         + ", triangleIndices="
         + this.getTriangleIndices()
         + ", texturePoints="
         + this.getTexturePoints()
         + ")";
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof TriangleMaterial)) {
         return false;
      }

      TriangleMaterial other = (TriangleMaterial)o;
      if (!other.canEqual(this)) {
         return false;
      }

      Object this$triangleIndices = this.getTriangleIndices();
      Object other$triangleIndices = other.getTriangleIndices();
      return this$triangleIndices == null ? other$triangleIndices == null : this$triangleIndices.equals(other$triangleIndices);
   }

   protected boolean canEqual(Object other) {
      return other instanceof TriangleMaterial;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $triangleIndices = this.getTriangleIndices();
      return result * 59 + ($triangleIndices == null ? 43 : $triangleIndices.hashCode());
   }
}
