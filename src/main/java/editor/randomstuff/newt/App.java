package editor.randomstuff.newt;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class App extends Application {
   public void start(Stage primaryStage) {
      primaryStage.setTitle("Test");
      Group g = new Group();
      new Canvas().setup(g);
      Button button = new Button("Click me");
      button.setOnMouseClicked(x -> System.out.println("Clicked"));
      VBox b = new VBox(new Node[]{g, button});
      Scene scene = new Scene(b, 800.0, 600.0);
      scene.setFill(Color.BLACK);
      primaryStage.setScene(scene);
      primaryStage.sizeToScene();
      primaryStage.show();
   }
}
