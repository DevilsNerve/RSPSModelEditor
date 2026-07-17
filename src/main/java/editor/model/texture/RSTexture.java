package editor.model.texture;

import com.displee.cache.index.archive.Archive;
import editor.util.HashUtils;
import editor.util.buffer.ByteBufferUtils;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Objects;

public final class RSTexture {
   private int width;
   private int height;
   private int offsetX;
   private int offsetY;
   private int resizeWidth;
   private int resizeHeight;
   private int[] pixels;
   private int format;
   private int id;
   private int frame;
   private int[] palette;
   public static final int FLAG_VERTICAL = 1;
   public static final int FLAG_ALPHA = 2;

   public int getId() {
      return this.id;
   }

   public int getFrame() {
      return this.frame;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setFrame(int frame) {
      this.frame = frame;
   }

   public int[] getPalette() {
      return this.palette;
   }

   public RSTexture() {
   }

   public RSTexture(BufferedImage bufferedImage) {
      this.pixels = ((DataBufferInt)bufferedImage.getRaster().getDataBuffer()).getData();
      this.width = bufferedImage.getWidth();
      this.height = bufferedImage.getHeight();
      this.resizeWidth = bufferedImage.getWidth();
      this.resizeHeight = bufferedImage.getHeight();
   }

   public RSTexture(int width, int height) {
      this.pixels = new int[width * height];
      this.width = this.resizeWidth = width;
      this.height = this.resizeHeight = height;
   }

   public RSTexture(int resizeWidth, int resizeHeight, int horizontalOffset, int verticalOffset, int width, int height, int format, int[] pixels) {
      this.resizeWidth = resizeWidth;
      this.resizeHeight = resizeHeight;
      this.offsetX = horizontalOffset;
      this.offsetY = verticalOffset;
      this.width = width;
      this.height = height;
      this.format = format;
      this.pixels = pixels;
   }

   public static RSTexture decode(Archive var0, int var1, int var2, boolean var3) throws IOException {
      ByteBuffer var4 = ByteBuffer.wrap(Objects.requireNonNull(Objects.requireNonNull(var0.file(var1)).getData()));
      ByteBuffer var5 = ByteBuffer.wrap(Objects.requireNonNull(Objects.requireNonNull(var0.file("index.dat")).getData()));
      RSTexture var6 = new RSTexture();
      int var7 = var3 ? var4.getInt() : var4.getShort() & 65535;
      var5.position(var7);
      var6.setResizeWidth(var5.getShort() & 65535);
      var6.setResizeHeight(var5.getShort() & 65535);
      int var8 = var3 ? var5.getShort() & 65535 : var5.get() & 0xFF;
      var6.palette = new int[var8];

      for (int var9 = 0; var9 < var8 - 1; var9++) {
         int var10 = ByteBufferUtils.readU24Int(var5);
         var6.palette[var9 + 1] = var10 == 0 ? 1 : var10;
      }

      for (int var12 = 0; var12 < var2; var12++) {
         if (var5.position() + 7 >= var5.capacity()) {
            return null;
         }

         var5.position(var5.position() + 2);
         var4.position(var4.position() + (var5.getShort() & '\uffff') * (var5.getShort() & '\uffff'));
         var5.position(var5.position() + 1);
      }

      var6.setOffsetX(var5.get() & 255);
      var6.setOffsetY(var5.get() & 255);
      var6.setWidth(var5.getShort() & 65535);
      var6.setHeight(var5.getShort() & 65535);
      var6.setFormat(var5.get() & 255);
      if (var6.getFormat() != 0 && var6.getFormat() != 1) {
         throw new IOException(String.format("Detected end of archive=%d id=%d or wrong format=%d", var1, var2, var6.getFormat()));
      }

      if (var6.getWidth() <= 765 && var6.getHeight() <= 765 && var6.getWidth() > 0 && var6.getHeight() > 0) {
         int[] var13 = new int[var6.getWidth() * var6.getHeight()];
         if (var6.getFormat() == 0) {
            for (int var14 = 0; var14 < var13.length; var14++) {
               var13[var14] = var6.palette[var3 ? var4.getShort() & 65535 : var4.get() & 0xFF];
            }
         } else {
            for (int var15 = 0; var15 < var6.getWidth(); var15++) {
               for (int var11 = 0; var11 < var6.getHeight(); var11++) {
                  var13[var15 + var11 * var6.getWidth()] = var6.palette[var3 ? var4.getShort() & 65535 : var4.get() & 0xFF];
               }
            }
         }

         var6.setPixels(var13);
         return var6;
      } else {
         throw new IOException(String.format("Detected end of archive=%d id=%d", var1, var2));
      }
   }

   public static RSTexture decodeOSRS(int id, byte[] data) {
      editor.InputStream is = new editor.InputStream(data);
      is.setOffset(is.getLength() - 2);
      int spriteCount = is.readUnsignedShort();
      RSTexture[] sprites = new RSTexture[spriteCount];
      is.setOffset(is.getLength() - 7 - spriteCount * 8);
      int width = is.readUnsignedShort();
      int height = is.readUnsignedShort();
      int paletteLength = is.readUnsignedByte() + 1;

      for (int i = 0; i < spriteCount; i++) {
         sprites[i] = new RSTexture();
         sprites[i].setId(id);
         sprites[i].setFrame(i);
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
         RSTexture def = sprites[i];
         int spriteWidth = def.getWidth();
         int spriteHeight = def.getHeight();
         int dimension = spriteWidth * spriteHeight;
         byte[] pixelPaletteIndicies = new byte[dimension];
         byte[] pixelAlphas = new byte[dimension];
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

      return sprites[0];
   }

   public static RSTexture decode(Archive archive, String name, int id, boolean newFormat) throws IOException {
      return decode(archive, HashUtils.hashName(name.contains(".dat") ? name : name + ".dat"), id, newFormat);
   }

   public BufferedImage toBufferedImage() {
      BufferedImage image = new BufferedImage(this.width, this.height, 1);
      int[] pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
      System.arraycopy(this.pixels, 0, pixels, 0, this.pixels.length);
      return image;
   }

   public int getWidth() {
      return this.width;
   }

   public void setWidth(int width) {
      this.width = width;
   }

   public int getHeight() {
      return this.height;
   }

   public void setHeight(int height) {
      this.height = height;
   }

   public int getOffsetX() {
      return this.offsetX;
   }

   public void setOffsetX(int offsetX) {
      this.offsetX = offsetX;
   }

   public int getOffsetY() {
      return this.offsetY;
   }

   public void setOffsetY(int offsetY) {
      this.offsetY = offsetY;
   }

   public int getResizeWidth() {
      return this.resizeWidth;
   }

   public void setResizeWidth(int resizeWidth) {
      this.resizeWidth = resizeWidth;
   }

   public int getResizeHeight() {
      return this.resizeHeight;
   }

   public void setResizeHeight(int resizeHeight) {
      this.resizeHeight = resizeHeight;
   }

   public int[] getPixels() {
      return this.pixels;
   }

   public void setPixels(int[] pixels) {
      this.pixels = pixels;
   }

   public int getFormat() {
      return this.format;
   }

   public void setFormat(int format) {
      this.format = format;
   }
}
