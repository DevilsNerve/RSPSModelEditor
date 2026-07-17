package editor.loaders.codec.decode.impl;

import editor.loaders.ObjectDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.rs.Buffer;

public class ObjectDefinitionDecoderOSRS implements Decoder<ObjectDefinition> {
   public void decode(Buffer buffer, ObjectDefinition definition) {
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
                  buffer.getUnsignedByte();
               }

               definition.setModelIds(modelIds);
               break;
            case 2:
               definition.setName(buffer.getStringOSRS());
               break;
            case 3:
               buffer.getStringBytes();
               break;
            case 5:
               int length = buffer.getUnsignedByte();
               int[] modelIds = new int[length];

               for (int i = 0; i < length; i++) {
                  modelIds[i] = buffer.getUnsignedShort();
               }

               definition.setModelIds(modelIds);
               break;
            case 9:
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
               buffer.getStringOSRS();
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
            case 61:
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
            case 40:
            case 41:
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
               break;
            case 78:
               buffer.getUnsignedShort();
               buffer.getUnsignedByte();
               break;
            case 79:
               buffer.getUnsignedShort();
               buffer.getUnsignedShort();
               buffer.getUnsignedByte();
               int length = buffer.getUnsignedByte();

               for (int index = 0; index < length; index++) {
                  buffer.getUnsignedShort();
               }
               break;
            case 81:
               buffer.getUnsignedByte();
               break;
            case 82:
               buffer.getUnsignedShort();
               break;
            case 92:
               buffer.getUnsignedShort();
               buffer.getUnsignedShort();
               buffer.getUnsignedShort();
               int length = buffer.getUnsignedByte();

               for (int i = 0; i <= length; i++) {
                  buffer.getUnsignedShort();
               }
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
}
