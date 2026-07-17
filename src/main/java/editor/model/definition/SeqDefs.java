package editor.model.definition;

import com.displee.cache.index.Index;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.loaders.Cache;
import editor.loaders.SeqDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.SeqDefinitionDecoder;
import editor.loaders.codec.decode.impl.SeqDefinitionDecoderOSRS;
import editor.rs.Buffer;
import java.util.Objects;

public class SeqDefs {
   private final SeqDefinition[] definitions;

   public static SeqDefs load(Cache cache) {
      return new SeqDefs(new SeqDefinition[0]);
   }

   public static SeqDefs loadOSRS(Cache cache) {
      Index index = cache.getIndex(2);
      Archive archive = index.archive(12);
      int count = archive.getFiles().size();
      SeqDefinition[] definitions = new SeqDefinition[count];
      Decoder<SeqDefinition> decoder = new SeqDefinitionDecoderOSRS();
      int idx = 0;

      for (File file : archive.getFiles().values()) {
         SeqDefinition seqDefinition = new SeqDefinition();
         Buffer dataBuffer = new Buffer(Objects.requireNonNull(file, "Data file cannot be null").getData());
         decoder.decode(dataBuffer, seqDefinition);
         definitions[idx++] = seqDefinition;
      }

      System.out.println("Loaded " + definitions.length + " definitions");
      return new SeqDefs(definitions);
   }

   public static SeqDefs load317(Cache cache) {
      Archive archive = cache.isOsrs() ? cache.getArchiveTemp(0, 2) : cache.getArchive(0, 2);
      Objects.requireNonNull(archive, "Archive cannot be null");
      File dataFile = archive.file("seq.dat");
      Buffer dataBuffer = new Buffer(Objects.requireNonNull(dataFile, "Data file cannot be null").getData());
      int count = dataBuffer.getUnsignedShort();
      SeqDefinition[] definitions = new SeqDefinition[count];
      Decoder<SeqDefinition> decoder = new SeqDefinitionDecoder();

      for (int i = 0; i < count; i++) {
         SeqDefinition seqDefinition = new SeqDefinition();
         decoder.decode(dataBuffer, seqDefinition);
         definitions[i] = seqDefinition;
      }

      return new SeqDefs(definitions);
   }

   public SeqDefinition[] getDefinitions() {
      return this.definitions;
   }

   public SeqDefs(SeqDefinition[] definitions) {
      this.definitions = definitions;
   }
}
