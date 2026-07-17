package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.SpriteDefs;
import editor.model.definition.TextureDefs;

public class TextureDefsProvider implements Provider<TextureDefs> {
   private final Cache cache;
   private final SpriteDefs spriteDefs;

   @Inject
   public TextureDefsProvider(Cache cache, SpriteDefs spriteDefs) {
      this.cache = cache;
      this.spriteDefs = spriteDefs;
   }

   public TextureDefs get() {
      return TextureDefs.load(this.cache, this.spriteDefs);
   }
}
