package editor.controllers;

import editor.loaders.Cache;
import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class StartWindowController implements Initializable {
   private static final String LAST_CACHE_PATH_KEY = "lastCachePath";
   private static final Preferences PREFERENCES = Preferences.userNodeForPackage(StartWindowController.class);
   @FXML
   private TextField cachePathField;
   @FXML
   private Button loadCacheButton;
   @FXML
   private Button browseCacheButton;

   public void initialize(URL location, ResourceBundle resources) {
      String rememberedPath = PREFERENCES.get(LAST_CACHE_PATH_KEY, "");
      if (!rememberedPath.isBlank() && new File(rememberedPath).isDirectory()) {
         this.cachePathField.setText(rememberedPath);
      }

      this.loadCacheButton.setOnAction(x -> this.loadEnteredCacheOrBrowse());
      this.browseCacheButton.setOnAction(x -> this.browseForCache());
      this.cachePathField.setOnAction(x -> this.loadEnteredCacheOrBrowse());
   }

   private void loadEnteredCacheOrBrowse() {
      String enteredPath = this.cachePathField.getText() == null ? "" : this.cachePathField.getText().trim();
      File directory = new File(enteredPath);
      if (directory.isDirectory()) {
         this.loadCache(directory);
      } else {
         this.browseForCache();
      }
   }

   private void browseForCache() {
      DirectoryChooser directoryChooser = new DirectoryChooser();
      directoryChooser.setTitle("Choose cache directory");
      String enteredPath = this.cachePathField.getText() == null ? "" : this.cachePathField.getText().trim();
      File currentDirectory = new File(enteredPath);
      if (currentDirectory.isDirectory()) {
         directoryChooser.setInitialDirectory(currentDirectory);
      }

      File selectedDirectory = directoryChooser.showDialog(editor.StartWindowApplication.primaryStage);
      if (selectedDirectory != null) {
         this.loadCache(selectedDirectory);
      }
   }

   private void loadCache(File directory) {
      String path = directory.getAbsolutePath();
      this.cachePathField.setText(path);
      rememberCachePath(path);

      Cache.cachePath = path;
      this.loadCacheButton.setDisable(true);
      this.browseCacheButton.setDisable(true);
      editor.StartWindowApplication.primaryStage.hide();
      Platform.runLater(() -> new editor.ModelApplication().start(new Stage()));
   }

   public static void rememberCachePath(String path) {
      PREFERENCES.put(LAST_CACHE_PATH_KEY, path);

      try {
         PREFERENCES.flush();
      } catch (BackingStoreException error) {
         System.err.println("Could not persist the last cache path: " + error.getMessage());
      }
   }
}
