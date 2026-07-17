package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.SpriteDefs;

public class SpriteDefsProvider implements Provider<SpriteDefs> {
   private final Cache cache;

   @Inject
   public SpriteDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public SpriteDefs get() {
      return SpriteDefs.load(this.cache);
   }
}
