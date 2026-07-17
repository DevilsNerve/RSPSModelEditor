package editor.loaders;

import editor.rs.Model;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ModelLoader {
   private static final Map<Integer, Model> loadedModels = new HashMap<>();
   private static final String RAW_FOLDER_LOCATION = "models";

   public static Set<Integer> getModelIds() {
      return loadedModels.keySet();
   }

   public static Model loadRawModel(int id) {
      return loadedModels.compute(id, (k, v) -> v == null ? load(id) : v);
   }

   private static Model load(int id) {
      Path path = Path.of("models/" + id + ".dat");
      byte[] data = null;

      try {
         data = Files.readAllBytes(path);
      } catch (IOException e) {
         e.printStackTrace();
      }

      return Model.decode(data, id);
   }

   public static void initRawModels() {
      Path path = Path.of("models");

      try {
         Files.walk(path).filter(x$0 -> Files.isRegularFile(x$0)).forEach(file -> {
            String fileName = file.getFileName().toString();
            int id = Integer.parseInt(fileName.substring(0, fileName.indexOf(".")));
            loadedModels.put(id, null);
         });
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
