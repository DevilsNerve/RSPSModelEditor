package editor.model.listcell;

import com.google.inject.Inject;
import editor.model.TriangleMaterial;
import editor.model.TriangleMaterialCoordinate;
import editor.model.definition.TextureDefs;
import editor.util.ColorUtils;
import javafx.scene.control.TreeCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class MaterialTreeCell extends TreeCell<TriangleMaterial> {
   private final TextureDefs textureDefs;

   @Inject
   public MaterialTreeCell(TextureDefs textureDefs) {
      this.textureDefs = textureDefs;
   }

   protected void updateItem(TriangleMaterial item, boolean empty) {
      super.updateItem(item, empty);
      if (!empty && item != null) {
         if (item.isTextured()) {
            ImageView view = new ImageView();
            Image image = this.textureDefs.getDefinitions().get(item.getId() >= this.textureDefs.getDefinitions().size() ? 40 : item.getId()).getImage();
            view.setFitWidth(32.0);
            view.setFitHeight(32.0);
            view.setPreserveRatio(true);
            view.setImage(image);
            this.setGraphic(view);
         } else {
            Rectangle rectangle = new Rectangle(32.0, 32.0);
            Color color = ColorUtils.hslToColor((short)item.getId(), 0);
            rectangle.setFill(color);
            this.setGraphic(rectangle);
         }

         TriangleMaterial var8 = item;
         if (var8 instanceof TriangleMaterialCoordinate) {
            TriangleMaterialCoordinate coordinate = (TriangleMaterialCoordinate)var8;
            this.setGraphic(null);
            this.setText(coordinate.toString() + " = " + coordinate.getIndices().size());
         } else {
            this.setText("Occurrences: " + item.getCount() + " | " + item.getTriangleIndices());
         }
      } else {
         this.setText(null);
         this.setGraphic(null);
      }
   }
}
