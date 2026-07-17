package editor;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class StartWindowApplication extends Application {
   public static Stage primaryStage;

   public void start(Stage var1) throws Exception {
      FXMLLoader var2 = new FXMLLoader(this.getClass().getResource("/fxml/startwindow.fxml"));
      Scene var3 = new Scene((Parent)var2.load());
      var3.getStylesheets().add(this.getClass().getResource("/css/darktheme.css").toExternalForm());
      var1.setScene(var3);
      var1.setTitle("Xyren Model Editor - by DevilsNerve");
      var1.show();
      primaryStage = var1;
   }
}
