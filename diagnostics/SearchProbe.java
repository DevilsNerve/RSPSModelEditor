import com.displee.cache.CacheLibrary;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.loaders.ItemDefinition;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.ItemDefinitionDecoder317;
import editor.rs.Buffer;

public final class SearchProbe {
    private static String hex(byte[] bytes, int offset, int length) {
        StringBuilder value = new StringBuilder();
        for (int index = 0; index < length; index++) {
            if (index > 0) {
                value.append(' ');
            }
            value.append(String.format("%02X", bytes[offset + index] & 0xFF));
        }
        return value.toString();
    }

    public static void main(String[] args) {
        CacheLibrary cache = CacheLibrary.create(args[0]);
        try {
            Archive archive = cache.index(0).archive(2);
            for (String name : new String[]{"obj.dat", "obj.idx", "loc.dat", "loc.idx", "npc.dat", "npc.idx"}) {
                File file = archive.file(name);
                System.out.println(name + "=" + (file == null || file.getData() == null ? "missing" : file.getData().length + " bytes"));
            }

            File dataFile = archive.file("obj.dat");
            File indexFile = archive.file("obj.idx");
            if (dataFile == null || indexFile == null) {
                return;
            }

            Buffer data = new Buffer(dataFile.getData());
            Buffer index = new Buffer(indexFile.getData());
            int count = index.getUnsignedShort();
            int[] offsets = new int[count];
            int position = 2;
            for (int id = 0; id < count; id++) {
                offsets[id] = position;
                position += index.getUnsignedShort();
            }

            int[] samples = {0, 1, 2, 3, 4, 5, 10, 20, 33, 34, 44, 102, 2659, 2661, 2663, 2675, 3479, 3480, 20936, 20937, 20938, 20971, 20973};
            for (int id : samples) {
                int end = id + 1 < count ? offsets[id + 1] : dataFile.getData().length;
                System.out.println("raw item " + id + " length=" + (end - offsets[id]) + " "
                    + hex(dataFile.getData(), offsets[id], end - offsets[id]));
            }

            Decoder<ItemDefinition> decoder = new ItemDefinitionDecoder317();
            int decoded = 0;
            int named = 0;
            int failed = 0;
            int misaligned = 0;
            int empty = 0;
            for (int id = 0; id < count; id++) {
                try {
                    int expectedEnd = id + 1 < count ? offsets[id + 1] : dataFile.getData().length;
                    if (offsets[id] == expectedEnd) {
                        empty++;
                        continue;
                    }
                    data.setPosition(offsets[id]);
                    ItemDefinition definition = new ItemDefinition();
                    definition.setId(id);
                    decoder.decode(data, definition);
                    decoded++;
                    if (data.pos != expectedEnd) {
                        misaligned++;
                        if (misaligned <= 10) {
                            System.out.println("item " + id + " ended at " + data.pos + " instead of " + expectedEnd);
                        }
                    }
                    if (definition.getName() != null) {
                        named++;
                        if (named <= 20) {
                            System.out.println("item " + id + " name=" + definition.getName()
                                + " inventoryModel=" + definition.getInventoryModelId()
                                + " maleModel=" + definition.getMaleEquipModelId()
                                + " femaleModel=" + definition.getFemaleEquipModelId());
                        }
                    }
                } catch (Throwable error) {
                    failed++;
                    if (failed <= 10) {
                        System.out.println("item " + id + " failed: " + error);
                    }
                }
            }
            System.out.println("count=" + count + " decoded=" + decoded + " named=" + named
                + " empty=" + empty + " failed=" + failed + " misaligned=" + misaligned);
        } finally {
            cache.close();
        }
    }
}
