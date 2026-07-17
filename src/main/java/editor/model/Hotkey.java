package editor.model;

import javafx.scene.input.KeyCode;

public class Hotkey {
   private KeyCode keyCode;
   private boolean control;
   private boolean shift;
   private boolean alt;

   public String toText() {
      StringBuilder builder = new StringBuilder();
      if (this.control) {
         builder.append("CONTROL + ");
      }

      if (this.shift) {
         builder.append("SHIFT + ");
      }

      if (this.alt) {
         builder.append("ALT + ");
      }

      builder.append(this.keyCode);
      return builder.toString();
   }

   public int getLength() {
      int length = 1;
      if (this.control) {
         length++;
      }

      if (this.shift) {
         length++;
      }

      if (this.alt) {
         length++;
      }

      return length;
   }

   public KeyCode getKeyCode() {
      return this.keyCode;
   }

   public boolean isControl() {
      return this.control;
   }

   public boolean isShift() {
      return this.shift;
   }

   public boolean isAlt() {
      return this.alt;
   }

   public void setKeyCode(KeyCode keyCode) {
      this.keyCode = keyCode;
   }

   public void setControl(boolean control) {
      this.control = control;
   }

   public void setShift(boolean shift) {
      this.shift = shift;
   }

   public void setAlt(boolean alt) {
      this.alt = alt;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof Hotkey)) {
         return false;
      }

      Hotkey other = (Hotkey)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (this.isControl() != other.isControl()) {
         return false;
      }

      if (this.isShift() != other.isShift()) {
         return false;
      }

      if (this.isAlt() != other.isAlt()) {
         return false;
      }

      Object this$keyCode = this.getKeyCode();
      Object other$keyCode = other.getKeyCode();
      return this$keyCode == null ? other$keyCode == null : this$keyCode.equals(other$keyCode);
   }

   protected boolean canEqual(Object other) {
      return other instanceof Hotkey;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + (this.isControl() ? 79 : 97);
      result = result * 59 + (this.isShift() ? 79 : 97);
      result = result * 59 + (this.isAlt() ? 79 : 97);
      Object $keyCode = this.getKeyCode();
      return result * 59 + ($keyCode == null ? 43 : $keyCode.hashCode());
   }

   @Override
   public String toString() {
      return "Hotkey(keyCode=" + this.getKeyCode() + ", control=" + this.isControl() + ", shift=" + this.isShift() + ", alt=" + this.isAlt() + ")";
   }

   public Hotkey(KeyCode keyCode, boolean control, boolean shift, boolean alt) {
      this.keyCode = keyCode;
      this.control = control;
      this.shift = shift;
      this.alt = alt;
   }
}
