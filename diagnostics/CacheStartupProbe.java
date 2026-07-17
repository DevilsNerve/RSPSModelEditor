import editor.ModelApplication;
import editor.loaders.Cache;
import javafx.application.Application;
import javafx.stage.Stage;

public final class CacheStartupProbe {
    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass one cache directory.");
        }
        Application.launch(ProbeApplication.class, args);
    }

    public static final class ProbeApplication extends Application {
        @Override
        public void start(Stage stage) {
            String cachePath = getParameters().getRaw().get(0);
            Cache.cachePath = cachePath;
            new ModelApplication().start(stage);
        }
    }
}
