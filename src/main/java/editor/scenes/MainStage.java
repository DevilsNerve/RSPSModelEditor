package editor.scenes;

import com.google.inject.Inject;
import editor.controllers.ModelController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

public class MainStage extends AnchorPane {
   private final ModelController controller;

   @Inject
   public MainStage(ModelController controller) {
      this.controller = controller;
   }

   public void init() {
      FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/modelscene.fxml"));
      loader.setRoot(this);
      loader.setController(this.controller);

      try {
         loader.load();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
