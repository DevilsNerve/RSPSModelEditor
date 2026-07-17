package editor.util.buffer;

import de.javagl.jgltf.model.io.Buffers;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class IntBuffers {
   public static ByteBuffer convertToByteBuffer(IntBuffer inputBuffer, int elementSize) {
      switch (elementSize) {
         case 1:
            return Buffers.castToByteBuffer(inputBuffer);
         case 2:
            return Buffers.castToShortByteBuffer(inputBuffer);
         case 3:
         default:
            throw new IllegalArgumentException("The elementSize must be 1, 2 or 4, but is " + elementSize);
         case 4:
            return Buffers.createByteBufferFrom(inputBuffer);
      }
   }

   private IntBuffers() {
   }
}
