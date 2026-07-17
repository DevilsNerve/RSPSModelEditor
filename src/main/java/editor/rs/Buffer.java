package editor.rs;

import java.util.Arrays;
import java.util.LinkedList;

public final class Buffer {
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
   public byte[] payload;
   public int pos;
   public int bit_pos;
   private static final int[] BIT_MASKS = new int[]{
      0,
      1,
      3,
      7,
      15,
      31,
      63,
      127,
      255,
      511,
      1023,
      2047,
      4095,
      8191,
      16383,
      32767,
      65535,
      131071,
      262143,
      524287,
      1048575,
      2097151,
      4194303,
      8388607,
      16777215,
      33554431,
      67108863,
      134217727,
      268435455,
      536870911,
      1073741823,
      Integer.MAX_VALUE,
      -1
   };
   private static int cache_indices;
   private static final LinkedList BUFFER_CACHE = new LinkedList();

   public static Buffer create() {
      try {
         synchronized (BUFFER_CACHE) {
            Buffer buffer = null;
            if (cache_indices > 0) {
               cache_indices--;
               buffer = (Buffer)BUFFER_CACHE.pop();
            }

            if (buffer != null) {
               buffer.pos = 0;
               return buffer;
            }
         }

         Buffer buffer = new Buffer();
         buffer.pos = 0;
         buffer.payload = new byte[5000];
         return buffer;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   private Buffer() {
   }

   public Buffer(byte[] payload) {
      try {
         this.payload = payload;
         this.pos = 0;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public Buffer(int length, byte initialValue) {
      try {
         this.payload = new byte[length];
         Arrays.fill(this.payload, initialValue);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void skip(int amount) {
      try {
         this.pos += amount;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void setPosition(int pos) {
      try {
         this.pos = pos;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getSmartShortMinusOne() {
      try {
         int i_118_ = this.payload[this.pos++] & 255;
         return i_118_ < 128 ? (this.getSignedByte() & 0xFF) - 1 : (this.getShort() & 65535) - 32769;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int readSmart() {
      try {
         int value = this.payload[this.pos] & 255;
         return value < 128 ? this.getUnsignedByte() : this.getUnsignedShort() - 32768;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int readSmartNS() {
      try {
         return this.readSmart() - 1;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeSmart(int value) {
      try {
         if (value >= 128) {
            this.writeShort(value + 32768);
         } else {
            this.write_byte(value);
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int readUnsignedSmart() {
      try {
         int value = this.payload[this.pos] & 255;
         return value < 128 ? this.getUnsignedByte() - 64 : this.getUnsignedShort() - 49152;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeUnsignedSmart(int value) {
      try {
         if (value < 64 && value >= -64) {
            this.write_byte(value + 64);
         } else {
            if (value < 16384 && value >= -16384) {
               this.writeShort(value + 49152);
            } else {
               System.out.println("Error psmart out of range: " + value);
            }
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int readSmartWords() {
      try {
         int value = 0;

         int incr;
         for (incr = this.readSmart(); incr == 32767; incr = this.readSmart()) {
            value += 32767;
         }

         return value + incr;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeSmartWords(int value) {
      try {
         while (value > 32767) {
            this.writeSmart(value);
            value -= 32767;
         }

         if (value > 0) {
            this.writeSmart(value);
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int readBigSmart() {
      try {
         return this.payload[this.pos] < 0 ? this.getInt() & 2147483647 : this.getUnsignedShort();
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int readBigSmartNS() {
      try {
         if (this.payload[this.pos] < 0) {
            return this.getInt() & 2147483647;
         }

         int value = this.getUnsignedShort();
         return value == 32767 ? -1 : value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeBigSmart(int value) {
      try {
         if (value > 32767) {
            this.writeInt(value - Integer.MAX_VALUE - 1);
         } else {
            this.writeShort(value >= 0 ? value : 32767);
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int get_smart_b() {
      try {
         int baseVal = 0;
         int lastVal = 0;

         while ((lastVal = this.getUnsignedSmart()) == 32767) {
            baseVal += 32767;
         }

         return baseVal + lastVal;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public String getNewString() {
      try {
         int i = this.pos;

         while (this.payload[this.pos++] != 0) {
         }

         return new String(this.payload, i, this.pos - i - 1);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void write_byte(int value) {
      try {
         this.payload[this.pos++] = (byte)value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeBoolean(boolean value) {
      try {
         this.payload[this.pos++] = (byte)(value ? 1 : 0);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeShort(int value) {
      try {
         this.payload[this.pos++] = (byte)(value >> 8);
         this.payload[this.pos++] = (byte)value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeTriByte(int value) {
      try {
         this.payload[this.pos++] = (byte)(value >> 16);
         this.payload[this.pos++] = (byte)(value >> 8);
         this.payload[this.pos++] = (byte)value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeInt(int value) {
      try {
         this.payload[this.pos++] = (byte)(value >> 24);
         this.payload[this.pos++] = (byte)(value >> 16);
         this.payload[this.pos++] = (byte)(value >> 8);
         this.payload[this.pos++] = (byte)value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeLEInt(int value) {
      try {
         this.payload[this.pos++] = (byte)value;
         this.payload[this.pos++] = (byte)(value >> 8);
         this.payload[this.pos++] = (byte)(value >> 16);
         this.payload[this.pos++] = (byte)(value >> 24);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void writeString(String text) {
      try {
         System.arraycopy(text.getBytes(), 0, this.payload, this.pos, text.length());
         this.pos = this.pos + text.length();
         this.payload[this.pos++] = 10;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void put_bytes(byte[] data, int offset, int length) {
      try {
         for (int index = length; index < length + offset; index++) {
            this.payload[this.pos++] = data[index];
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void put_length(int length) {
      try {
         this.payload[this.pos - length - 1] = (byte)length;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getUnsignedByte() {
      try {
         return this.payload[this.pos++] & 0xFF;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public byte getSignedByte() {
      try {
         return this.payload[this.pos++];
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getUnsignedShort() {
      try {
         this.pos += 2;
         return ((this.payload[this.pos - 2] & 0xFF) << 8) + (this.payload[this.pos - 1] & 0xFF);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getSignedShort() {
      try {
         this.pos += 2;
         int value = ((this.payload[this.pos - 2] & 255) << 8) + (this.payload[this.pos - 1] & 255);
         if (value > 32767) {
            value -= 65536;
         }

         return value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getShort() {
      try {
         this.pos += 2;
         int value = ((this.payload[this.pos - 2] & 255) << 8) + (this.payload[this.pos - 1] & 255);
         if (value > 60000) {
            value += -65535;
         }

         return value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int get24BitInt() {
      try {
         this.pos += 3;
         return ((this.payload[this.pos - 3] & 0xFF) << 16) + ((this.payload[this.pos - 2] & 0xFF) << 8) + (this.payload[this.pos - 1] & 0xFF);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getInt() {
      try {
         this.pos += 4;
         return ((this.payload[this.pos - 4] & 0xFF) << 24)
            + ((this.payload[this.pos - 3] & 0xFF) << 16)
            + ((this.payload[this.pos - 2] & 0xFF) << 8)
            + (this.payload[this.pos - 1] & 0xFF);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public long getLong() {
      try {
         long msi = this.getInt() & 4294967295L;
         long lsi = this.getInt() & 4294967295L;
         return (msi << 32) + lsi;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public String getString() {
      try {
         int index = this.pos;

         while (this.payload[this.pos++] != 10) {
         }

         return new String(this.payload, index, this.pos - index - 1);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public String getStringOSRS() {
      try {
         StringBuilder sb = new StringBuilder();

         while (true) {
            int ch = this.getUnsignedByte();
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
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public byte[] getStringBytes() {
      try {
         int index = this.pos;

         while (this.payload[this.pos++] != 10) {
         }

         byte[] data = new byte[this.pos - index - 1];
         System.arraycopy(this.payload, index, data, 0, this.pos - 1 - index);
         return data;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void getBytes(int offset, int length, byte[] data) {
      try {
         for (int index = length; index < length + offset; index++) {
            data[index] = this.payload[this.pos++];
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void initBitAccess() {
      try {
         this.bit_pos = this.pos * 8;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getBits(int amount) {
      try {
         int byte_offset = this.bit_pos >> 3;
         int bit_offset = 8 - (this.bit_pos & 7);
         int value = 0;

         for (this.bit_pos += amount; amount > bit_offset; bit_offset = 8) {
            value += (this.payload[byte_offset++] & BIT_MASKS[bit_offset]) << amount - bit_offset;
            amount -= bit_offset;
         }

         if (amount == bit_offset) {
            value += this.payload[byte_offset] & BIT_MASKS[bit_offset];
         } else {
            value += this.payload[byte_offset] >> bit_offset - amount & BIT_MASKS[amount];
         }

         return value;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void finishBitAccess() {
      try {
         this.pos = (this.bit_pos + 7) / 8;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getSignedSmart() {
      try {
         int value = this.payload[this.pos] & 255;
         return value < 128 ? this.getUnsignedByte() - 64 : this.getUnsignedShort() - 49152;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public int getUnsignedSmart() {
      try {
         int value = this.payload[this.pos] & 255;
         return value < 128 ? this.getUnsignedByte() : this.getUnsignedShort() - 32768;
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void putAddedByte(int value) {
      try {
         this.payload[this.pos++] = (byte)(value + 128);
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void putNegatedByte(int value) {
      this.payload[this.pos++] = (byte)(-value);
   }

   public void putSubtractedByte(int value) {
      this.payload[this.pos++] = (byte)(128 - value);
   }

   public int getAddedByte() {
      return this.payload[this.pos++] - 128 & 0xFF;
   }

   public int getNegatedByte() {
      return -this.payload[this.pos++] & 0xFF;
   }

   public int getSubtractedByte() {
      return 128 - this.payload[this.pos++] & 0xFF;
   }

   public byte getSignedAddedByte() {
      return (byte)(this.payload[this.pos++] - 128);
   }

   public byte getSignedNegatedByte() {
      return (byte)(-this.payload[this.pos++]);
   }

   public byte getSignedSubtractedByte() {
      return (byte)(128 - this.payload[this.pos++]);
   }

   public void putLEShortDuplicate(int value) {
      this.payload[this.pos++] = (byte)value;
      this.payload[this.pos++] = (byte)(value >> 8);
   }

   public void putShortAdded(int value) {
      this.payload[this.pos++] = (byte)(value >> 8);
      this.payload[this.pos++] = (byte)(value + 128);
   }

   public void putLEShortAdded(int value) {
      this.payload[this.pos++] = (byte)(value + 128);
      this.payload[this.pos++] = (byte)(value >> 8);
   }

   public int method549() {
      this.pos += 2;
      return ((this.payload[this.pos - 1] & 0xFF) << 8) + (this.payload[this.pos - 2] & 0xFF);
   }

   public int method550() {
      this.pos += 2;
      return ((this.payload[this.pos - 2] & 0xFF) << 8) + (this.payload[this.pos - 1] - 128 & 0xFF);
   }

   public int get_little_short() {
      this.pos += 2;
      return ((this.payload[this.pos - 1] & 0xFF) << 8) + (this.payload[this.pos - 2] - 128 & 0xFF);
   }

   public int method552() {
      this.pos += 2;
      int value = ((this.payload[this.pos - 1] & 255) << 8) + (this.payload[this.pos - 2] & 255);
      if (value > 32767) {
         value -= 65536;
      }

      return value;
   }

   public int method553() {
      this.pos += 2;
      int value = ((this.payload[this.pos - 1] & 255) << 8) + (this.payload[this.pos - 2] - 128 & 0xFF);
      if (value > 32767) {
         value -= 65536;
      }

      return value;
   }

   public int method555() {
      this.pos += 4;
      return ((this.payload[this.pos - 2] & 0xFF) << 24)
         + ((this.payload[this.pos - 1] & 0xFF) << 16)
         + ((this.payload[this.pos - 4] & 0xFF) << 8)
         + (this.payload[this.pos - 3] & 0xFF);
   }

   public int method556() {
      this.pos += 4;
      return ((this.payload[this.pos - 3] & 0xFF) << 24)
         + ((this.payload[this.pos - 4] & 0xFF) << 16)
         + ((this.payload[this.pos - 1] & 0xFF) << 8)
         + (this.payload[this.pos - 2] & 0xFF);
   }

   public int method557() {
      this.pos += 4;
      return ((this.payload[this.pos - 2] & 0xFF) << 8)
         + ((this.payload[this.pos - 4] & 0xFF) << 24)
         + ((this.payload[this.pos - 3] & 0xFF) << 16)
         + (this.payload[this.pos - 1] & 0xFF);
   }

   public void putReverseData(byte[] data, int length, int offset) {
      for (int index = length + offset - 1; index >= length; index--) {
         this.payload[this.pos++] = (byte)(data[index] + 128);
      }
   }

   public void getReverseData(byte[] data, int offset, int length) {
      for (int index = length + offset - 1; index >= length; index--) {
         data[index] = this.payload[this.pos++];
      }
   }
}
