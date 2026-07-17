package editor.model.definition;

import com.displee.cache.index.Index;
import com.displee.cache.index.archive.ArchiveSector;
import com.displee.compress.CompressionExtKt;
import editor.loaders.Cache;
import editor.rs.Model;
import editor.util.CompressionUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ModelDefs {
   private final Map<Integer, Model> definitions;
   private static Cache cache;
   private static Index modelIndex;
   private static final String RAW_FOLDER_LOCATION = "models1";
   public static String rawFolderLocation;

   public Map<Integer, Model> getDefinitions() {
      return this.definitions;
   }

   public static ModelDefs load(Cache cache) {
      Map<Integer, Model> loadedModels = new HashMap<>();
      ModelDefs.cache = cache;
      int index = cache.isOsrs() ? 7 : 1;
      modelIndex = cache.getIndex(index);
      int len = modelIndex.archives().length;

      for (int i = 0; i < len; i++) {
         loadedModels.put(i, null);
      }

      return new ModelDefs(loadedModels);
   }

   public static ModelDefs loadRaw(Cache cache) {
      ModelDefs.cache = cache;
      int index = cache.isOsrs() ? 7 : 1;
      modelIndex = cache.getIndex(index);
      Path path = Path.of(rawFolderLocation);
      Map<Integer, Model> loadedModels = new HashMap<>();

      try {
         Files.walk(path).filter(x$0 -> Files.isRegularFile(x$0)).forEach(file -> {
            String fileName = file.getFileName().toString();
            int id = Integer.parseInt(fileName.substring(0, fileName.indexOf(".")));
            loadedModels.put(id, null);
         });
      } catch (IOException e) {
         e.printStackTrace();
      }

      return new ModelDefs(loadedModels);
   }

   public Model loadModel(int id) {
      return this.definitions.compute(id, (k, v) -> v == null ? this.load(id) : v);
   }

   public Model loadRawModel(String location) {
      try {
         byte[] data = Files.readAllBytes(Path.of(location));
         return Model.decode(data, -1);
      } catch (IOException $ex) {
         throw $ex;
      }
   }

   private Model loadRaw(int id) {
      Path path = Path.of(rawFolderLocation + "/" + id + ".dat");
      byte[] data = null;

      try {
         data = Files.readAllBytes(path);
      } catch (IOException e) {
         e.printStackTrace();
      }

      return data == null ? new Model() : Model.decode(data, id);
   }

   private Model load(int id) {
      return cache.isOsrs() ? this.loadOSRS(id) : this.load317(id);
   }

   private Model load317(int id) {
      try {
         ArchiveSector modelFile = modelIndex.readArchiveSector(id);
         if (modelFile != null) {
            byte[] data = modelFile.getData();
            if (CompressionUtils.isGZipped(new ByteArrayInputStream(data))) {
               data = CompressionUtils.degzip(ByteBuffer.wrap(data));
            }

            return Model.decode(data, id);
         } else {
            return null;
         }
      } catch (IOException $ex) {
         throw $ex;
      }
   }

   private Model loadOSRS(int id) {
      ArchiveSector modelFile = modelIndex.readArchiveSector(id);
      if (modelFile != null) {
         byte[] data = CompressionExtKt.decompress(modelFile, null);

         try {
            return Model.decode(data, id);
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      return null;
   }

   public ModelDefs(Map<Integer, Model> definitions) {
      this.definitions = definitions;
   }
}
