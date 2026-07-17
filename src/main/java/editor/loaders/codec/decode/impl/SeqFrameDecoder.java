package editor.loaders.codec.decode.impl;

import editor.loaders.SeqFrame;
import editor.loaders.SeqTransform;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class SeqFrameDecoder implements Decoder<SeqFrame> {
   public void decode(Buffer buffer, SeqFrame[][] definitions, int fileId) {
      try {
         SeqTransform seqTransform = new SeqTransform();
         new SeqTransformDecoder().decode(buffer, seqTransform);
         int frameCount = buffer.getUnsignedShort();
         definitions[fileId] = new SeqFrame[(int)(frameCount * 3.5)];
         int[] labels = new int[500];
         int[] x = new int[500];
         int[] y = new int[500];
         int[] z = new int[500];

         for (int frame = 0; frame < frameCount; frame++) {
            int frameId = buffer.getUnsignedShort();
            SeqFrame definition = definitions[fileId][frameId] = new SeqFrame();
            definition.setTransform(seqTransform);
            int j2 = buffer.getUnsignedByte();
            int groupCount = 0;
            int k2 = -1;

            for (int i3 = 0; i3 < j2; i3++) {
               int flags = buffer.getUnsignedByte();
               if (flags > 0) {
                  if (seqTransform.getTypes()[i3] != 0) {
                     for (int l3 = i3 - 1; l3 > k2; l3--) {
                        if (seqTransform.getTypes()[l3] == 0) {
                           labels[groupCount] = l3;
                           x[groupCount] = 0;
                           y[groupCount] = 0;
                           z[groupCount] = 0;
                           groupCount++;
                           break;
                        }
                     }
                  }

                  labels[groupCount] = i3;
                  int c = 0;
                  if (seqTransform.getTypes()[i3] == 3) {
                     c = 128;
                  }

                  if ((flags & 1) != 0) {
                     x[groupCount] = buffer.getShort();
                  } else {
                     x[groupCount] = c;
                  }

                  if ((flags & 2) != 0) {
                     y[groupCount] = buffer.getShort();
                  } else {
                     y[groupCount] = c;
                  }

                  if ((flags & 4) != 0) {
                     z[groupCount] = buffer.getShort();
                  } else {
                     z[groupCount] = c;
                  }

                  if (seqTransform.getTypes()[i3] == 2) {
                     x[groupCount] = ((x[groupCount] & 0xFF) << 3) + (x[groupCount] >> 8 & 7);
                     y[groupCount] = ((y[groupCount] & 0xFF) << 3) + (y[groupCount] >> 8 & 7);
                     z[groupCount] = ((z[groupCount] & 0xFF) << 3) + (z[groupCount] >> 8 & 7);
                  }

                  k2 = i3;
                  groupCount++;
               }
            }

            definition.setGroupCount(groupCount);
            int[] groups = new int[groupCount];
            int[] xOffsets = new int[groupCount];
            int[] yOffsets = new int[groupCount];
            int[] zOffsets = new int[groupCount];

            for (int k3 = 0; k3 < groupCount; k3++) {
               groups[k3] = labels[k3];
               xOffsets[k3] = x[k3];
               yOffsets[k3] = y[k3];
               zOffsets[k3] = z[k3];
            }

            definition.setGroups(groups);
            definition.setXModifier(xOffsets);
            definition.setYModifier(yOffsets);
            definition.setZModifier(zOffsets);
         }
      } catch (Exception var21) {
      }
   }
}
