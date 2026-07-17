package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.NPCDefs;

public class NPCDefsProvider implements Provider<NPCDefs> {
   private final Cache cache;

   @Inject
   public NPCDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public NPCDefs get() {
      return NPCDefs.load(this.cache);
   }
}
