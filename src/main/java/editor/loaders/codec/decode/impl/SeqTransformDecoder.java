package editor.loaders.codec.decode.impl;

import editor.loaders.SeqTransform;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class SeqTransformDecoder implements Decoder<SeqTransform> {
   public void decode(Buffer buffer, SeqTransform definition) {
      int amount = buffer.getUnsignedShort();
      int[] types = new int[amount];
      int[][] groupLabels = new int[amount][];

      for (int i = 0; i < amount; i++) {
         types[i] = buffer.getUnsignedShort();
      }

      for (int i = 0; i < amount; i++) {
         groupLabels[i] = new int[buffer.getUnsignedShort()];
      }

      for (int i = 0; i < amount; i++) {
         for (int l = 0; l < groupLabels[i].length; l++) {
            groupLabels[i][l] = buffer.getUnsignedShort();
         }
      }

      definition.setTypes(types);
      definition.setGroupLabels(groupLabels);
   }
}
