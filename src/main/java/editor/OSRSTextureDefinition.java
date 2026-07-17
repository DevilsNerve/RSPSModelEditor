package editor;

import java.util.Arrays;
import java.util.List;

public class OSRSTextureDefinition {
   public int field1777;
   public boolean field1778;
   private int id;
   private int[] fileIds;
   public int[] field1780;
   public int[] field1781;
   public int[] field1786;
   public int field1782;
   public int field1783;
   public transient int[] pixels;

   public editor.OSRSSpriteDefinition findSprite(int spriteId, int frameId, List<editor.OSRSSpriteDefinition> sprites) {
      for (editor.OSRSSpriteDefinition sprite : sprites) {
         if (sprite.getFrame() == frameId) {
            return sprite;
         }
      }

      return null;
   }

   public boolean method2680(double var1, int var3, List<editor.OSRSSpriteDefinition> sprites) {
      int var5 = var3 * var3;
      this.pixels = new int[var5];

      for (int var6 = 0; var6 < this.fileIds.length; var6++) {
         editor.OSRSSpriteDefinition var7 = this.findSprite(this.fileIds[var6], 0, sprites);
         var7.normalize();
         byte[] var8 = var7.pixelIdx;
         int[] var9 = var7.palette;
         int var10 = this.field1786[var6];
         if ((var10 & 0xFF000000) == 50331648) {
            int var11 = var10 & 16711935;
            int var12 = var10 >> 8 & 0xFF;

            for (int var13 = 0; var13 < var9.length; var13++) {
               int var14 = var9[var13];
               if (var14 >> 8 == (var14 & 65535)) {
                  var14 &= 255;
                  var9[var13] = var11 * var14 >> 8 & 16711935 | var12 * var14 & 0xFF00;
               }
            }
         }

         for (int var11 = 0; var11 < var9.length; var11++) {
            var9[var11] = adjustRGB(var9[var11], var1);
         }

         int var16;
         if (var6 == 0) {
            var16 = 0;
         } else {
            var16 = this.field1780[var6 - 1];
         }

         if (var16 == 0) {
            if (var3 == var7.getMaxWidth()) {
               for (int var12 = 0; var12 < var5; var12++) {
                  this.pixels[var12] = var9[var8[var12] & 0xFF];
               }
            } else if (var7.getMaxWidth() == 64 && var3 == 128) {
               int var12 = 0;

               for (int var13 = 0; var13 < var3; var13++) {
                  for (int var14 = 0; var14 < var3; var14++) {
                     this.pixels[var12++] = var9[var8[(var13 >> 1 << 6) + (var14 >> 1)] & 0xFF];
                  }
               }
            } else {
               if (var7.getMaxWidth() != 128 || var3 != 64) {
                  throw new RuntimeException();
               }

               int var12 = 0;

               for (int var13 = 0; var13 < var3; var13++) {
                  for (int var14 = 0; var14 < var3; var14++) {
                     this.pixels[var12++] = var9[var8[(var14 << 1) + (var13 << 1 << 7)] & 0xFF];
                  }
               }
            }
         }
      }

      return true;
   }

   static int adjustRGB(int var0, double var1) {
      double var3 = (var0 >> 16) / 256.0;
      double var5 = (var0 >> 8 & 0xFF) / 256.0;
      double var7 = (var0 & 0xFF) / 256.0;
      var3 = Math.pow(var3, var1);
      var5 = Math.pow(var5, var1);
      var7 = Math.pow(var7, var1);
      int var9 = (int)(var3 * 256.0);
      int var10 = (int)(var5 * 256.0);
      int var11 = (int)(var7 * 256.0);
      return var11 + (var10 << 8) + (var9 << 16);
   }

   public int getField1777() {
      return this.field1777;
   }

   public boolean isField1778() {
      return this.field1778;
   }

   public int getId() {
      return this.id;
   }

   public int[] getFileIds() {
      return this.fileIds;
   }

   public int[] getField1780() {
      return this.field1780;
   }

   public int[] getField1781() {
      return this.field1781;
   }

   public int[] getField1786() {
      return this.field1786;
   }

   public int getField1782() {
      return this.field1782;
   }

   public int getField1783() {
      return this.field1783;
   }

   public int[] getPixels() {
      return this.pixels;
   }

   public void setField1777(int field1777) {
      this.field1777 = field1777;
   }

   public void setField1778(boolean field1778) {
      this.field1778 = field1778;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setFileIds(int[] fileIds) {
      this.fileIds = fileIds;
   }

   public void setField1780(int[] field1780) {
      this.field1780 = field1780;
   }

   public void setField1781(int[] field1781) {
      this.field1781 = field1781;
   }

   public void setField1786(int[] field1786) {
      this.field1786 = field1786;
   }

   public void setField1782(int field1782) {
      this.field1782 = field1782;
   }

   public void setField1783(int field1783) {
      this.field1783 = field1783;
   }

   public void setPixels(int[] pixels) {
      this.pixels = pixels;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof editor.OSRSTextureDefinition)) {
         return false;
      } else {
         editor.OSRSTextureDefinition other = (editor.OSRSTextureDefinition)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getField1777() != other.getField1777()) {
            return false;
         } else if (this.isField1778() != other.isField1778()) {
            return false;
         } else if (this.getId() != other.getId()) {
            return false;
         } else if (this.getField1782() != other.getField1782()) {
            return false;
         } else if (this.getField1783() != other.getField1783()) {
            return false;
         } else if (!Arrays.equals(this.getFileIds(), other.getFileIds())) {
            return false;
         } else if (!Arrays.equals(this.getField1780(), other.getField1780())) {
            return false;
         } else {
            return !Arrays.equals(this.getField1781(), other.getField1781()) ? false : Arrays.equals(this.getField1786(), other.getField1786());
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof editor.OSRSTextureDefinition;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getField1777();
      result = result * 59 + (this.isField1778() ? 79 : 97);
      result = result * 59 + this.getId();
      result = result * 59 + this.getField1782();
      result = result * 59 + this.getField1783();
      result = result * 59 + Arrays.hashCode(this.getFileIds());
      result = result * 59 + Arrays.hashCode(this.getField1780());
      result = result * 59 + Arrays.hashCode(this.getField1781());
      return result * 59 + Arrays.hashCode(this.getField1786());
   }

   @Override
   public String toString() {
      return "OSRSTextureDefinition(field1777="
         + this.getField1777()
         + ", field1778="
         + this.isField1778()
         + ", id="
         + this.getId()
         + ", fileIds="
         + Arrays.toString(this.getFileIds())
         + ", field1780="
         + Arrays.toString(this.getField1780())
         + ", field1781="
         + Arrays.toString(this.getField1781())
         + ", field1786="
         + Arrays.toString(this.getField1786())
         + ", field1782="
         + this.getField1782()
         + ", field1783="
         + this.getField1783()
         + ", pixels="
         + Arrays.toString(this.getPixels())
         + ")";
   }
}
