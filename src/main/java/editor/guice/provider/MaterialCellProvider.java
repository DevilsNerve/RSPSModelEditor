package editor.guice.provider;

import com.google.inject.Inject;
import com.google.inject.Provider;
import editor.model.definition.TextureDefs;
import editor.model.listcell.MaterialCell;

public class MaterialCellProvider implements Provider<MaterialCell> {
   private final TextureDefs textureDefs;

   @Inject
   public MaterialCellProvider(TextureDefs textureDefs) {
      this.textureDefs = textureDefs;
   }

   public MaterialCell get() {
      return new MaterialCell(this.textureDefs);
   }
}
