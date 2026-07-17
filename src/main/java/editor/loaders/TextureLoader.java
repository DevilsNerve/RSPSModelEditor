package editor.loaders;

import editor.model.texture.TextureWrapper;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.Image;

public class TextureLoader {
   private static List<TextureWrapper> loadedTextures = new ArrayList<>();

   public static List<TextureWrapper> getLoadedTextures() {
      return loadedTextures;
   }

   public static void loadTexturesRaw() {
      Path path = null;

      try {
         path = Path.of(TextureLoader.class.getResource("/textures").toURI());
      } catch (URISyntaxException e) {
         e.printStackTrace();
      }

      System.out.println(path.toAbsolutePath());

      try {
         Files.walk(path).filter(x$0 -> Files.isRegularFile(x$0)).forEach(file -> {
            String fileName = file.getFileName().toString();
            Image image = new Image("file:" + file.toAbsolutePath());
            int id = Integer.parseInt(fileName.substring(0, fileName.indexOf(".")));
            loadedTextures.add(new TextureWrapper(id, image));
         });
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
