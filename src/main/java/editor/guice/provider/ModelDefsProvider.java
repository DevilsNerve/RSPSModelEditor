package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.ModelDefs;

public class ModelDefsProvider implements Provider<ModelDefs> {
   private final Cache cache;

   @Inject
   public ModelDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public ModelDefs get() {
      return editor.ModelApplication.loadRaw ? ModelDefs.loadRaw(this.cache) : ModelDefs.load(this.cache);
   }
}
