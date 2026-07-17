package editor.model.animation;

import editor.math.Vector3i;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BoneTransform {
   private int id;
   private TransformType type;
   private Vector3i modifier;
   private int[] labels;
   private final List<BoneTransform> children = new ArrayList<>();

   public void addChild(BoneTransform transform) {
      this.children.add(transform);
   }

   public void set(int id, TransformType type, Vector3i modifier, int[] labels) {
      this.id = id;
      this.type = type;
      this.modifier = modifier;
      this.labels = labels;
   }

   public int getId() {
      return this.id;
   }

   public TransformType getType() {
      return this.type;
   }

   public Vector3i getModifier() {
      return this.modifier;
   }

   public int[] getLabels() {
      return this.labels;
   }

   public List<BoneTransform> getChildren() {
      return this.children;
   }

   @Override
   public String toString() {
      return "BoneTransform(id="
         + this.getId()
         + ", type="
         + this.getType()
         + ", modifier="
         + this.getModifier()
         + ", labels="
         + Arrays.toString(this.getLabels())
         + ", children="
         + this.getChildren()
         + ")";
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof BoneTransform)) {
         return false;
      }

      BoneTransform other = (BoneTransform)o;
      return !other.canEqual(this) ? false : this.getId() == other.getId();
   }

   protected boolean canEqual(Object other) {
      return other instanceof BoneTransform;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      return result * 59 + this.getId();
   }
}
