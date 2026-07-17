import com.google.inject.Injector;
import editor.ModelApplication;
import editor.controllers.ModelController;
import editor.loaders.Cache;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

public final class MenuSaveProbe {
    private static final int TEST_MODEL_ID = 70000;

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass one disposable cache directory.");
        }
        Application.launch(ProbeApplication.class, args);
    }

    public static final class ProbeApplication extends Application {
        @Override
        public void start(Stage stage) {
            int exitCode = 0;
            try {
                Cache.cachePath = getParameters().getRaw().get(0);
                stage.setOpacity(0.0);
                new ModelApplication().start(stage);

                Injector injector = ModelApplication.getInjector();
                ModelController controller = injector.getInstance(ModelController.class);
                TextField idField = field(controller, "newIdField", TextField.class);
                MenuItem save = field(controller, "saveMenuItem", MenuItem.class);
                idField.setText(String.valueOf(TEST_MODEL_ID));

                PauseTransition closeAlert = new PauseTransition(Duration.millis(300.0));
                closeAlert.setOnFinished(event -> new ArrayList<>(Window.getWindows()).stream()
                    .filter(window -> window != ModelApplication.primaryStage)
                    .forEach(Window::hide));
                closeAlert.play();
                save.fire();

                byte[] stored = injector.getInstance(Cache.class).getCache().data(1, TEST_MODEL_ID);
                File backup = new File("savedmodels", TEST_MODEL_ID + ".dat");
                if (stored == null || stored.length == 0) {
                    throw new AssertionError("Save did not write model " + TEST_MODEL_ID + " to cache index 1.");
                }
                if (!backup.isFile() || backup.length() != stored.length) {
                    throw new AssertionError("Save did not create the matching model backup.");
                }

                System.out.println("SAVE_PROBE_OK id=" + TEST_MODEL_ID + " bytes=" + stored.length + " backup=" + backup.getAbsolutePath());
            } catch (Throwable error) {
                exitCode = 1;
                error.printStackTrace();
            } finally {
                try {
                    Injector injector = ModelApplication.getInjector();
                    if (injector != null) {
                        injector.getInstance(Cache.class).close();
                    }
                    if (ModelApplication.primaryStage != null) {
                        ModelApplication.primaryStage.hide();
                    }
                } catch (Throwable cleanupError) {
                    cleanupError.printStackTrace();
                    exitCode = 1;
                }
                System.exit(exitCode);
            }
        }

        private static <T> T field(Object instance, String name, Class<T> type) throws Exception {
            Field field = instance.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return type.cast(field.get(instance));
        }
    }
}
