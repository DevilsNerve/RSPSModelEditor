package editor.model.texture;

import javafx.scene.image.Image;

public final class TextureWrapper {
   private final int id;
   private final Image image;

   public TextureWrapper(int id, Image image) {
      this.id = id;
      this.image = image;
   }

   public int getId() {
      return this.id;
   }

   public Image getImage() {
      return this.image;
   }

   @Override
   public String toString() {
      return "TextureWrapper(id=" + this.getId() + ", image=" + this.getImage() + ")";
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof TextureWrapper)) {
         return false;
      }

      TextureWrapper other = (TextureWrapper)o;
      return this.getId() == other.getId();
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      return result * 59 + this.getId();
   }
}
