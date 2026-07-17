package editor.util;

public final class MathUtils {
   public static float map(float value, float iStart, float iStop, float oStart, float oStop) {
      return oStart + (oStop - oStart) * ((value - iStart) / (iStop - iStart));
   }

   public static float inverseLerp(float a, float b, float value) {
      return a != b ? clamp01((value - a) / (b - a)) : 0.0F;
   }

   public static float clamp(float val, float min, float max) {
      return Math.max(min, Math.min(max, val));
   }

   public static float clamp01(float val) {
      return Math.max(0.0F, Math.min(1.0F, val));
   }

   public static float lerp(float a, float b, float t) {
      return a + (b - a) * clamp01(t);
   }

   public static float floatMod(float a, float b) {
      return (a % b + b) % b;
   }
}
