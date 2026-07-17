package editor.util;

import editor.loaders.Cache;
import editor.model.Hotkey;
import editor.model.definition.ConfigDefs;
import javafx.scene.input.KeyEvent;

public final class Misc {
   private Misc() {
   }

   public static boolean hotkeyPressed(KeyEvent event, Hotkey hotkey) {
      return hotkey.getKeyCode() == event.getCode()
         && event.isAltDown() == hotkey.isAlt()
         && event.isShiftDown() == hotkey.isShift()
         && event.isControlDown() == hotkey.isControl();
   }

   public static ConfigDefs loadConfigs(Cache var0) {
      return null;
   }
}
