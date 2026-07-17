package editor;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Module;
import editor.controllers.ModelController;
import editor.guice.DefinitionLoaderModule;
import editor.guice.MainModule;
import editor.loaders.Cache;
import editor.model.definition.ModelDefs;
import editor.scenes.MainStage;
import editor.scenes.StageManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ModelApplication extends Application {
   @Inject
   private StageManager stageManager;
   @Inject
   private MainStage mainStage;
   private static Injector injector;
   public static boolean loadRaw = false;
   public static Stage primaryStage;

   public void start(Stage var1) {
      ModelDefs.rawFolderLocation = "models1";
      injector = Guice.createInjector(new Module[]{new MainModule(), new DefinitionLoaderModule()});
      injector.injectMembers(this);
      setUserAgentStylesheet("MODENA");
      this.mainStage.init();
      Scene var2 = new Scene(this.mainStage);
      var1.setOnCloseRequest(event -> {
         Platform.exit();
         System.exit(0);
      });
      var1.iconifiedProperty().addListener((observable, oldValue, newValue) -> this.stageManager.onIconified(newValue));
      var1.setScene(var2);
      var1.setTitle("Xyren Model Editor - by DevilsNerve");
      var1.show();
      primaryStage = var1;
   }

   public static Injector getInjector() {
      return injector;
   }

   public static void setInjector(Injector injector) {
      editor.ModelApplication.injector = injector;
   }

   public static void reloadWithCache(String path) {
      if (path == null || path.isBlank()) {
         throw new IllegalArgumentException("The cache path cannot be empty.");
      }

      Injector previousInjector = injector;
      Stage previousStage = primaryStage;
      String previousCachePath = Cache.cachePath;
      Stage replacementStage = new Stage();

      try {
         Cache.cachePath = path;
         new ModelApplication().start(replacementStage);
      } catch (RuntimeException | Error error) {
         Injector failedInjector = injector;
         replacementStage.hide();
         disposeInjector(failedInjector, previousInjector);
         injector = previousInjector;
         primaryStage = previousStage;
         Cache.cachePath = previousCachePath;
         if (previousStage != null) {
            previousStage.show();
         }
         throw error;
      }

      if (previousStage != null) {
         previousStage.hide();
      }
      disposeInjector(previousInjector, injector);
   }

   private static void disposeInjector(Injector target, Injector injectorToKeep) {
      if (target == null || target == injectorToKeep) {
         return;
      }

      try {
         target.getInstance(StageManager.class).hideAll();
      } catch (RuntimeException error) {
         System.err.println("Could not hide an old editor window: " + error.getMessage());
      }

      try {
         target.getInstance(ModelController.class).dispose();
      } catch (RuntimeException error) {
         System.err.println("Could not clean up the old model scene: " + error.getMessage());
      }

      try {
         target.getInstance(Cache.class).close();
      } catch (RuntimeException error) {
         System.err.println("Could not close the old cache cleanly: " + error.getMessage());
      }
   }
}
