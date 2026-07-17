package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.ConfigDefs;

public class ConfigDefsProvider implements Provider<ConfigDefs> {
   private final Cache cache;

   @Inject
   public ConfigDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public ConfigDefs get() {
      return ConfigDefs.load(this.cache);
   }
}
