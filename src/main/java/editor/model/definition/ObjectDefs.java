package editor.model.definition;

import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.loaders.Cache;
import editor.loaders.ObjectDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.ObjectDefinitionDecoder;
import editor.loaders.codec.decode.impl.ObjectDefinitionDecoderOSRS;
import editor.rs.Buffer;
import java.util.Objects;
import java.util.Map.Entry;

public class ObjectDefs {
   private final ObjectDefinition[] definitions;

   public ObjectDefinition[] getDefinitions() {
      return this.definitions;
   }

   public static ObjectDefs load(Cache cache) {
      return cache.isOsrs() ? loadOSRS(cache) : load317(cache);
   }

   private static ObjectDefs load317(Cache cache) {
      Archive archive = cache.getArchive(0, 2);
      Objects.requireNonNull(archive, "Archive cannot be null");
      File dataFile = archive.file("loc.dat");
      File indexFile = archive.file("loc.idx");
      Buffer dataBuffer = new Buffer(Objects.requireNonNull(dataFile, "Data file cannot be null").getData());
      Buffer indexBuffer = new Buffer(Objects.requireNonNull(indexFile, "Index file cannot be null").getData());
      int pos = 2;
      int totalObjects = indexBuffer.getUnsignedShort();
      ObjectDefinition[] definitions = new ObjectDefinition[totalObjects];
      int[] offsets = new int[totalObjects];

      for (int id = 0; id < totalObjects; id++) {
         offsets[id] = pos;
         pos += indexBuffer.getUnsignedShort();
      }

      Decoder<ObjectDefinition> decoder = new ObjectDefinitionDecoder();

      for (int id = 0; id < totalObjects; id++) {
         ObjectDefinition objectDefinition = new ObjectDefinition();
         objectDefinition.setId(id);
         int offset = offsets[id];
         dataBuffer.setPosition(offset);
         decoder.decode(dataBuffer, objectDefinition);
         definitions[id] = objectDefinition;
      }

      System.out.println("317 Object id 100: " + definitions[100].getName());
      return new ObjectDefs(definitions);
   }

   private static ObjectDefs loadOSRS(Cache cache) {
      Archive archive = cache.getArchive(2, 6);
      Objects.requireNonNull(archive, "Archive cannot be null");
      Decoder<ObjectDefinition> decoder = new ObjectDefinitionDecoderOSRS();
      int totalItems = archive.getFiles().size();
      ObjectDefinition[] definitions = new ObjectDefinition[totalItems];
      int index = 0;

      for (Entry<Integer, File> entry : archive.getFiles().entrySet()) {
         int id = entry.getKey();
         File file = entry.getValue();
         Buffer dataBuffer = new Buffer(Objects.requireNonNull(file, "Data file cannot be null").getData());
         ObjectDefinition objectDefinition = new ObjectDefinition();
         objectDefinition.setId(id);
         decoder.decode(dataBuffer, objectDefinition);
         definitions[index++] = objectDefinition;
      }

      System.out.println("OSRS Object id 100: " + definitions[100].getName());
      return new ObjectDefs(definitions);
   }

   public ObjectDefs(ObjectDefinition[] definitions) {
      this.definitions = definitions;
   }
}
