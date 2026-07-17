package editor.model.definition;

import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.loaders.Cache;
import editor.loaders.ItemDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.ItemDefinitionDecoder317;
import editor.loaders.codec.decode.impl.ItemDefinitionDecoderOSRS;
import editor.rs.Buffer;
import java.util.Objects;
import java.util.Map.Entry;

public class ItemDefs {
   private final ItemDefinition[] definitions;

   public static ItemDefs load(Cache cache) {
      return cache.isOsrs() ? loadOSRS(cache) : load317(cache);
   }

   private static ItemDefs load317(Cache cache) {
      Archive archive = cache.getArchive(0, 2);
      Objects.requireNonNull(archive, "Archive cannot be null");
      File dataFile = archive.file("obj.dat");
      File indexFile = archive.file("obj.idx");
      Buffer dataBuffer = new Buffer(Objects.requireNonNull(dataFile, "Data file cannot be null").getData());
      Buffer indexBuffer = new Buffer(Objects.requireNonNull(indexFile, "Index file cannot be null").getData());
      int count = indexBuffer.getUnsignedShort();
      int[] offsets = new int[count];
      int[] lengths = new int[count];
      int position = 2;

      for (int id = 0; id < count; id++) {
         offsets[id] = position;
         lengths[id] = indexBuffer.getUnsignedShort();
         position += lengths[id];
      }

      Decoder<ItemDefinition> decoder = new ItemDefinitionDecoder317();
      ItemDefinition[] definitions = new ItemDefinition[count];

      for (int id = 0; id < count; id++) {
         if (lengths[id] == 0) {
            continue;
         }

         ItemDefinition definition = new ItemDefinition();
         definition.setId(id);
         dataBuffer.setPosition(offsets[id]);
         decoder.decode(dataBuffer, definition);
         int expectedEnd = offsets[id] + lengths[id];
         if (dataBuffer.pos != expectedEnd) {
            throw new IllegalStateException("Item " + id + " ended at " + dataBuffer.pos + " instead of " + expectedEnd);
         }
         definitions[id] = definition;
      }

      return new ItemDefs(definitions);
   }

   private static ItemDefs loadOSRS(Cache cache) {
      Archive archive = cache.getArchive(2, 10);
      Objects.requireNonNull(archive, "Archive cannot be null");
      System.out.println(archive.getFiles().size());
      Decoder<ItemDefinition> decoder = new ItemDefinitionDecoderOSRS();
      int totalItems = archive.getFiles().size();
      ItemDefinition[] definitions = new ItemDefinition[totalItems];
      int idx = 0;

      for (Entry<Integer, File> entry : archive.getFiles().entrySet()) {
         int id = entry.getKey();
         File file = entry.getValue();
         Buffer dataBuffer = new Buffer(Objects.requireNonNull(file, "Data file cannot be null").getData());
         ItemDefinition itemDefinition = new ItemDefinition();
         itemDefinition.setId(id);
         decoder.decode(dataBuffer, itemDefinition);
         definitions[idx++] = itemDefinition;
      }

      System.out.println("4151 = " + definitions[4151].getName());
      System.out.println("6570 = " + definitions[6570].getName());
      return new ItemDefs(definitions);
   }

   public ItemDefinition[] getDefinitions() {
      return this.definitions;
   }

   public ItemDefs(ItemDefinition[] definitions) {
      this.definitions = definitions;
   }
}
