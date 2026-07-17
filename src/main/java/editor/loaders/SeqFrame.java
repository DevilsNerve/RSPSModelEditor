package editor.loaders;

import java.util.Arrays;

public class SeqFrame {
   private int id;
   private int[] xModifier;
   private int[] yModifier;
   private int[] zModifier;
   private int[] groups;
   private int groupCount;
   private SeqTransform transform;

   public int getId() {
      return this.id;
   }

   public int[] getXModifier() {
      return this.xModifier;
   }

   public int[] getYModifier() {
      return this.yModifier;
   }

   public int[] getZModifier() {
      return this.zModifier;
   }

   public int[] getGroups() {
      return this.groups;
   }

   public int getGroupCount() {
      return this.groupCount;
   }

   public SeqTransform getTransform() {
      return this.transform;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setXModifier(int[] xModifier) {
      this.xModifier = xModifier;
   }

   public void setYModifier(int[] yModifier) {
      this.yModifier = yModifier;
   }

   public void setZModifier(int[] zModifier) {
      this.zModifier = zModifier;
   }

   public void setGroups(int[] groups) {
      this.groups = groups;
   }

   public void setGroupCount(int groupCount) {
      this.groupCount = groupCount;
   }

   public void setTransform(SeqTransform transform) {
      this.transform = transform;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof SeqFrame)) {
         return false;
      }

      SeqFrame other = (SeqFrame)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (this.getId() != other.getId()) {
         return false;
      }

      if (this.getGroupCount() != other.getGroupCount()) {
         return false;
      }

      if (!Arrays.equals(this.getXModifier(), other.getXModifier())) {
         return false;
      }

      if (!Arrays.equals(this.getYModifier(), other.getYModifier())) {
         return false;
      }

      if (!Arrays.equals(this.getZModifier(), other.getZModifier())) {
         return false;
      }

      if (!Arrays.equals(this.getGroups(), other.getGroups())) {
         return false;
      }

      Object this$transform = this.getTransform();
      Object other$transform = other.getTransform();
      return this$transform == null ? other$transform == null : this$transform.equals(other$transform);
   }

   protected boolean canEqual(Object other) {
      return other instanceof SeqFrame;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + this.getGroupCount();
      result = result * 59 + Arrays.hashCode(this.getXModifier());
      result = result * 59 + Arrays.hashCode(this.getYModifier());
      result = result * 59 + Arrays.hashCode(this.getZModifier());
      result = result * 59 + Arrays.hashCode(this.getGroups());
      Object $transform = this.getTransform();
      return result * 59 + ($transform == null ? 43 : $transform.hashCode());
   }

   @Override
   public String toString() {
      return "SeqFrame(id="
         + this.getId()
         + ", xModifier="
         + Arrays.toString(this.getXModifier())
         + ", yModifier="
         + Arrays.toString(this.getYModifier())
         + ", zModifier="
         + Arrays.toString(this.getZModifier())
         + ", groups="
         + Arrays.toString(this.getGroups())
         + ", groupCount="
         + this.getGroupCount()
         + ", transform="
         + this.getTransform()
         + ")";
   }
}
