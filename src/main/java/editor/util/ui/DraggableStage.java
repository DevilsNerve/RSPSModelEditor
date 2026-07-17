package editor.util.ui;

import editor.user.UserPreferences;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class DraggableStage {
   private double xOffset = 0.0;
   private double yOffset = 0.0;
   private final Stage stage;
   private final Parent root;
   private final boolean dragWithCtrl;

   public DraggableStage(Stage stage, boolean dragWithCtrl) {
      this.stage = stage;
      this.root = stage.getScene().getRoot();
      this.dragWithCtrl = dragWithCtrl;
      this.addListener();
   }

   private void addListener() {
      this.root.setOnMousePressed(event -> {
         if (UserPreferences.stagesDraggable.get() && (!this.dragWithCtrl || event.isControlDown())) {
            this.xOffset = event.getSceneX();
            this.yOffset = event.getSceneY();
         }
      });
      this.root.setOnMouseDragged(event -> {
         if (UserPreferences.stagesDraggable.get() && (!this.dragWithCtrl || event.isControlDown())) {
            this.stage.setX(event.getScreenX() - this.xOffset);
            this.stage.setY(event.getScreenY() - this.yOffset);
         }
      });
   }

   public void removeListener() {
      this.root.setOnMousePressed(null);
      this.root.setOnMouseDragged(null);
   }

   public double getXOffset() {
      return this.xOffset;
   }

   public double getYOffset() {
      return this.yOffset;
   }

   public Stage getStage() {
      return this.stage;
   }

   public Parent getRoot() {
      return this.root;
   }

   public boolean isDragWithCtrl() {
      return this.dragWithCtrl;
   }
}
