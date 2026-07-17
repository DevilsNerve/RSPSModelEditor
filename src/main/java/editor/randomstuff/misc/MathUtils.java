package editor.randomstuff.misc;

import javafx.geometry.Point3D;

public class MathUtils {
   public static final double DBL_EPSILON = 2.220446E-16F;
   public static final double ZERO_TOLERANCE = 1.0E-4;
   public static final double ONE_THIRD = 0.3333333333333333;
   public static final double TAU = Math.PI * 2;
   public static final double HALF_TAU = Math.PI;
   public static final double QUARTER_TAU = Math.PI / 2;
   public static final double INVERSE_TAU = 0.3183098861837907;
   public static final double PI = Math.PI;
   public static final double TWO_PI = Math.PI * 2;
   public static final double HALF_PI = Math.PI / 2;
   public static final double QUARTER_PI = Math.PI / 4;
   public static final double INV_PI = 0.3183098861837907;
   public static final double INV_TWO_PI = 0.15915494309189535;
   public static final double DEG_TO_RAD = Math.PI / 180.0;
   public static final double RAD_TO_DEG = 180.0 / Math.PI;

   public static boolean isWithinEpsilon(double a, double b, double epsilon) {
      return Math.abs(a - b) <= epsilon;
   }

   public static boolean isWithinEpsilon(double a, double b) {
      return isWithinEpsilon(a, b, 1.0E-4);
   }

   public static boolean isPowerOfTwo(int number) {
      return number > 0 && (number & number - 1) == 0;
   }

   public static int nearestPowerOfTwo(int number) {
      return (int)Math.pow(2.0, Math.ceil(Math.log(number) / Math.log(2.0)));
   }

   public static Point3D computeNormal(Point3D v1, Point3D v2, Point3D v3) {
      Point3D a1 = v1.subtract(v2);
      Point3D a2 = v3.subtract(v2);
      return a2.crossProduct(a1).normalize();
   }

   public static Point3D sphericalToCartesian(Point3D sphereCoords) {
      double y = sphereCoords.getX() * Math.sin(sphereCoords.getZ());
      double a = sphereCoords.getX() * Math.cos(sphereCoords.getZ());
      double x = a * Math.cos(sphereCoords.getY());
      double z = a * Math.sin(sphereCoords.getY());
      return new Point3D(x, y, z);
   }

   public static Point3D cartesianToSpherical(Point3D cartCoords) {
      double x = cartCoords.getX();
      if (x == 0.0) {
         x = 2.220446E-16F;
      }

      double storex = Math.sqrt(x * x + cartCoords.getY() * cartCoords.getY() + cartCoords.getZ() * cartCoords.getZ());
      double storey = Math.atan(cartCoords.getZ() / x);
      if (x < 0.0) {
         storey += Math.PI;
      }

      double storez = Math.asin(cartCoords.getY() / storex);
      return new Point3D(storex, storey, storez);
   }

   public static float clamp(float input, float min, float max) {
      return input < min ? min : (input > max ? max : input);
   }

   public static double clamp(double input, double min, double max) {
      return input < min ? min : (input > max ? max : input);
   }
}
