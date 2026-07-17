package editor.loaders;

import editor.guice.DefinitionList;

public interface Loader<T> {
   DefinitionList<T> load(Cache var1);

   default void load(String path) {
   }
}
