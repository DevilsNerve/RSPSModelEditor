package editor.rs;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class WrappedByteBuffer {
   ByteBuffer buffer;

   public WrappedByteBuffer(ByteBuffer data) {
      this.buffer = data;
   }

   public WrappedByteBuffer(byte[] data) {
      this.buffer = ByteBuffer.wrap(data);
   }

   public WrappedByteBuffer(int i) {
      this.buffer = ByteBuffer.allocate(i);
   }

   public static WrappedByteBuffer wrap(ByteBuffer data) {
      return new WrappedByteBuffer(data);
   }

   public static WrappedByteBuffer wrap(byte[] data) {
      return new WrappedByteBuffer(data);
   }

   public byte[] getTrimmedData() {
      byte[] array = this.buffer.array();
      int arrayOffset = this.buffer.arrayOffset();
      return Arrays.copyOfRange(array, arrayOffset + this.buffer.position(), arrayOffset + this.buffer.limit());
   }

   public void compact() {
      this.buffer = this.buffer.compact();
   }

   public byte[] getData() {
      return this.buffer.array();
   }

   public ByteBuffer getBuffer() {
      return this.buffer;
   }

   public int getPosition() {
      return this.buffer.position();
   }

   public void setPosition(int pos) {
      this.buffer.position(pos);
   }

   public int getLimit() {
      return this.buffer.limit();
   }

   public int getCapacity() {
      return this.buffer.capacity();
   }

   public int getRemaining() {
      return this.buffer.remaining();
   }

   public boolean hasRemaining() {
      return this.buffer.hasRemaining();
   }

   public int getInt() {
      return this.buffer.getInt();
   }

   public long getUnsignedInt() {
      return this.buffer.getInt() & 4294967295L;
   }

   public byte getByte() {
      return this.buffer.get();
   }

   public short getUnsignedByte() {
      return (short)(this.buffer.get() & 0xFF);
   }

   public void putByte(byte value) {
      this.buffer.put(value);
   }

   public void putByte(int value) {
      this.buffer.put((byte)value);
   }

   public int getShort() {
      return this.buffer.getShort();
   }

   public int getUnsignedShort() {
      return this.buffer.getShort() & 65535;
   }

   public void putShort(short value) {
      this.buffer.putShort(value);
   }

   public void putShort(int value) {
      this.buffer.putShort((short)value);
   }

   public int getSmartInt() {
      if (this.buffer.get(this.buffer.position()) < 0) {
         return this.buffer.getInt() & 2147483647;
      }

      int f = this.buffer.getShort() & '\uffff';
      return f == 32767 ? -1 : f;
   }

   public int getSmartShort() {
      int i_118_ = this.buffer.get(this.buffer.position()) & 255;
      return i_118_ < 128 ? this.getUnsignedByte() : this.getUnsignedShort() - 32768;
   }

   public int getSmart1() {
      int i_118_ = this.buffer.get(this.buffer.position()) & 255;
      return i_118_ < 128 ? (this.buffer.get() & 0xFF) - 64 : (this.buffer.getShort() & 65535) - 49152;
   }

   public int getSmartShortMinusOne() {
      int i_118_ = this.buffer.get(this.buffer.position()) & 255;
      return i_118_ < 128 ? (this.buffer.get() & 0xFF) - 1 : (this.buffer.getShort() & 65535) - 32769;
   }

   public int readSmarts() throws IOException {
      int value = 0;

      int offset;
      for (offset = this.getSmartShort(); offset == 32767; offset = this.getSmartShort()) {
         value += 32767;
      }

      return value + offset;
   }

   public int getMedium() {
      return (this.buffer.get() & 0xFF) << 16 | (this.buffer.get() & 0xFF) << 8 | this.buffer.get() & 0xFF;
   }

   public void putMedium(int value) {
      this.buffer.put((byte)(value >> 16));
      this.buffer.put((byte)(value >> 8));
      this.buffer.put((byte)value);
   }

   public double getDouble() {
      return this.buffer.getDouble();
   }

   public void putDouble(double value) {
      this.buffer.putDouble(value);
   }

   public float getFloat() {
      return this.buffer.getFloat();
   }

   public float getIntAsFloat() {
      return Float.intBitsToFloat(this.buffer.getInt());
   }

   public void getFloat(float value) {
      this.buffer.putFloat(value);
   }

   public long getLong() {
      return this.buffer.getLong();
   }

   public void flip() {
      this.buffer.flip();
   }

   public int length() {
      return this.getData().length;
   }

   public void putFloat(float value) {
      this.buffer.putFloat(value);
   }
}
