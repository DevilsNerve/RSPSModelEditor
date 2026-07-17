package editor.loaders;

import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.guice.DefinitionList;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.ObjectDefinitionDecoder;
import editor.rs.Buffer;
import java.util.Objects;

public class ObjectDefinitionLoader implements Loader<ObjectDefinition> {
   private ObjectDefinition[] definitions;

   public ObjectDefinition[] getDefinitions() {
      return this.definitions;
   }

   @Override
   public DefinitionList<ObjectDefinition> load(Cache cache) {
      Archive archive = cache.getArchive(0, 2);
      Objects.requireNonNull(archive, "Archive cannot be null");
      File dataFile = archive.file("loc.dat");
      File indexFile = archive.file("loc.idx");
      Buffer dataBuffer = new Buffer(Objects.requireNonNull(dataFile, "Data file cannot be null").getData());
      Buffer indexBuffer = new Buffer(Objects.requireNonNull(indexFile, "Index file cannot be null").getData());
      int pos = 2;
      int totalObjects = indexBuffer.getUnsignedShort();
      this.definitions = new ObjectDefinition[totalObjects];
      int[] offsets = new int[totalObjects];

      for (int id = 0; id < totalObjects; id++) {
         offsets[id] = pos;
         pos += indexBuffer.getUnsignedShort();
      }

      Decoder<ObjectDefinition> decoder = new ObjectDefinitionDecoder();

      for (int id = 0; id < totalObjects; id++) {
         ObjectDefinition objetDefinition = new ObjectDefinition();
         objetDefinition.setId(id);
         int offset = offsets[id];
         dataBuffer.setPosition(offset);
         decoder.decode(dataBuffer, objetDefinition);
         this.definitions[id] = objetDefinition;
      }

      return new DefinitionList<>(this.definitions);
   }
}
