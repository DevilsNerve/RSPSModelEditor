package editor.loaders.codec.decode;

import editor.loaders.SeqTransform;
import editor.rs.Buffer;
import java.util.List;
import java.util.Map;

public interface Decoder<T> {
   default void decode(Buffer buffer, T definition) {
   }

   default void decode(Buffer buffer, T[] definitions) {
   }

   default void decode(Buffer buffer, T[][] definitions, int index) {
   }

   default void decode(Buffer dataBuffer, Buffer indicesBuffer, T[][] definitions, int index) {
   }

   default void decode(Buffer dataBuffer, Buffer indicesBuffer, T[][] definitions) {
   }

   default void decode(Buffer dataBuffer, Buffer indicesBuffer, SeqTransform transform, T[][] definitions, int index) {
   }

   default Map<Integer, List<T>> decode(Buffer buffer) {
      return null;
   }

   default void decode(Buffer buffer, T definition, T[] definitions) {
   }
}
