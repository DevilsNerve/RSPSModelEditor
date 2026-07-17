package editor.loaders;

import java.util.Arrays;

public class ObjectDefinition implements Definition {
   private int id;
   private String name;
   private int[] modelIds;

   public int getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public int[] getModelIds() {
      return this.modelIds;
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

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof ObjectDefinition)) {
         return false;
      }

      ObjectDefinition other = (ObjectDefinition)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (this.getId() != other.getId()) {
         return false;
      }

      Object this$name = this.getName();
      Object other$name = other.getName();
      return (this$name == null ? other$name == null : this$name.equals(other$name)) ? Arrays.equals(this.getModelIds(), other.getModelIds()) : false;
   }

   protected boolean canEqual(Object other) {
      return other instanceof ObjectDefinition;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      Object $name = this.getName();
      result = result * 59 + ($name == null ? 43 : $name.hashCode());
      return result * 59 + Arrays.hashCode(this.getModelIds());
   }

   @Override
   public String toString() {
      return "ObjectDefinition(id=" + this.getId() + ", name=" + this.getName() + ", modelIds=" + Arrays.toString(this.getModelIds()) + ")";
   }
}
