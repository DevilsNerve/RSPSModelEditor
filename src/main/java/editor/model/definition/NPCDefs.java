package editor.model.definition;

import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.loaders.Cache;
import editor.loaders.NPCDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.NPCDefinitionDecoder317;
import editor.loaders.codec.decode.impl.NPCDefinitionDecoderOSRS;
import editor.rs.Buffer;
import java.util.Objects;
import java.util.Map.Entry;

public class NPCDefs {
   private final NPCDefinition[] definitions;

   public NPCDefinition[] getDefinitions() {
      return this.definitions;
   }

   public static NPCDefs load(Cache cache) {
      return cache.isOsrs() ? loadOSRS(cache) : load317(cache);
   }

   private static NPCDefs load317(Cache cache) {
      Archive archive = cache.getArchive(0, 2);
      Objects.requireNonNull(archive, "Archive cannot be null");
      File dataFile = archive.file("npc.dat");
      File indexFile = archive.file("npc.idx");
      Buffer dataBuffer = new Buffer(Objects.requireNonNull(dataFile, "Data file cannot be null").getData());
      Buffer indexBuffer = new Buffer(Objects.requireNonNull(indexFile, "Index file cannot be null").getData());
      int pos = 2;
      int totalNPCs = indexBuffer.getUnsignedShort();
      NPCDefinition[] definitions = new NPCDefinition[totalNPCs];
      int[] offsets = new int[totalNPCs];

      for (int id = 0; id < totalNPCs; id++) {
         offsets[id] = pos;
         pos += indexBuffer.getUnsignedShort();
      }

      Decoder<NPCDefinition> decoder = new NPCDefinitionDecoder317();

      for (int id = 0; id < totalNPCs; id++) {
         NPCDefinition npcDefinition = new NPCDefinition();
         npcDefinition.setId(id);
         int offset = offsets[id];
         dataBuffer.setPosition(offset);
         decoder.decode(dataBuffer, npcDefinition);
         definitions[id] = npcDefinition;
      }

      return new NPCDefs(definitions);
   }

   private static NPCDefs loadOSRS(Cache cache) {
      Archive archive = cache.getArchive(2, 9);
      Objects.requireNonNull(archive, "Archive cannot be null");
      Decoder<NPCDefinition> decoder = new NPCDefinitionDecoderOSRS();
      int totalItems = archive.getFiles().size();
      NPCDefinition[] definitions = new NPCDefinition[totalItems];
      int index = 0;

      for (Entry<Integer, File> entry : archive.getFiles().entrySet()) {
         int id = entry.getKey();
         File file = entry.getValue();
         Buffer dataBuffer = new Buffer(Objects.requireNonNull(file, "Data file cannot be null").getData());
         NPCDefinition npcDefinition = new NPCDefinition();
         npcDefinition.setId(id);
         decoder.decode(dataBuffer, npcDefinition);
         definitions[index++] = npcDefinition;
      }

      return new NPCDefs(definitions);
   }

   public NPCDefs(NPCDefinition[] definitions) {
      this.definitions = definitions;
   }
}
