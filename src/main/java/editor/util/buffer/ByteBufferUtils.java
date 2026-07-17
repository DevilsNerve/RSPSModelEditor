package editor.util.buffer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

public final class ByteBufferUtils {
   private ByteBufferUtils() {
   }

   public static void write24Int(ByteBuffer buffer, int value) {
      buffer.put((byte)(value >> 16)).put((byte)(value >> 8)).put((byte)value);
   }

   public static int getUMedium(ByteBuffer buffer) {
      return (buffer.getShort() & 65535) << 8 | buffer.get() & 0xFF;
   }

   public static int getUShort(ByteBuffer buffer) {
      return buffer.getShort() & 65535;
   }

   public static int readU24Int(ByteBuffer buffer) {
      return (buffer.get() & 0xFF) << 16 | (buffer.get() & 0xFF) << 8 | buffer.get() & 0xFF;
   }

   public static int getSmart(ByteBuffer buffer) {
      int peek = buffer.get(buffer.position()) & 255;
      return peek < 128 ? buffer.get() & 0xFF : (buffer.getShort() & 65535) - 32768;
   }

   public static String getString(ByteBuffer buffer) {
      StringBuilder bldr = new StringBuilder();

      byte b;
      while (buffer.hasRemaining() && (b = buffer.get()) != 10) {
         bldr.append((char)b);
      }

      return bldr.toString();
   }

   public static ShortBuffer convertToShortBuffer(IntBuffer intBuffer) {
      ShortBuffer shortBuffer = createDirectShortBuffer(intBuffer.capacity());

      for (int i = 0; i < intBuffer.capacity(); i++) {
         shortBuffer.put(i, (short)intBuffer.get());
      }

      return shortBuffer;
   }

   public static IntBuffer createDirectIntBuffer(int size) {
      return ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asIntBuffer();
   }

   public static ShortBuffer createDirectShortBuffer(int size) {
      return ByteBuffer.allocateDirect(size * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
   }

   public static FloatBuffer createDirectFloatBuffer(int size) {
      return ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
   }
}
