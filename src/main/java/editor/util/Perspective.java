package editor.util;

public class Perspective {
   public static final double UNIT = 0.0030679615757712823;
   public static final int[] SINE = new int[2048];
   public static final int[] COSINE = new int[2048];

   static {
      for (int i = 0; i < 2048; i++) {
         SINE[i] = (int)(65536.0 * Math.sin(i * 0.0030679615757712823));
         COSINE[i] = (int)(65536.0 * Math.cos(i * 0.0030679615757712823));
      }
   }
}
