package editor.loaders.codec.decode.impl;

import editor.loaders.ItemDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class ItemDefinitionDecoder317 implements Decoder<ItemDefinition> {
   public void decode(Buffer buffer, ItemDefinition definition) {
      while (true) {
         int opcode = buffer.getUnsignedByte();
         if (opcode == 0 || opcode == 255) {
            return;
         }

         switch (opcode) {
            case 1:
               definition.setInventoryModelId(buffer.getUnsignedShort());
               break;
            case 2:
               definition.setName(buffer.getString());
               break;
            case 3:
               buffer.getString();
               break;
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 10:
            case 95:
            case 97:
            case 98:
            case 110:
            case 111:
            case 112:
               buffer.skip(2);
               break;
            case 11:
            case 16:
               break;
            case 12:
               buffer.skip(4);
               break;
            case 23:
               definition.setMaleEquipModelId(buffer.getUnsignedShort());
               buffer.skip(1);
               break;
            case 24:
            case 26:
            case 78:
            case 79:
            case 90:
            case 91:
            case 92:
            case 93:
            case 121:
            case 122:
               buffer.skip(2);
               break;
            case 25:
               definition.setFemaleEquipModelId(buffer.getUnsignedShort());
               buffer.skip(1);
               break;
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
               buffer.getString();
               break;
            case 40:
            case 41:
               int length = buffer.getUnsignedByte();
               buffer.skip(length * 4);
               break;
            case 100:
            case 101:
            case 102:
            case 103:
            case 104:
            case 105:
            case 106:
            case 107:
            case 108:
            case 109:
               buffer.skip(4);
               break;
            case 87:
            case 113:
            case 114:
            case 115:
               buffer.skip(1);
               break;
            default:
               throw new IllegalArgumentException("Unsupported 317 item opcode " + opcode + " at buffer position " + (buffer.pos - 1));
         }
      }
   }
}
