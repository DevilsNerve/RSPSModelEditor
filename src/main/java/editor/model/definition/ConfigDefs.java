package editor.model.definition;

import editor.loaders.Cache;
import editor.util.Misc;

public class ConfigDefs {
   public static ConfigDefs load(Cache cache) {
      return Misc.loadConfigs(cache);
   }
}
