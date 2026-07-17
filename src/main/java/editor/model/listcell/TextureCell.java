package editor.model.listcell;

import editor.model.texture.TextureWrapper;
import javafx.scene.control.ListCell;
import javafx.scene.image.ImageView;

public class TextureCell extends ListCell<TextureWrapper> {
   protected void updateItem(TextureWrapper item, boolean empty) {
      super.updateItem(item, empty);
      if (!empty && item != null) {
         this.setText(String.valueOf(item.getId()));
         ImageView view = new ImageView(item.getImage());
         view.setFitWidth(64.0);
         view.setFitHeight(64.0);
         view.setPreserveRatio(true);
         this.setGraphic(view);
      } else {
         this.setText(null);
         this.setGraphic(null);
      }
   }
}
