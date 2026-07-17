package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.SeqDefs;

public class SeqDefsProvider implements Provider<SeqDefs> {
   private final Cache cache;

   @Inject
   public SeqDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public SeqDefs get() {
      return SeqDefs.load(this.cache);
   }
}
