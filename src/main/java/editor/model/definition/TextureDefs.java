package editor.model.definition;

import com.displee.cache.index.Index;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.loaders.Cache;
import editor.model.texture.RSTexture;
import editor.model.texture.TextureWrapper;
import editor.rs.Buffer;
import editor.util.HashUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.embed.swing.SwingFXUtils;

public class TextureDefs {
   private final List<TextureWrapper> definitions;

   public static TextureDefs load(Cache cache, SpriteDefs spriteDefs) {
      return cache.isOsrs() ? loadOSRS(cache, spriteDefs) : load317(cache);
   }

   private static TextureDefs load317(Cache var0) {
      int var1 = HashUtils.hashName("index.dat");
      int var2 = 0;
      Archive var3 = var0.getArchive(0, 6);
      int var4 = var3.files().length - 1;
      ArrayList var5 = new ArrayList();

      while (var4 > 1) {
         for (File var9 : var3.files()) {
            if (var9.getHashName() != var1) {
               int var10 = HashUtils.hashName(var2 + ".dat");
               if (var9.getHashName() == var10) {
                  try {
                     RSTexture var11 = RSTexture.decode(var3, var9.getId(), 0, false);
                     assert var11 != null;
                     var5.add(new TextureWrapper(var2, SwingFXUtils.toFXImage(var11.toBufferedImage(), null)));
                     var4--;
                  } catch (IOException var12) {
                     var12.printStackTrace();
                  }
               }
            }
         }

         var2++;
      }

      return new TextureDefs(var5);
   }

   private static TextureDefs loadOSRS(Cache cache, SpriteDefs spriteDefs) {
      Index texIndex = cache.getIndex(9);
      Archive archive = texIndex.archive(0);
      List<TextureWrapper> loadedTextures = new ArrayList<>();

      for (File file : archive.getFiles().values()) {
         editor.OSRSTextureDefinition def = loadTexture(file.getId(), file.getData());
         RSTexture texture = spriteDefs.getDefinitions()[def.getFileIds()[0]];
         loadedTextures.add(new TextureWrapper(file.getId(), SwingFXUtils.toFXImage(texture.toBufferedImage(), null)));
      }

      return new TextureDefs(loadedTextures);
   }

   public static editor.OSRSTextureDefinition loadTexture(int id, byte[] b) {
      editor.OSRSTextureDefinition def = new editor.OSRSTextureDefinition();
      Buffer is = new Buffer(b);
      def.field1777 = is.getUnsignedShort();
      def.field1778 = is.getUnsignedByte() != 0;
      def.setId(id);
      int count = is.getUnsignedByte();
      int[] files = new int[count];

      for (int i = 0; i < count; i++) {
         files[i] = is.getUnsignedShort();
      }

      def.setFileIds(files);
      if (count > 1) {
         def.field1780 = new int[count - 1];

         for (int var3 = 0; var3 < count - 1; var3++) {
            def.field1780[var3] = is.getUnsignedByte();
         }
      }

      if (count > 1) {
         def.field1781 = new int[count - 1];

         for (int var3 = 0; var3 < count - 1; var3++) {
            def.field1781[var3] = is.getUnsignedByte();
         }
      }

      def.field1786 = new int[count];

      for (int var3 = 0; var3 < count; var3++) {
         def.field1786[var3] = is.getInt();
      }

      def.field1783 = is.getUnsignedByte();
      def.field1782 = is.getUnsignedByte();
      return def;
   }

   public List<TextureWrapper> getDefinitions() {
      return this.definitions;
   }

   public TextureDefs(List<TextureWrapper> definitions) {
      this.definitions = definitions;
   }
}
