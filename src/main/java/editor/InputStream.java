package editor;

import java.io.IOException;
import java.nio.ByteBuffer;

public class InputStream extends java.io.InputStream {
   private static final char[] CHARACTERS = new char[]{
      '€',
      '\u0000',
      '‚',
      'ƒ',
      '„',
      '…',
      '†',
      '‡',
      'ˆ',
      '‰',
      'Š',
      '‹',
      'Œ',
      '\u0000',
      'Ž',
      '\u0000',
      '\u0000',
      '‘',
      '’',
      '“',
      '”',
      '•',
      '–',
      '—',
      '˜',
      '™',
      'š',
      '›',
      'œ',
      '\u0000',
      'ž',
      'Ÿ'
   };
   private final ByteBuffer buffer;

   public InputStream(byte[] buffer) {
      this.buffer = ByteBuffer.wrap(buffer);
   }

   public byte[] getArray() {
      assert this.buffer.hasArray();
      return this.buffer.array();
   }

   @Override
   public String toString() {
      return "InputStream{buffer=" + this.buffer + "}";
   }

   public int read24BitInt() {
      return (this.readUnsignedByte() << 16) + (this.readUnsignedByte() << 8) + this.readUnsignedByte();
   }

   public void skip(int length) {
      int pos = this.buffer.position();
      pos += length;
      this.buffer.position(pos);
   }

   public void setOffset(int offset) {
      this.buffer.position(offset);
   }

   public int getOffset() {
      return this.buffer.position();
   }

   public int getLength() {
      return this.buffer.limit();
   }

   public int remaining() {
      return this.buffer.remaining();
   }

   public byte readByte() {
      return this.buffer.get();
   }

   public void readBytes(byte[] buffer, int off, int len) {
      this.buffer.get(buffer, off, len);
   }

   public void readBytes(byte[] buffer) {
      this.buffer.get(buffer);
   }

   public int readUnsignedByte() {
      return this.readByte() & 0xFF;
   }

   public int readUnsignedShort() {
      return this.buffer.getShort() & 65535;
   }

   public short readShort() {
      return this.buffer.getShort();
   }

   public int readInt() {
      return this.buffer.getInt();
   }

   public byte peek() {
      return this.buffer.get(this.buffer.position());
   }

   public int readBigSmart() {
      return this.peek() >= 0 ? this.readUnsignedShort() & 65535 : this.readInt() & 2147483647;
   }

   public int readBigSmart2() {
      if (this.peek() < 0) {
         return this.readInt() & 2147483647;
      }

      int value = this.readUnsignedShort();
      return value == 32767 ? -1 : value;
   }

   public int readShortSmart() {
      int peek = this.peek() & 255;
      return peek < 128 ? this.readUnsignedByte() - 64 : this.readUnsignedShort() - 49152;
   }

   public int readUnsignedShortSmart() {
      int peek = this.peek() & 255;
      return peek < 128 ? this.readUnsignedByte() : this.readUnsignedShort() - 32768;
   }

   public int readUnsignedIntSmartShortCompat() {
      int var1 = 0;

      int var2;
      for (var2 = this.readUnsignedShortSmart(); var2 == 32767; var2 = this.readUnsignedShortSmart()) {
         var1 += 32767;
      }

      return var1 + var2;
   }

   public String readString() {
      StringBuilder sb = new StringBuilder();

      while (true) {
         int ch = this.readUnsignedByte();
         if (ch == 0) {
            return sb.toString();
         }

         if (ch >= 128 && ch < 160) {
            char var7 = CHARACTERS[ch - 128];
            if (0 == var7) {
               var7 = '?';
            }

            ch = var7;
         }

         sb.append((char)ch);
      }
   }

   public String readString2() {
      if (this.readByte() != 0) {
         throw new IllegalStateException("Invalid jstr2");
      } else {
         return this.readString();
      }
   }

   public String readStringOrNull() {
      if (this.peek() != 0) {
         return this.readString();
      }

      this.readByte();
      return null;
   }

   public int readVarInt() {
      byte var1 = this.readByte();
      int var2 = 0;

      while (var1 < 0) {
         var2 = (var2 | var1 & 127) << 7;
         var1 = this.readByte();
      }

      return var2 | var1;
   }

   public byte[] getRemaining() {
      byte[] b = new byte[this.buffer.remaining()];
      this.buffer.get(b);
      return b;
   }

   @Override
   public int read() throws IOException {
      return this.readUnsignedByte();
   }
}
