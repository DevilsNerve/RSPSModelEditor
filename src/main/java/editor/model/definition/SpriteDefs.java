package editor.model.definition;

import com.displee.cache.index.Index;
import com.displee.cache.index.archive.ArchiveSector;
import com.displee.compress.CompressionExtKt;
import editor.loaders.Cache;
import editor.model.texture.RSTexture;

public class SpriteDefs {
   private final RSTexture[] definitions;

   public static SpriteDefs load(Cache cache) {
      return cache.isOsrs() ? loadOSRS(cache) : new SpriteDefs(new RSTexture[0]);
   }

   private static SpriteDefs loadOSRS(Cache cache) {
      Index index = cache.getIndex(8);
      int count = index.archives().length;
      RSTexture[] definitions = new RSTexture[count];

      for (int i = 0; i < count; i++) {
         ArchiveSector sector = index.readArchiveSector(i);
         byte[] data = CompressionExtKt.decompress(sector, null);
         RSTexture def = RSTexture.decodeOSRS(sector.getId(), data);
         definitions[i] = def;
      }

      return new SpriteDefs(definitions);
   }

   public RSTexture[] getDefinitions() {
      return this.definitions;
   }

   public SpriteDefs(RSTexture[] definitions) {
      this.definitions = definitions;
   }
}
