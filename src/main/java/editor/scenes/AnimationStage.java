package editor.scenes;

import com.google.inject.Inject;
import editor.controllers.AnimationController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;

public class AnimationStage extends AnchorPane {
   @Inject
   private AnimationController controller;

   public AnimationController getController() {
      return this.controller;
   }

   public AnimationStage() {
      FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/animationstage.fxml"));
      editor.ModelApplication.getInjector().injectMembers(this);
      loader.setRoot(this);
      this.getStylesheets().add(this.getClass().getResource("/css/selectiontheme.css").toExternalForm());
      this.setBorder(new Border(new BorderStroke[]{new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderStroke.DEFAULT_WIDTHS)}));
      loader.setController(this.controller);

      try {
         loader.load();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
