package editor.model.listcell;

import editor.model.texture.TexturePoint;
import javafx.scene.control.ListCell;

public class TexturePointCell extends ListCell<TexturePoint> {
   protected void updateItem(TexturePoint item, boolean empty) {
      super.updateItem(item, empty);
      if (!empty && item != null) {
         this.setText(item.getTriangleIndex() + " | " + item.getTexPoint1() + ", " + item.getTexPoint2() + ", " + item.getTexPoint3());
      } else {
         this.setGraphic(null);
         this.setText(null);
      }
   }
}
