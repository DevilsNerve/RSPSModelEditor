package editor.loaders.codec.decode.impl;

import editor.loaders.SeqFrame;
import editor.loaders.SeqTransform;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class SeqFrameDecoderOSRS implements Decoder<SeqFrame> {
   public void decode(Buffer dataBuffer, Buffer indicesBuffer, SeqTransform transform, SeqFrame[][] definitions, int fileId) {
      try {
         int framemapArchiveIndex = indicesBuffer.getUnsignedShort();
         int length = indicesBuffer.getUnsignedByte();
         definitions[fileId] = new SeqFrame[length];
         dataBuffer.skip(3 + length);
         SeqFrame def = definitions[fileId][framemapArchiveIndex] = new SeqFrame();
         def.setId(fileId);
         def.setTransform(transform);
         int[] indexFrameIds = new int[500];
         int[] scratchTranslatorX = new int[500];
         int[] scratchTranslatorY = new int[500];
         int[] scratchTranslatorZ = new int[500];
         int lastI = -1;
         int index = 0;

         for (int i = 0; i < length; i++) {
            int var9 = indicesBuffer.getUnsignedByte();
            if (var9 > 0) {
               if (def.getTransform().getTypes()[i] != 0) {
                  for (int var10 = i - 1; var10 > lastI; var10--) {
                     if (def.getTransform().getTypes()[var10] == 0) {
                        indexFrameIds[index] = var10;
                        scratchTranslatorX[index] = 0;
                        scratchTranslatorY[index] = 0;
                        scratchTranslatorZ[index] = 0;
                        index++;
                        break;
                     }
                  }
               }

               indexFrameIds[index] = i;
               short var11 = 0;
               if (def.getTransform().getTypes()[i] == 3) {
                  var11 = 128;
               }

               if ((var9 & 1) != 0) {
                  scratchTranslatorX[index] = dataBuffer.readSmart();
               } else {
                  scratchTranslatorX[index] = var11;
               }

               if ((var9 & 2) != 0) {
                  scratchTranslatorY[index] = dataBuffer.readSmart();
               } else {
                  scratchTranslatorY[index] = var11;
               }

               if ((var9 & 4) != 0) {
                  scratchTranslatorZ[index] = dataBuffer.readSmart();
               } else {
                  scratchTranslatorZ[index] = var11;
               }

               lastI = i;
               index++;
               if (def.getTransform().getTypes()[i] == 5) {
               }
            }
         }

         if (dataBuffer.pos != dataBuffer.payload.length) {
            throw new RuntimeException();
         }

         def.setGroupCount(index);
         def.setGroups(new int[index]);
         def.setXModifier(new int[index]);
         def.setYModifier(new int[index]);
         def.setZModifier(new int[index]);

         for (int i = 0; i < index; i++) {
            def.getGroups()[i] = indexFrameIds[i];
            def.getXModifier()[i] = scratchTranslatorX[i];
            def.getYModifier()[i] = scratchTranslatorY[i];
            def.getZModifier()[i] = scratchTranslatorZ[i];
         }
      } catch (Exception var18) {
      }
   }
}
