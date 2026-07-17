package editor.scenes;

import com.google.inject.Inject;
import editor.controllers.SelectionController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;

public class SelectionStage extends AnchorPane {
   @Inject
   private SelectionController controller;

   public SelectionStage() {
      editor.ModelApplication.getInjector().injectMembers(this);
      FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/selectionstage.fxml"));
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
