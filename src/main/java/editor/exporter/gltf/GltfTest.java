package editor.exporter.gltf;

import de.javagl.jgltf.model.GltfModel;
import de.javagl.jgltf.model.io.GltfModelReader;
import de.javagl.jgltf.model.io.GltfModelWriter;
import java.io.IOException;
import java.nio.file.Path;

public class GltfTest {
   public static void main(String[] args) throws IOException {
      Path path = Path.of("./vetiongltf123.gltf");
      GltfModelReader reader = new GltfModelReader();
      GltfModel gltfModel = reader.read(path.toUri());
      new GltfModelWriter().writeEmbedded(gltfModel, Path.of("./vetiongltf987.gltf").toFile());
   }
}
