package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Cache;
import editor.model.definition.ItemDefs;

public class ItemDefsProvider implements Provider<ItemDefs> {
   private final Cache cache;

   @Inject
   public ItemDefsProvider(Cache cache) {
      this.cache = cache;
   }

   public ItemDefs get() {
      return ItemDefs.load(this.cache);
   }
}
