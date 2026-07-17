package editor.highrev;

public class EmissiveTriangle {
   int emitter;
   int faceA;
   int faceB;
   int faceC;
   byte pri;

   public int getEmitter() {
      return this.emitter;
   }

   public int getFaceA() {
      return this.faceA;
   }

   public int getFaceB() {
      return this.faceB;
   }

   public int getFaceC() {
      return this.faceC;
   }

   public byte getPri() {
      return this.pri;
   }

   public void setEmitter(int emitter) {
      this.emitter = emitter;
   }

   public void setFaceA(int faceA) {
      this.faceA = faceA;
   }

   public void setFaceB(int faceB) {
      this.faceB = faceB;
   }

   public void setFaceC(int faceC) {
      this.faceC = faceC;
   }

   public void setPri(byte pri) {
      this.pri = pri;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EmissiveTriangle)) {
         return false;
      } else {
         EmissiveTriangle other = (EmissiveTriangle)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getEmitter() != other.getEmitter()) {
            return false;
         } else if (this.getFaceA() != other.getFaceA()) {
            return false;
         } else if (this.getFaceB() != other.getFaceB()) {
            return false;
         } else {
            return this.getFaceC() != other.getFaceC() ? false : this.getPri() == other.getPri();
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof EmissiveTriangle;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getEmitter();
      result = result * 59 + this.getFaceA();
      result = result * 59 + this.getFaceB();
      result = result * 59 + this.getFaceC();
      return result * 59 + this.getPri();
   }

   @Override
   public String toString() {
      return "EmissiveTriangle(emitter="
         + this.getEmitter()
         + ", faceA="
         + this.getFaceA()
         + ", faceB="
         + this.getFaceB()
         + ", faceC="
         + this.getFaceC()
         + ", pri="
         + this.getPri()
         + ")";
   }

   public EmissiveTriangle(int emitter, int faceA, int faceB, int faceC, byte pri) {
      this.emitter = emitter;
      this.faceA = faceA;
      this.faceB = faceB;
      this.faceC = faceC;
      this.pri = pri;
   }
}
