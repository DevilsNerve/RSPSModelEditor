import editor.loaders.Cache;
import editor.loaders.ItemDefinition;
import editor.model.definition.ItemDefs;
import editor.model.definition.ModelDefs;

import java.util.Locale;

public final class BuiltSearchProbe {
    public static void main(String[] args) {
        Cache.cachePath = args[0];
        Cache cache = new Cache();
        try {
            ItemDefinition[] definitions = ItemDefs.load(cache).getDefinitions();
            ModelDefs models = ModelDefs.load(cache);
            int named = 0;
            for (ItemDefinition definition : definitions) {
                if (definition != null && definition.getName() != null) {
                    named++;
                }
            }
            System.out.println("itemSlots=" + definitions.length + " namedItems=" + named);

            for (String requested : new String[]{"dwarf remains", "cannon", "abyssal whip"}) {
                String query = requested.toLowerCase(Locale.ROOT);
                int definitionsFound = 0;
                int searchableModels = 0;
                for (ItemDefinition definition : definitions) {
                    if (definition == null || definition.getName() == null
                        || !definition.getName().toLowerCase(Locale.ROOT).contains(query)) {
                        continue;
                    }
                    definitionsFound++;
                    int[] ids = {
                        definition.getInventoryModelId(),
                        definition.getMaleEquipModelId(),
                        definition.getFemaleEquipModelId()
                    };
                    for (int id : ids) {
                        if (id > 0 && models.getDefinitions().containsKey(id)) {
                            searchableModels++;
                        }
                    }
                }
                System.out.println("query=" + requested + " matchingDefinitions=" + definitionsFound
                    + " searchableModelReferences=" + searchableModels);
            }
        } finally {
            cache.getCache().close();
            cache.getTempCache().close();
        }
    }
}
