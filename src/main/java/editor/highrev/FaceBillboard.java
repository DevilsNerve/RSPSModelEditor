package editor.highrev;

public class FaceBillboard {
   int id;
   int face;
   int skin;
   int distance;

   public int getId() {
      return this.id;
   }

   public int getFace() {
      return this.face;
   }

   public int getSkin() {
      return this.skin;
   }

   public int getDistance() {
      return this.distance;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setFace(int face) {
      this.face = face;
   }

   public void setSkin(int skin) {
      this.skin = skin;
   }

   public void setDistance(int distance) {
      this.distance = distance;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof FaceBillboard)) {
         return false;
      } else {
         FaceBillboard other = (FaceBillboard)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getId() != other.getId()) {
            return false;
         } else if (this.getFace() != other.getFace()) {
            return false;
         } else {
            return this.getSkin() != other.getSkin() ? false : this.getDistance() == other.getDistance();
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof FaceBillboard;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + this.getFace();
      result = result * 59 + this.getSkin();
      return result * 59 + this.getDistance();
   }

   @Override
   public String toString() {
      return "FaceBillboard(id=" + this.getId() + ", face=" + this.getFace() + ", skin=" + this.getSkin() + ", distance=" + this.getDistance() + ")";
   }

   public FaceBillboard(int id, int face, int skin, int distance) {
      this.id = id;
      this.face = face;
      this.skin = skin;
      this.distance = distance;
   }
}
