package editor.model.animation;

import java.util.Arrays;

public enum TransformType {
   ORIGIN(0),
   TRANSLATION(1),
   ROTATION(2),
   SCALE(3),
   ALPHA(5);

   int value;
   private static final TransformType[] VALUES = values();

   public static TransformType getByValue(int value) {
      return Arrays.stream(VALUES).filter(t -> t.getValue() == value).findFirst().orElse(null);
   }

   TransformType(int value) {
      this.value = value;
   }

   public int getValue() {
      return this.value;
   }
}
