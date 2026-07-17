package editor.guice;

public class DefinitionList<T> {
   T[] definitions;

   public DefinitionList(T[] definitions) {
      this.definitions = definitions;
   }
}
