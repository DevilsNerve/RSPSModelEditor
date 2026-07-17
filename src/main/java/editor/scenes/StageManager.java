package editor.scenes;

import com.google.inject.Singleton;
import editor.user.UserPreferences;
import editor.util.ui.DraggableStage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

@Singleton
public final class StageManager {
   private final Map<String, Stage> stages = new HashMap<>();
   private final Map<String, DraggableStage> dragListeners = new HashMap<>();
   private final Set<Stage> openStages = new HashSet<>();

   public Stage initStage(String key) {
      return this.stages.computeIfAbsent(key, this::createStage);
   }

   public Pane getStage(String key) {
      return (Pane)this.initStage(key).getScene().getRoot();
   }

   private Stage createStage(String key) {
      StageManager.StageData data = StageManager.StageData.get(key);
      Parent root = data.createPane();
      Stage stage = new Stage();
      stage.initStyle(data.getStyle());
      stage.setAlwaysOnTop(data.isAlwaysOnTop());
      Scene scene = new Scene(root);
      stage.setScene(scene);
      this.addListeners(data.getKey(), stage, data.isDraggable(), data.isDragWithCtrl(), data.isCloseOnEsc());
      return stage;
   }

   private void addListeners(String key, Stage stage, boolean draggable, boolean dragWithCtrl, boolean closeOnEsc) {
      if (draggable) {
         DraggableStage draggableStage = new DraggableStage(stage, dragWithCtrl);
         this.dragListeners.put(key, draggableStage);
      }

      if (closeOnEsc) {
         stage.getScene().addEventFilter(KeyEvent.KEY_PRESSED, evt -> {
            if (evt.getCode().equals(KeyCode.ESCAPE) && UserPreferences.closeOnEsc.get()) {
               this.hide(stage);
            }
         });
      }
   }

   public void show(String key) {
      Stage stage = this.initStage(key);
      this.show(stage);
   }

   public void hide(String key) {
      Stage stage = this.initStage(key);
      this.hide(stage);
   }

   public void show(Stage stage) {
      stage.show();
      this.openStages.add(stage);
   }

   public void hide(Stage stage) {
      stage.hide();
      this.openStages.remove(stage);
   }

   public void removeDragListener(String key) {
      DraggableStage draggableStage = this.dragListeners.get(key);
      if (draggableStage != null) {
         draggableStage.removeListener();
         this.dragListeners.remove(key);
      }
   }

   public void addDragListener(String key, Stage stage) {
      DraggableStage draggableStage = new DraggableStage(stage, false);
      this.dragListeners.put(key, draggableStage);
   }

   public void switchVisibility(String key) {
      Stage stage = this.initStage(key);
      if (stage.isShowing()) {
         this.hide(stage);
      } else {
         this.show(stage);
      }
   }

   public void onIconified(boolean minimized) {
      if (minimized) {
         this.openStages.forEach(Window::hide);
      } else {
         this.openStages.forEach(Stage::show);
      }
   }

   public void hideAll() {
      new HashSet<>(this.openStages).forEach(Stage::hide);
      this.openStages.clear();
   }

   private enum StageData {
      SELECTION_STAGE("selectionstage", SelectionStage::new, StageStyle.UNDECORATED, true, true, false, true),
      MATERIAL_STAGE("materialstage", MaterialStage::new, StageStyle.TRANSPARENT, true, true, false, true),
      WEIGHT_STAGE("weightstage", WeightStage::new, StageStyle.UNDECORATED, true, true, false, true),
      ANIMATION_VIEWER_STAGE("animationviewerstage", AnimationViewerStage::new, StageStyle.UNDECORATED, true, true, false, true),
      MAPPING_STAGE("mappingstage", MappingStage::new, StageStyle.UNDECORATED, true, true, true, true);

      private final String key;
      private final Supplier<? extends Pane> paneFactory;
      private final StageStyle style;
      private final boolean alwaysOnTop;
      private final boolean draggable;
      private final boolean dragWithCtrl;
      private final boolean closeOnEsc;
      private static final StageManager.StageData[] VALUES = values();

      private static StageManager.StageData get(String key) {
         return Arrays.stream(VALUES).filter(scene -> scene.getKey().equalsIgnoreCase(key)).findFirst().orElseThrow(IllegalArgumentException::new);
      }

      public String getKey() {
         return this.key;
      }

      public Pane createPane() {
         return this.paneFactory.get();
      }

      public StageStyle getStyle() {
         return this.style;
      }

      public boolean isAlwaysOnTop() {
         return this.alwaysOnTop;
      }

      public boolean isDraggable() {
         return this.draggable;
      }

      public boolean isDragWithCtrl() {
         return this.dragWithCtrl;
      }

      public boolean isCloseOnEsc() {
         return this.closeOnEsc;
      }

      StageData(String key, Supplier<? extends Pane> paneFactory, StageStyle style, boolean alwaysOnTop, boolean draggable, boolean dragWithCtrl, boolean closeOnEsc) {
         this.key = key;
         this.paneFactory = paneFactory;
         this.style = style;
         this.alwaysOnTop = alwaysOnTop;
         this.draggable = draggable;
         this.dragWithCtrl = dragWithCtrl;
         this.closeOnEsc = closeOnEsc;
      }
   }
}
