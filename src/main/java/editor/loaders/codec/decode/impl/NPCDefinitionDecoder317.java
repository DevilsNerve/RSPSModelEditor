package editor.loaders.codec.decode.impl;

import editor.loaders.NPCDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class NPCDefinitionDecoder317 implements Decoder<NPCDefinition> {
   public void decode(Buffer buffer, NPCDefinition definition) {
      while (true) {
         int opcode = buffer.getUnsignedByte();
         if (opcode == 0) {
            return;
         }

         switch (opcode) {
            case 1:
               int length = buffer.getUnsignedByte();
               int[] modelIds = new int[length];

               for (int i = 0; i < length; i++) {
                  modelIds[i] = buffer.getUnsignedShort();
               }

               definition.setModelIds(modelIds);
               break;
            case 2:
               definition.setName(buffer.getNewString());
               break;
            case 3:
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
            case 35:
            case 36:
            case 37:
            case 38:
            case 39:
               buffer.getNewString();
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 15:
            case 16:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
            case 29:
            case 41:
            case 42:
            case 43:
            case 44:
            case 45:
            case 46:
            case 47:
            case 48:
            case 49:
            case 50:
            case 51:
            case 52:
            case 53:
            case 54:
            case 55:
            case 56:
            case 57:
            case 58:
            case 59:
            case 61:
            case 62:
            case 63:
            case 64:
            case 65:
            case 66:
            case 67:
            case 68:
            case 69:
            case 70:
            case 71:
            case 72:
            case 73:
            case 74:
            case 75:
            case 76:
            case 77:
            case 78:
            case 79:
            case 80:
            case 81:
            case 82:
            case 83:
            case 84:
            case 85:
            case 86:
            case 87:
            case 88:
            case 89:
            case 93:
            case 94:
            case 96:
            case 99:
            case 104:
            case 105:
            default:
               break;
            case 12:
               buffer.getSignedByte();
               break;
            case 13:
               definition.setStandAnim(buffer.getUnsignedShort());
               break;
            case 14: {
               int id = buffer.getUnsignedShort();
               definition.setWalkAnim(id);
               definition.setRunAnim(id);
               break;
            }
            case 17: {
               int id = buffer.getUnsignedShort();
               if (id == 65535) {
                  id = -1;
               }

               definition.setWalkAnim(id);
               buffer.getUnsignedShort();
               buffer.getUnsignedShort();
               buffer.getUnsignedShort();
               break;
            }
            case 40:
               int length = buffer.getUnsignedByte();

               for (int i = 0; i < length; i++) {
                  buffer.getUnsignedShort();
                  buffer.getUnsignedShort();
               }
               break;
            case 60:
               int length = buffer.getUnsignedByte();
               int[] headModelIds = new int[length];

               for (int i = 0; i < length; i++) {
                  headModelIds[i] = buffer.getUnsignedShort();
               }

               definition.setHeadModelIds(headModelIds);
               break;
            case 90:
            case 91:
            case 92:
            case 95:
            case 97:
            case 98:
            case 102:
            case 103:
               buffer.getUnsignedShort();
               break;
            case 100:
            case 101:
               buffer.getUnsignedByte();
               break;
            case 106:
               buffer.getUnsignedShort();
               buffer.getUnsignedShort();
               int length = buffer.getUnsignedByte() + 1;

               for (int i = 0; i <= length; i++) {
                  buffer.getUnsignedShort();
               }
         }
      }
   }
}
