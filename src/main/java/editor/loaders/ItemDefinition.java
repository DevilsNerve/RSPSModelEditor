package editor.loaders;

public class ItemDefinition implements Definition {
   private int id;
   private int inventoryModelId;
   private int maleEquipModelId;
   private int femaleEquipModelId;
   private String name;

   public int getId() {
      return this.id;
   }

   public int getInventoryModelId() {
      return this.inventoryModelId;
   }

   public int getMaleEquipModelId() {
      return this.maleEquipModelId;
   }

   public int getFemaleEquipModelId() {
      return this.femaleEquipModelId;
   }

   public String getName() {
      return this.name;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setInventoryModelId(int inventoryModelId) {
      this.inventoryModelId = inventoryModelId;
   }

   public void setMaleEquipModelId(int maleEquipModelId) {
      this.maleEquipModelId = maleEquipModelId;
   }

   public void setFemaleEquipModelId(int femaleEquipModelId) {
      this.femaleEquipModelId = femaleEquipModelId;
   }

   public void setName(String name) {
      this.name = name;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof ItemDefinition)) {
         return false;
      }

      ItemDefinition other = (ItemDefinition)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (this.getId() != other.getId()) {
         return false;
      }

      if (this.getInventoryModelId() != other.getInventoryModelId()) {
         return false;
      }

      if (this.getMaleEquipModelId() != other.getMaleEquipModelId()) {
         return false;
      }

      if (this.getFemaleEquipModelId() != other.getFemaleEquipModelId()) {
         return false;
      }

      Object this$name = this.getName();
      Object other$name = other.getName();
      return this$name == null ? other$name == null : this$name.equals(other$name);
   }

   protected boolean canEqual(Object other) {
      return other instanceof ItemDefinition;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + this.getInventoryModelId();
      result = result * 59 + this.getMaleEquipModelId();
      result = result * 59 + this.getFemaleEquipModelId();
      Object $name = this.getName();
      return result * 59 + ($name == null ? 43 : $name.hashCode());
   }

   @Override
   public String toString() {
      return "ItemDefinition(id="
         + this.getId()
         + ", inventoryModelId="
         + this.getInventoryModelId()
         + ", maleEquipModelId="
         + this.getMaleEquipModelId()
         + ", femaleEquipModelId="
         + this.getFemaleEquipModelId()
         + ", name="
         + this.getName()
         + ")";
   }
}
