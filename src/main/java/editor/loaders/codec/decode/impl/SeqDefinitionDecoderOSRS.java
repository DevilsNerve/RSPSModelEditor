package editor.loaders.codec.decode.impl;

import editor.loaders.SeqDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class SeqDefinitionDecoderOSRS implements Decoder<SeqDefinition> {
   public void decode(Buffer buffer, SeqDefinition definition) {
      while (true) {
         int opcode = buffer.getUnsignedByte();
         if (opcode == 0) {
            return;
         }

         switch (opcode) {
            case 1:
               int frameCount = buffer.getUnsignedShort();
               definition.delays = new int[frameCount];

               for (int var4 = 0; var4 < frameCount; var4++) {
                  definition.delays[var4] = buffer.getUnsignedShort();
               }

               definition.frameIDs = new int[frameCount];

               for (int var4 = 0; var4 < frameCount; var4++) {
                  definition.frameIDs[var4] = buffer.getUnsignedShort();
               }

               for (int var4 = 0; var4 < frameCount; var4++) {
                  definition.frameIDs[var4] = definition.frameIDs[var4] + (buffer.getUnsignedShort() << 16);
               }
               break;
            case 2:
               definition.setLoopDelay(buffer.getUnsignedShort());
               break;
            case 3:
               int k = buffer.getUnsignedByte();
               int[] animationFlowControl = new int[k + 1];

               for (int l = 0; l < k; l++) {
                  animationFlowControl[l] = buffer.getUnsignedByte();
               }

               animationFlowControl[k] = 9999999;
               definition.setAnimationFlowControl(animationFlowControl);
               break;
            case 4:
               definition.setOneSquareAnimation(true);
               break;
            case 5:
               definition.setForcedPriority(buffer.getUnsignedByte());
               break;
            case 6:
               definition.setLeftHandItem(buffer.getUnsignedShort());
               break;
            case 7:
               definition.setRightHandItem(buffer.getUnsignedShort());
               break;
            case 8:
               definition.setFrameStep(buffer.getUnsignedByte());
               break;
            case 9:
               definition.setResetWhenWalk(buffer.getUnsignedByte());
               break;
            case 10:
               definition.setPriority(buffer.getUnsignedByte());
               break;
            case 11:
               definition.setDelayType(buffer.getUnsignedByte());
               break;
            case 12: {
               int frameCount = buffer.getUnsignedByte();
               buffer.skip(frameCount * 4);
               break;
            }
            case 13: {
               int frameCount = buffer.getUnsignedByte();
               buffer.skip(frameCount * 3);
            }
         }
      }
   }
}
