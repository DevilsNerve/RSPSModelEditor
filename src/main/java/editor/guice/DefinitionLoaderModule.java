package editor.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import editor.guice.provider.ItemDefsProvider;
import editor.guice.provider.ModelDefsProvider;
import editor.guice.provider.NPCDefsProvider;
import editor.guice.provider.ObjectDefsProvider;
import editor.guice.provider.SeqDefsProvider;
import editor.guice.provider.SeqFrameDefsProvider;
import editor.guice.provider.SpriteDefsProvider;
import editor.guice.provider.TextureDefsProvider;
import editor.model.definition.ItemDefs;
import editor.model.definition.ModelDefs;
import editor.model.definition.NPCDefs;
import editor.model.definition.ObjectDefs;
import editor.model.definition.SeqDefs;
import editor.model.definition.SeqFrameDefs;
import editor.model.definition.SpriteDefs;
import editor.model.definition.TextureDefs;

public class DefinitionLoaderModule extends AbstractModule {
   protected void configure() {
      this.bind(ItemDefs.class).toProvider(ItemDefsProvider.class).in(Singleton.class);
      this.bind(NPCDefs.class).toProvider(NPCDefsProvider.class).in(Singleton.class);
      this.bind(TextureDefs.class).toProvider(TextureDefsProvider.class).in(Singleton.class);
      this.bind(ModelDefs.class).toProvider(ModelDefsProvider.class).in(Singleton.class);
      this.bind(ObjectDefs.class).toProvider(ObjectDefsProvider.class).in(Singleton.class);
      this.bind(SeqDefs.class).toProvider(SeqDefsProvider.class).in(Singleton.class);
      this.bind(SeqFrameDefs.class).toProvider(SeqFrameDefsProvider.class).in(Singleton.class);
      this.bind(SpriteDefs.class).toProvider(SpriteDefsProvider.class).in(Singleton.class);
   }
}
