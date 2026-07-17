package editor.util;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorOutputStream;

public final class CompressionUtils {
   public static byte[] bzip2(byte[] uncompressed) throws IOException {
      ByteArrayOutputStream bout = new ByteArrayOutputStream();
      BZip2CompressorOutputStream os = new BZip2CompressorOutputStream(bout, 1);

      byte[] var5;
      try {
         os.write(uncompressed);
         os.finish();
         byte[] compressed = bout.toByteArray();
         byte[] newCompressed = new byte[compressed.length - 4];
         System.arraycopy(compressed, 4, newCompressed, 0, newCompressed.length);
         var5 = newCompressed;
      } catch (Throwable var7) {
         try {
            os.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      os.close();
      return var5;
   }

   public static void debzip2(byte[] compressed, byte[] decompressed) throws IOException {
      byte[] newCompressed = new byte[compressed.length + 4];
      newCompressed[0] = 66;
      newCompressed[1] = 90;
      newCompressed[2] = 104;
      newCompressed[3] = 49;
      System.arraycopy(compressed, 0, newCompressed, 4, compressed.length);

      try (DataInputStream is = new DataInputStream(new BZip2CompressorInputStream(new ByteArrayInputStream(newCompressed)))) {
         is.readFully(decompressed);
      }
   }

   public static void degzip(byte[] compressed, byte[] decompressed) throws IOException {
      try (DataInputStream is = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(compressed)))) {
         is.readFully(decompressed);
      }
   }

   public static byte[] degzip(ByteBuffer compressed) throws IOException {
      try (
         java.io.InputStream is = new GZIPInputStream(new ByteArrayInputStream(compressed.array()));
         ByteArrayOutputStream out = new ByteArrayOutputStream();
      ) {
         byte[] buffer = new byte[1024];

         while (true) {
            int read = is.read(buffer, 0, buffer.length);
            if (read == -1) {
               return out.toByteArray();
            }

            out.write(buffer, 0, read);
         }
      }
   }

   public static byte[] gzip(byte[] uncompressed) throws IOException {
      ByteArrayOutputStream bout = new ByteArrayOutputStream();

      try (DeflaterOutputStream os = new GZIPOutputStream(bout)) {
         os.write(uncompressed);
         os.finish();
         return bout.toByteArray();
      }
   }

   public static boolean isGZipped(java.io.InputStream in) {
      if (!in.markSupported()) {
         in = new BufferedInputStream(in);
      }

      in.mark(2);

      int magic;
      try {
         magic = in.read() & 0xFF | in.read() << 8 & 0xFF00;
         in.reset();
      } catch (IOException e) {
         e.printStackTrace(System.err);
         return false;
      }

      return magic == 35615;
   }

   private CompressionUtils() {
   }
}
