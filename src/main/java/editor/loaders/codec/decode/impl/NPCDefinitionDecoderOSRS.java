package editor.loaders.codec.decode.impl;

import editor.loaders.NPCDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class NPCDefinitionDecoderOSRS implements Decoder<NPCDefinition> {
   public void decode(Buffer buffer, NPCDefinition definition) {
      while (true) {
         int opcode = buffer.getUnsignedByte();
         if (opcode == 0) {
            return;
         }

         this.decode(opcode, definition, buffer);
      }
   }

   private void decode(int opcode, NPCDefinition def, Buffer buffer) {
      switch (opcode) {
         case 1:
            int length = buffer.getUnsignedByte();
            int[] modelIds = new int[length];

            for (int i = 0; i < length; i++) {
               modelIds[i] = buffer.getUnsignedShort();
            }

            def.setModelIds(modelIds);
            break;
         case 2:
            def.setName(buffer.getStringOSRS());
            break;
         case 12:
         case 100:
         case 101:
            buffer.skip(1);
            break;
         case 13:
         case 14:
         case 15:
         case 16:
         case 18:
         case 95:
         case 97:
         case 98:
         case 102:
         case 103:
            buffer.skip(2);
            break;
         case 17:
            buffer.skip(8);
            break;
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
            buffer.getStringOSRS();
            break;
         case 40:
         case 41:
            buffer.skip(buffer.getUnsignedByte() * 4);
            break;
         case 60:
            int length = buffer.getUnsignedByte();
            int[] headModelIds = new int[length];

            for (int i = 0; i < length; i++) {
               headModelIds[i] = buffer.getUnsignedShort();
            }

            def.setHeadModelIds(headModelIds);
            break;
         case 106:
            buffer.skip(4);
            buffer.skip(2 + buffer.getUnsignedByte() * 2);
            break;
         case 118:
            buffer.skip(6);
            buffer.skip(2 + buffer.getUnsignedByte() * 2);
            break;
         case 249:
            int length = buffer.getUnsignedByte();

            for (int i = 0; i < length; i++) {
               boolean isString = buffer.getUnsignedByte() == 1;
               buffer.skip(3);
               if (isString) {
                  buffer.getStringOSRS();
               } else {
                  buffer.skip(4);
               }
            }
      }
   }
}
