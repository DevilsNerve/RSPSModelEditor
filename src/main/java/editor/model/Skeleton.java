package editor.model;

import editor.loaders.SeqDefinition;
import editor.loaders.SeqFrame;
import editor.math.Vector3i;
import editor.model.animation.BoneTransform;
import editor.model.animation.TransformType;
import editor.model.definition.SeqFrameDefs;
import editor.rs.Model;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Skeleton {
   private int[] vertexPositionsCopyX;
   private int[] vertexPositionsCopyY;
   private int[] vertexPositionsCopyZ;
   private final Model model;

   public Skeleton(Model model) {
      this.model = model;
   }

   public void cacheVertexPositions() {
      if (this.vertexPositionsCopyX == null) {
         int count = this.model.vertexCount;
         this.vertexPositionsCopyX = Arrays.copyOf(this.model.verticesXCoordinate, count);
         this.vertexPositionsCopyY = Arrays.copyOf(this.model.verticesYCoordinate, count);
         this.vertexPositionsCopyZ = Arrays.copyOf(this.model.verticesZCoordinate, count);
      }
   }

   public void restoreCachedVertexPositions() {
      if (this.vertexPositionsCopyX != null) {
         int count = this.model.vertexCount;
         System.arraycopy(this.vertexPositionsCopyX, 0, this.model.verticesXCoordinate, 0, count);
         System.arraycopy(this.vertexPositionsCopyY, 0, this.model.verticesYCoordinate, 0, count);
         System.arraycopy(this.vertexPositionsCopyZ, 0, this.model.verticesZCoordinate, 0, count);
      }
   }

   public void setX(int vertex, int x) {
      this.model.verticesXCoordinate[vertex] = x;
   }

   public void setY(int vertex, int y) {
      this.model.verticesYCoordinate[vertex] = y;
   }

   public void setZ(int vertex, int z) {
      this.model.verticesZCoordinate[vertex] = z;
   }

   public int getX(int vertex) {
      return this.model.verticesXCoordinate[vertex];
   }

   public int getY(int vertex) {
      return this.model.verticesYCoordinate[vertex];
   }

   public int getZ(int vertex) {
      return this.model.verticesZCoordinate[vertex];
   }

   public int[] getVertexGroup(int target) {
      return target < this.model.labelVertices.length ? this.model.labelVertices[target] : null;
   }

   public List<BoneTransform> buildHierarchy(SeqDefinition definition, SeqFrameDefs seqFrameDefs, int n) {
      int[] frameIds = definition.getFrameIDs();
      Set<BoneTransform> transforms = new LinkedHashSet<>();
      int counter = 0;

      for (int frameId : frameIds) {
         SeqFrame frame = seqFrameDefs.forID(frameId);

         for (int i = 0; i < frame.getGroupCount(); i++) {
            int group = frame.getGroups()[i];
            int type = frame.getTransform().getTypes()[group];
            int[] labels = frame.getTransform().getGroupLabels()[group];
            int x = frame.getXModifier()[i];
            int y = frame.getYModifier()[i];
            int z = frame.getZModifier()[i];
            if (labels.length != 0) {
               BoneTransform transform = new BoneTransform();
               transform.set(counter, TransformType.getByValue(type), new Vector3i(x, y, z), labels);
               transforms.add(transform);
               counter++;
            }
         }
      }

      for (BoneTransform parent : transforms) {
         Set<Integer> parentLabels = Arrays.stream(parent.getLabels()).boxed().collect(Collectors.toCollection(LinkedHashSet::new));
         if (parent.getType() == TransformType.ORIGIN) {
            for (BoneTransform child : transforms) {
               if (!parent.equals(child)) {
                  Set<Integer> childLabels = Arrays.stream(child.getLabels()).boxed().collect(Collectors.toCollection(LinkedHashSet::new));
                  if (parentLabels.containsAll(childLabels)) {
                     parent.addChild(child);
                  }
               }
            }
         }
      }

      return transforms.stream().sorted(Collections.reverseOrder(Comparator.comparingInt(t -> t.getChildren().size()))).limit(n).collect(Collectors.toList());
   }

   public void translate(int vertex, int x, int y, int z) {
      int currentX = this.getX(vertex);
      int currentY = this.getY(vertex);
      int currentZ = this.getZ(vertex);
      int newX = currentX + x;
      int newY = currentY + y;
      int newZ = currentZ + z;
      this.setX(vertex, newX);
      this.setY(vertex, newY);
      this.setZ(vertex, newZ);
   }

   public void scale(int vertex, int x, int y, int z) {
      int currentX = this.getX(vertex);
      int currentY = this.getY(vertex);
      int currentZ = this.getZ(vertex);
      int newX = currentX * x >> 7;
      int newY = currentY * y >> 7;
      int newZ = currentZ * z >> 7;
      this.setX(vertex, newX);
      this.setY(vertex, newY);
      this.setZ(vertex, newZ);
   }

   public void rotateXY(int vertex, int sin, int cos) {
      int x = this.getX(vertex);
      int y = this.getY(vertex);
      int newX = y * sin + x * cos >> 16;
      int newY = y * cos - x * sin >> 16;
      this.setX(vertex, newX);
      this.setY(vertex, newY);
   }

   public void rotateZY(int vertex, int sin, int cos) {
      int z = this.getZ(vertex);
      int y = this.getY(vertex);
      int newZ = y * sin + z * cos >> 16;
      int newY = y * cos - z * sin >> 16;
      this.setZ(vertex, newZ);
      this.setY(vertex, newY);
   }

   public void rotateXZ(int vertex, int sin, int cos) {
      int x = this.getX(vertex);
      int z = this.getZ(vertex);
      int newX = z * sin + x * cos >> 16;
      int newZ = z * cos - x * sin >> 16;
      this.setX(vertex, newX);
      this.setZ(vertex, newZ);
   }
}
