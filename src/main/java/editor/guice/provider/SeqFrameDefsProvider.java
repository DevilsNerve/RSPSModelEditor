package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.SeqFrameDefs;

public class SeqFrameDefsProvider implements Provider<SeqFrameDefs> {
   private final Cache cache;

   @Inject
   public SeqFrameDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public SeqFrameDefs get() {
      return SeqFrameDefs.load(this.cache);
   }
}
