import com.google.inject.Injector;
import editor.ModelApplication;
import editor.controllers.ModelController;
import editor.loaders.Cache;
import java.lang.reflect.Field;
import javafx.application.Application;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

public final class MenuWiringProbe {
    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass one cache directory.");
        }
        Application.launch(ProbeApplication.class, args);
    }

    public static final class ProbeApplication extends Application {
        @Override
        public void start(Stage initialStage) {
            int exitCode = 0;
            try {
                String cachePath = getParameters().getRaw().get(0);
                Cache.cachePath = cachePath;
                initialStage.setOpacity(0.0);
                new ModelApplication().start(initialStage);
                verifyTitle(initialStage, "initial editor");

                Injector firstInjector = ModelApplication.getInjector();
                Cache firstCache = firstInjector.getInstance(Cache.class);
                verifyMenu(firstInjector.getInstance(ModelController.class), "initial editor");

                Stage firstStage = ModelApplication.primaryStage;
                ModelApplication.reloadWithCache(cachePath);

                if (ModelApplication.primaryStage == firstStage) {
                    throw new AssertionError("Cache reload did not replace the editor stage.");
                }
                verifyTitle(ModelApplication.primaryStage, "reloaded editor");
                if (firstStage.isShowing()) {
                    throw new AssertionError("Cache reload left the old editor stage visible.");
                }
                if (!firstCache.getCache().getClosed() || !firstCache.getTempCache().getClosed()) {
                    throw new AssertionError("Cache reload left old cache file handles open.");
                }

                Injector secondInjector = ModelApplication.getInjector();
                verifyMenu(secondInjector.getInstance(ModelController.class), "reloaded editor");
                System.out.println("MENU_PROBE_OK handlers=3 settingsExpanded=true reloadClosedOldCache=true");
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

        private static void verifyMenu(ModelController controller, String label) throws Exception {
            MenuItem load = field(controller, "loadCacheMenuItem", MenuItem.class);
            MenuItem settings = field(controller, "settingsMenuItem", MenuItem.class);
            MenuItem save = field(controller, "saveMenuItem", MenuItem.class);
            if (load.getOnAction() == null || settings.getOnAction() == null || save.getOnAction() == null) {
                throw new AssertionError("One or more File menu actions are missing in the " + label + ".");
            }

            TitledPane preferences = field(controller, "preferencesPane", TitledPane.class);
            preferences.setExpanded(false);
            settings.fire();
            if (!preferences.isExpanded()) {
                throw new AssertionError("Settings did not expand Preferences in the " + label + ".");
            }
        }

        private static void verifyTitle(Stage stage, String label) {
            String expected = "Xyren Model Editor - by DevilsNerve";
            if (!expected.equals(stage.getTitle())) {
                throw new AssertionError("Unexpected title in the " + label + ": " + stage.getTitle());
            }
        }

        private static <T> T field(Object instance, String name, Class<T> type) throws Exception {
            Field field = instance.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return type.cast(field.get(instance));
        }
    }
}
