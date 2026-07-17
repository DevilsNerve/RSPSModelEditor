package editor.loaders.codec.decode.impl;

import editor.loaders.ObjectDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class ObjectDefinitionDecoder implements Decoder<ObjectDefinition> {
   public void decode(Buffer buffer, ObjectDefinition definition) {
      boolean newDecode = false;
      if (newDecode) {
         while (true) {
            int opcode = buffer.readUnsignedSmart();
            if (opcode == 0) {
               break;
            }

            switch (opcode) {
               case 1:
                  int length = buffer.getUnsignedByte();
                  int[] modelIds = new int[length];

                  for (int i = 0; i < length; i++) {
                     modelIds[i] = buffer.getUnsignedShort();
                     buffer.getUnsignedByte();
                  }

                  definition.setModelIds(modelIds);
                  break;
               case 2:
                  definition.setName(buffer.getString());
                  break;
               case 3:
                  buffer.getStringBytes();
               case 4:
               case 6:
               case 7:
               case 8:
               case 9:
               case 10:
               case 11:
               case 12:
               case 13:
               case 16:
               case 17:
               case 18:
               case 20:
               case 21:
               case 22:
               case 23:
               case 25:
               case 26:
               case 27:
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
               case 73:
               case 74:
               case 76:
               default:
                  break;
               case 5:
                  int length = buffer.getUnsignedByte();
                  int[] modelIds = new int[length];

                  for (int i = 0; i < length; i++) {
                     modelIds[i] = buffer.getUnsignedShort();
                  }

                  definition.setModelIds(modelIds);
                  break;
               case 14:
               case 15:
               case 19:
               case 28:
               case 69:
               case 75:
                  buffer.getUnsignedByte();
                  break;
               case 24:
               case 60:
               case 65:
               case 66:
               case 67:
               case 68:
                  buffer.getUnsignedShort();
                  break;
               case 29:
               case 39:
                  buffer.getSignedByte();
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
                  buffer.getString();
                  break;
               case 40:
                  int length = buffer.getUnsignedByte();

                  for (int i = 0; i < length; i++) {
                     buffer.getUnsignedShort();
                     buffer.getUnsignedShort();
                  }
                  break;
               case 70:
               case 71:
               case 72:
                  buffer.getSignedShort();
                  break;
               case 77:
                  buffer.getUnsignedShort();
                  buffer.getUnsignedShort();
                  int length = buffer.getUnsignedByte();

                  for (int i = 0; i <= length; i++) {
                     buffer.getUnsignedShort();
                  }
            }
         }
      } else {
         while (true) {
            int opcode = buffer.getUnsignedByte();
            if (opcode == 0) {
               break;
            }

            switch (opcode) {
               case 1:
                  int length = buffer.getUnsignedByte();
                  int[] modelIds = new int[length];

                  for (int i = 0; i < length; i++) {
                     modelIds[i] = buffer.getUnsignedShort();
                     buffer.getUnsignedByte();
                  }

                  definition.setModelIds(modelIds);
                  break;
               case 2:
                  definition.setName(buffer.getString());
                  break;
               case 3:
                  buffer.getStringBytes();
               case 4:
               case 6:
               case 7:
               case 8:
               case 9:
               case 10:
               case 11:
               case 12:
               case 13:
               case 16:
               case 17:
               case 18:
               case 20:
               case 21:
               case 22:
               case 23:
               case 25:
               case 26:
               case 27:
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
               case 73:
               case 74:
               case 76:
               default:
                  break;
               case 5:
                  int length = buffer.getUnsignedByte();
                  int[] modelIds = new int[length];

                  for (int i = 0; i < length; i++) {
                     modelIds[i] = buffer.getUnsignedShort();
                  }

                  definition.setModelIds(modelIds);
                  break;
               case 14:
               case 15:
               case 19:
               case 28:
               case 69:
               case 75:
                  buffer.getUnsignedByte();
                  break;
               case 24:
               case 60:
               case 65:
               case 66:
               case 67:
               case 68:
                  buffer.getUnsignedShort();
                  break;
               case 29:
               case 39:
                  buffer.getSignedByte();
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
                  buffer.getString();
                  break;
               case 40:
                  int length = buffer.getUnsignedByte();

                  for (int i = 0; i < length; i++) {
                     buffer.getUnsignedShort();
                     buffer.getUnsignedShort();
                  }
                  break;
               case 70:
               case 71:
               case 72:
                  buffer.getSignedShort();
                  break;
               case 77:
                  buffer.getUnsignedShort();
                  buffer.getUnsignedShort();
                  int length = buffer.getUnsignedByte();

                  for (int i = 0; i <= length; i++) {
                     buffer.getUnsignedShort();
                  }
            }
         }
      }
   }
}
