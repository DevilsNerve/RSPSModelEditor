package editor.model.listcell;

import editor.loaders.Definition;
import editor.loaders.ItemDefinition;
import editor.loaders.NPCDefinition;
import editor.loaders.ObjectDefinition;
import javafx.scene.control.ListCell;

public class DefinitionCell extends ListCell<Definition> {
   protected void updateItem(Definition item, boolean empty) {
      super.updateItem(item, empty);
      if (!empty && item != null) {
         System.out.println(item);
         Definition def = item;
         if (def instanceof ItemDefinition) {
            ItemDefinition defx = (ItemDefinition)def;
            this.setText(defx.getName());
         } else {
            def = item;
            if (def instanceof NPCDefinition) {
               NPCDefinition defx = (NPCDefinition)def;
               this.setText(defx.getName());
            } else {
               ObjectDefinition defx = (ObjectDefinition)item;
               this.setText(defx.getName());
            }
         }
      } else {
         this.setText(null);
         this.setGraphic(null);
      }
   }
}
