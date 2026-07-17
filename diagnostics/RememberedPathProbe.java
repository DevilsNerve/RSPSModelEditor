import editor.controllers.StartWindowController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.lang.reflect.Field;
import java.util.prefs.Preferences;

public final class RememberedPathProbe {
    public static void main(String[] args) throws Exception {
        if (args.length == 1 && !"--read-only".equals(args[0])) {
            Preferences preferences = Preferences.userNodeForPackage(StartWindowController.class);
            preferences.put("lastCachePath", args[0]);
            preferences.flush();
        }
        Application.launch(ProbeApplication.class, args);
    }

    public static final class ProbeApplication extends Application {
        @Override
        public void start(Stage stage) throws Exception {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/startwindow.fxml"));
            loader.load();
            StartWindowController controller = loader.getController();
            TextField pathField = (TextField)getField(controller, "cachePathField");
            Button browseButton = (Button)getField(controller, "browseCacheButton");
            System.out.println("rememberedPath=" + pathField.getText());
            System.out.println("browseButton=" + browseButton.getText());
            Platform.exit();
        }

        private static Object getField(Object target, String name) throws Exception {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        }
    }
}
