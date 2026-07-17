package editor.loaders.codec.decode.impl;

import editor.loaders.SeqDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class SeqDefinitionDecoder implements Decoder<SeqDefinition> {
   public void decode(Buffer buffer, SeqDefinition definition) {
      while (true) {
         int opcode = buffer.getUnsignedByte();
         if (opcode == 0) {
            return;
         }

         switch (opcode) {
            case 1:
               int frameCount = buffer.getUnsignedShort();
               int[] frameIDs = new int[frameCount];
               int[] frameIDs2 = new int[frameCount];
               int[] delays = new int[frameCount];

               for (int i = 0; i < frameCount; i++) {
                  frameIDs[i] = buffer.getInt();
                  frameIDs2[i] = -1;
               }

               for (int i = 0; i < frameCount; i++) {
                  delays[i] = buffer.getUnsignedByte();
               }

               definition.setFrameIDs(frameIDs);
               definition.setFrameIDs2(frameIDs2);
               definition.setDelays(delays);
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
         }
      }
   }
}
