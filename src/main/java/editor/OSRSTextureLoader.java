package editor;

import com.displee.cache.index.Index;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.ArchiveSector;
import com.displee.cache.index.archive.file.File;
import com.displee.compress.CompressionExtKt;
import editor.loaders.Cache;
import editor.rs.Buffer;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class OSRSTextureLoader {
   private static final List<editor.OSRSTextureDefinition> textures = new ArrayList<>();
   private static final List<editor.OSRSSpriteDefinition> sprites = new ArrayList<>();
   public static final int FLAG_VERTICAL = 1;
   public static final int FLAG_ALPHA = 2;

   public static void load(Cache cache) throws IOException {
      Index texIndex = cache.getIndex(9);
      Archive archive = texIndex.archive(0);

      for (File file : archive.getFiles().values()) {
         editor.OSRSTextureDefinition texture = loadTexture(file.getId(), file.getData());
         textures.add(texture);
      }

      Index index = cache.getIndex(8);

      for (int i = 0; i < index.archives().length; i++) {
         ArchiveSector sector = index.readArchiveSector(i);
         byte[] data = CompressionExtKt.decompress(sector, null);
         editor.OSRSSpriteDefinition def = load(i, data)[0];
         sprites.add(def);
      }

      editor.OSRSSpriteDefinition sprite = sprites.get(textures.get(40).getFileIds()[0]);
      BufferedImage bi = new BufferedImage(sprite.getWidth(), sprite.getHeight(), 1);
      bi.setRGB(0, 0, sprite.getWidth(), sprite.getHeight(), sprite.getPixels(), 0, sprite.getWidth());
      ImageIO.write(bi, "png", new java.io.File("./40.png"));
   }

   public static void main(String[] var0) throws IOException {
      Cache var1 = new Cache();
      load(var1);
   }

   public static int[] loadPixels(int var1) {
      editor.OSRSTextureDefinition var2 = textures.get(var1);
      if (var2 != null) {
         if (var2.pixels != null) {
            return var2.pixels;
         }

         boolean var3 = var2.method2680(0.8, 128, sprites);
         return var2.pixels;
      } else {
         return null;
      }
   }

   public static editor.OSRSSpriteDefinition[] load(int id, byte[] b) {
      editor.InputStream is = new editor.InputStream(b);
      is.setOffset(is.getLength() - 2);
      int spriteCount = is.readUnsignedShort();
      editor.OSRSSpriteDefinition[] sprites = new editor.OSRSSpriteDefinition[spriteCount];
      is.setOffset(is.getLength() - 7 - spriteCount * 8);
      int width = is.readUnsignedShort();
      int height = is.readUnsignedShort();
      int paletteLength = is.readUnsignedByte() + 1;

      for (int i = 0; i < spriteCount; i++) {
         sprites[i] = new editor.OSRSSpriteDefinition();
         sprites[i].setId(id);
         sprites[i].setFrame(i);
         sprites[i].setMaxWidth(width);
         sprites[i].setMaxHeight(height);
      }

      for (int i = 0; i < spriteCount; i++) {
         sprites[i].setOffsetX(is.readUnsignedShort());
      }

      for (int i = 0; i < spriteCount; i++) {
         sprites[i].setOffsetY(is.readUnsignedShort());
      }

      for (int i = 0; i < spriteCount; i++) {
         sprites[i].setWidth(is.readUnsignedShort());
      }

      for (int i = 0; i < spriteCount; i++) {
         sprites[i].setHeight(is.readUnsignedShort());
      }

      is.setOffset(is.getLength() - 7 - spriteCount * 8 - (paletteLength - 1) * 3);
      int[] palette = new int[paletteLength];

      for (int i = 1; i < paletteLength; i++) {
         palette[i] = is.read24BitInt();
         if (palette[i] == 0) {
            palette[i] = 1;
         }
      }

      is.setOffset(0);

      for (int i = 0; i < spriteCount; i++) {
         editor.OSRSSpriteDefinition def = sprites[i];
         int spriteWidth = def.getWidth();
         int spriteHeight = def.getHeight();
         int dimension = spriteWidth * spriteHeight;
         byte[] pixelPaletteIndicies = new byte[dimension];
         byte[] pixelAlphas = new byte[dimension];
         def.pixelIdx = pixelPaletteIndicies;
         def.palette = palette;
         int flags = is.readUnsignedByte();
         if ((flags & 1) == 0) {
            for (int j = 0; j < dimension; j++) {
               pixelPaletteIndicies[j] = is.readByte();
            }
         } else {
            for (int j = 0; j < spriteWidth; j++) {
               for (int k = 0; k < spriteHeight; k++) {
                  pixelPaletteIndicies[spriteWidth * k + j] = is.readByte();
               }
            }
         }

         if ((flags & 2) == 0) {
            for (int j = 0; j < dimension; j++) {
               int index = pixelPaletteIndicies[j];
               if (index != 0) {
                  pixelAlphas[j] = -1;
               }
            }
         } else if ((flags & 1) == 0) {
            for (int j = 0; j < dimension; j++) {
               pixelAlphas[j] = is.readByte();
            }
         } else {
            for (int j = 0; j < spriteWidth; j++) {
               for (int k = 0; k < spriteHeight; k++) {
                  pixelAlphas[spriteWidth * k + j] = is.readByte();
               }
            }
         }

         int[] pixels = new int[dimension];

         for (int j = 0; j < dimension; j++) {
            int index = pixelPaletteIndicies[j] & 255;
            pixels[j] = palette[index] | pixelAlphas[j] << 24;
         }

         def.setPixels(pixels);
      }

      return sprites;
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
}
