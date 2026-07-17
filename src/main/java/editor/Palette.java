package editor;

public final class Palette {
   public static int[] table = create(128, 512);

   public static double getValue(double value, double a, double b) {
      if (6.0 * value < 1.0) {
         return b + (a - b) * 6.0 * value;
      } else if (2.0 * value < 1.0) {
         return a;
      } else {
         return 3.0 * value < 2.0 ? b + (a - b) * (0.6666666666666666 - value) * 6.0 : b;
      }
   }

   public static int[] create(int width, int height) {
      return create(null, width, height, 64);
   }

   public static int[] create(int[] dst, int width, int height, int hueCount) {
      int offset = 0;
      int hueHeight = height / hueCount;
      if (dst == null) {
         dst = new int[width * height];
      }

      for (int y = 0; y < height; y++) {
         double fGreen = (double)(y / hueHeight) / hueCount;
         double saturation = (double)(y & hueHeight - 1) / hueHeight;

         for (int x = 0; x < width; x++) {
            double lightness = (double)x / width;
            double red = lightness;
            double green = lightness;
            double blue = lightness;
            if (saturation != 0.0) {
               double valueA;
               if (lightness < 0.5) {
                  valueA = lightness * (1.0 + saturation);
               } else {
                  valueA = lightness + saturation - lightness * saturation;
               }

               double valueB = 2.0 * lightness - valueA;
               double fRed = fGreen + 0.3333333333333333;
               double fBlue = fGreen - 0.3333333333333333;
               if (fRed > 1.0) {
                  fRed--;
               }

               if (fBlue < 0.0) {
                  fBlue++;
               }

               red = getValue(fRed, valueA, valueB);
               green = getValue(fGreen, valueA, valueB);
               blue = getValue(fBlue, valueA, valueB);
            }

            dst[offset++] = (int)(red * 256.0) << 16 | (int)(green * 256.0) << 8 | (int)(blue * 256.0);
         }
      }

      return dst;
   }
}
