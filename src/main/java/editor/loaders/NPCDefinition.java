package editor.loaders;

import java.util.Arrays;

public class NPCDefinition implements Definition {
   private int id;
   private String name;
   private int[] modelIds;
   private int[] headModelIds;
   private int standAnim;
   private int walkAnim;
   private int runAnim;

   public int getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public int[] getModelIds() {
      return this.modelIds;
   }

   public int[] getHeadModelIds() {
      return this.headModelIds;
   }

   public int getStandAnim() {
      return this.standAnim;
   }

   public int getWalkAnim() {
      return this.walkAnim;
   }

   public int getRunAnim() {
      return this.runAnim;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setName(String name) {
      this.name = name;
   }

   public void setModelIds(int[] modelIds) {
      this.modelIds = modelIds;
   }

   public void setHeadModelIds(int[] headModelIds) {
      this.headModelIds = headModelIds;
   }

   public void setStandAnim(int standAnim) {
      this.standAnim = standAnim;
   }

   public void setWalkAnim(int walkAnim) {
      this.walkAnim = walkAnim;
   }

   public void setRunAnim(int runAnim) {
      this.runAnim = runAnim;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof NPCDefinition)) {
         return false;
      } else {
         NPCDefinition other = (NPCDefinition)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getId() != other.getId()) {
            return false;
         } else if (this.getStandAnim() != other.getStandAnim()) {
            return false;
         } else if (this.getWalkAnim() != other.getWalkAnim()) {
            return false;
         } else if (this.getRunAnim() != other.getRunAnim()) {
            return false;
         } else {
            Object this$name = this.getName();
            Object other$name = other.getName();
            if (this$name == null ? other$name == null : this$name.equals(other$name)) {
               return !Arrays.equals(this.getModelIds(), other.getModelIds()) ? false : Arrays.equals(this.getHeadModelIds(), other.getHeadModelIds());
            } else {
               return false;
            }
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof NPCDefinition;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + this.getStandAnim();
      result = result * 59 + this.getWalkAnim();
      result = result * 59 + this.getRunAnim();
      Object $name = this.getName();
      result = result * 59 + ($name == null ? 43 : $name.hashCode());
      result = result * 59 + Arrays.hashCode(this.getModelIds());
      return result * 59 + Arrays.hashCode(this.getHeadModelIds());
   }

   @Override
   public String toString() {
      return "NPCDefinition(id="
         + this.getId()
         + ", name="
         + this.getName()
         + ", modelIds="
         + Arrays.toString(this.getModelIds())
         + ", headModelIds="
         + Arrays.toString(this.getHeadModelIds())
         + ", standAnim="
         + this.getStandAnim()
         + ", walkAnim="
         + this.getWalkAnim()
         + ", runAnim="
         + this.getRunAnim()
         + ")";
   }
}
