package editor.importer.mqo;

import editor.importer.Importer;
import java.io.IOException;
import java.nio.file.Path;

public class Test {
   public static void main(String[] args) throws IOException {
      Path path = Path.of("./55555.mqo");
      Importer importer = new MqoImporter(path);
      importer.read();
   }
}
