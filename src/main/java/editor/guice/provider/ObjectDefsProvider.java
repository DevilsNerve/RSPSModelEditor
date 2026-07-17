package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.ObjectDefs;

public class ObjectDefsProvider implements Provider<ObjectDefs> {
   private final Cache cache;

   @Inject
   public ObjectDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public ObjectDefs get() {
      return ObjectDefs.load(this.cache);
   }
}
