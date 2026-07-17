package editor.util;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public final class ColorUtils {
   private static final Map<Color, Integer> rgbToHSLTable = new HashMap<>();

   public static Color getAverageColor(Image image) {
      int redBucket = 0;
      int greenBucket = 0;
      int blueBucket = 0;
      int pixelCount = (int)(image.getWidth() * image.getHeight());

      for (int y = 0; y < image.getHeight(); y++) {
         for (int x = 0; x < image.getWidth(); x++) {
            Color c = image.getPixelReader().getColor(x, y);
            redBucket = (int)(redBucket + c.getRed() * 255.0);
            greenBucket = (int)(greenBucket + c.getGreen() * 255.0);
            blueBucket = (int)(blueBucket + c.getBlue() * 255.0);
         }
      }

      return Color.rgb(redBucket / pixelCount, greenBucket / pixelCount, blueBucket / pixelCount);
   }

   public static Image darken(Image image) {
      int w = (int)image.getWidth();
      int h = (int)image.getHeight();
      WritableImage outputImage = new WritableImage(w, h);
      PixelReader reader = image.getPixelReader();
      PixelWriter writer = outputImage.getPixelWriter();

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int argb = reader.getArgb(x, y);
            int a = 65;
            int r = argb >> 16 & 0xFF;
            int g = argb >> 8 & 0xFF;
            int b = argb & 0xFF;
            argb = a << 24 | r << 16 | g << 8 | b;
            writer.setArgb(x, y, argb);
         }
      }

      return outputImage;
   }

   public static Image brighten(Image image) {
      int w = (int)image.getWidth();
      int h = (int)image.getHeight();
      WritableImage outputImage = new WritableImage(w, h);
      PixelReader reader = image.getPixelReader();
      PixelWriter writer = outputImage.getPixelWriter();

      for (int y = 0; y < h; y++) {
         for (int x = 0; x < w; x++) {
            int argb = reader.getArgb(x, y);
            int a = 255;
            int r = argb >> 16 & 0xFF;
            int g = argb >> 8 & 0xFF;
            int b = argb & 0xFF;
            argb = a << 24 | (r << 16) + 100000 | (g << 8) + 100000 | b + 100000;
            writer.setArgb(x, y, argb);
         }
      }

      return outputImage;
   }

   public static int colorToRgb(Color color) {
      int r = (int)(color.getRed() * 255.0);
      int g = (int)(color.getGreen() * 255.0);
      int b = (int)(color.getBlue() * 255.0);
      return r << 16 | g << 8 | b;
   }

   public static int colorToHSL(Color color) {
      return convertToHSL((int)(color.getRed() * 255.0), (int)(color.getGreen() * 255.0), (int)(color.getBlue() * 255.0));
   }

   public static int convertToHSL(int red, int green, int blue) {
      float[] HSB = java.awt.Color.RGBtoHSB(red, green, blue, null);
      float hue = HSB[0];
      float saturation = HSB[1];
      float brightness = HSB[2];
      int h = (int)(hue * 63.0F);
      int s = (int)(saturation * 7.0F);
      int l = (int)(brightness * 127.0F);
      return (h << 10) + (s << 7) + l;
   }

   public static Color RS2HSL_to_RGB(int RS2HSB) {
      int decode_hue = RS2HSB >> 10 & 63;
      int decode_saturation = RS2HSB >> 7 & 7;
      int decode_brightness = RS2HSB & 127;
      java.awt.Color awtColor = new java.awt.Color(java.awt.Color.HSBtoRGB(decode_hue / 63.0F, decode_saturation / 7.0F, decode_brightness / 127.0F));
      int r = awtColor.getRed();
      int g = awtColor.getGreen();
      int b = awtColor.getBlue();
      int a = awtColor.getAlpha();
      double opacity = a / 255.0;
      return Color.rgb(r, g, b, opacity);
   }

   public static Color getColor(int rgb) {
      return Color.color(getRed(rgb) / 255.0, getGreen(rgb) / 255.0, getBlue(rgb) / 255.0);
   }

   public static int hsbToRGB(int hsb) {
      float h = hsb >> 10 & 63;
      float s = hsb >> 7 & 7;
      float b = hsb & 127;
      return java.awt.Color.HSBtoRGB(h / 63.0F, s / 7.0F, b / 127.0F);
   }

   public static Color hslToColor(int hsl) {
      int h = hsl >> 10 & 63;
      int s = hsl >> 7 & 7;
      int l = hsl & 127;
      java.awt.Color color = HSLColor.toRGB(h / 63.0F * 360.0F, s / 7.0F * 100.0F, l / 127.0F * 100.0F);
      double r = color.getRed() / 255.0;
      double g = color.getGreen() / 255.0;
      double b = color.getBlue() / 255.0;
      return Color.color(r, g, b, 1.0);
   }

   public static Color hslToColor(short hsl) {
      int h = hsl >> 10 & 63;
      int s = hsl >> 7 & 7;
      int l = hsl & 127;
      java.awt.Color color = HSLColor.toRGB(h / 63.0F * 360.0F, s / 7.0F * 100.0F, l / 127.0F * 100.0F);
      double r = color.getRed() / 255.0;
      double g = color.getGreen() / 255.0;
      double b = color.getBlue() / 255.0;
      return Color.color(r, g, b, 1.0);
   }

   public static Color hslToColor(short hsl, int alpha) {
      int transparency = alpha;
      if (transparency <= 0) {
         transparency = 255;
      }

      int h = hsl >> 10 & 63;
      int s = hsl >> 7 & 7;
      int l = hsl & 127;
      java.awt.Color color = HSLColor.toRGB(h / 63.0F * 360.0F, s / 7.0F * 100.0F, l / 127.0F * 100.0F);
      double r = color.getRed() / 255.0;
      double g = color.getGreen() / 255.0;
      double b = color.getBlue() / 255.0;
      return Color.color(r, g, b, transparency / 255.0);
   }

   public static Color hslToColor(int hsl, int alpha) {
      int transparency = alpha;
      if (transparency <= 0) {
         transparency = 255;
      }

      int h = hsl >> 10 & 63;
      int s = hsl >> 7 & 7;
      int l = hsl & 127;
      java.awt.Color color = HSLColor.toRGB(h / 63.0F * 360.0F, s / 7.0F * 100.0F, l / 127.0F * 100.0F);
      double r = color.getRed() / 255.0;
      double g = color.getGreen() / 255.0;
      double b = color.getBlue() / 255.0;
      return Color.color(r, g, b, transparency / 255.0);
   }

   public static Map<Color, Integer> getRGBToHSLTable() {
      return rgbToHSLTable;
   }

   public static void buildRGBToHSLTable() {
      for (int hsl = 0; hsl < 65536; hsl++) {
         Color color = hslToColor(hsl);
         rgbToHSLTable.put(color, hsl);
      }
   }

   public static int getBlue(int rgb) {
      return rgb & 0xFF;
   }

   public static int getGreen(int rgb) {
      return rgb >> 8 & 0xFF;
   }

   public static int getRed(int rgb) {
      return rgb >> 16 & 0xFF;
   }

   static {
      buildRGBToHSLTable();
   }
}
