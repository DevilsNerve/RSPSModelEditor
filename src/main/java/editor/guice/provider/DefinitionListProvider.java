package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.guice.DefinitionList;

public class DefinitionListProvider<T> implements Provider<DefinitionList<T>> {
   @Inject
   private DefinitionList<T> definitionList;

   public DefinitionList<T> get() {
      return this.definitionList;
   }
}
