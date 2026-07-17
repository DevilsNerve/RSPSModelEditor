package editor.animation;

public enum ModelType {
   SWORD(50),
   SHIELD(28),
   AMULET(8),
   BOOTS(46),
   GLOVES(28);

   int weight;

   ModelType(int weight) {
      this.weight = weight;
   }

   public int getWeight() {
      return this.weight;
   }
}
