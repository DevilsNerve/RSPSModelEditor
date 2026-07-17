package editor.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import editor.loaders.Definition;
import editor.model.TriangleMaterial;
import editor.model.definition.TextureDefs;
import editor.model.listcell.DefinitionCell;
import editor.model.listcell.MaterialCell;
import editor.model.listcell.MaterialTreeCell;
import editor.model.listcell.TextureCell;
import editor.model.texture.TextureWrapper;
import java.util.Properties;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeView;
import javafx.util.Callback;

public class MainModule extends AbstractModule {
   protected void configure() {
      Properties properties = new Properties();
      Names.bindProperties(this.binder(), properties);
   }

   @Provides
   @Named("textureCellFactory")
   public Callback<ListView<TextureWrapper>, ListCell<TextureWrapper>> provideTextureCellFactory() {
      return params -> new TextureCell();
   }

   @Provides
   @Named("materialCellFactory")
   public Callback<ListView<TriangleMaterial>, ListCell<TriangleMaterial>> provideMaterialCellFactory(TextureDefs textureDefs) {
      return params -> new MaterialCell(textureDefs);
   }

   @Provides
   @Named("materialTreeCellFactory")
   public Callback<TreeView<TriangleMaterial>, TreeCell<TriangleMaterial>> provideMaterialTreeCellFactory(TextureDefs textureDefs) {
      return params -> new MaterialTreeCell(textureDefs);
   }

   @Provides
   @Named("definitionCellFactory")
   public Callback<ListView<Definition>, ListCell<Definition>> provideDefinitionCellFactory() {
      return params -> new DefinitionCell();
   }
}
