package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.loaders.Loader;

public class DefinitionLoaderProvider<T> implements Provider<Loader<T>> {
   @Inject
   private Loader<T> loader;

   public Loader<T> get() {
      return this.loader;
   }
}
