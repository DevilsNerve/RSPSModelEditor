import com.displee.cache.CacheLibrary;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import editor.model.texture.RSTexture;
import editor.util.HashUtils;

import java.util.HashMap;
import java.util.Map;

public final class CacheProbe {
    private static String hex(byte[] data, int maximum) {
        if (data == null) {
            return "null";
        }
        StringBuilder result = new StringBuilder();
        int length = Math.min(data.length, maximum);
        for (int i = 0; i < length; i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(String.format("%02X", data[i] & 0xFF));
        }
        return result.toString();
    }

    private static String outcome(Archive archive, int fileId, boolean extendedFormat) {
        try {
            RSTexture texture = RSTexture.decode(archive, fileId, 0, extendedFormat);
            if (texture == null) {
                return "null";
            }
            return "OK " + texture.getWidth() + "x" + texture.getHeight()
                + " palette=" + texture.getPalette().length;
        } catch (Throwable error) {
            return error.getClass().getSimpleName() + ": " + error.getMessage();
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass one cache directory.");
        }

        CacheLibrary cache = CacheLibrary.create(args[0]);
        try {
            System.out.println("path=" + cache.getPath());
            System.out.println("is317=" + cache.is317());
            System.out.println("isOSRS=" + cache.isOSRS());
            System.out.println("isRS3=" + cache.isRS3());
            System.out.println("indices=" + cache.indices().length);

            Archive archive = cache.index(0).archive(6);
            if (archive == null) {
                System.out.println("index 0 archive 6 is missing");
                return;
            }

            File[] files = archive.files();
            System.out.println("archiveFiles=" + files.length);
            int indexHash = HashUtils.hashName("index.dat");
            Map<Integer, String> expectedNames = new HashMap<>();
            expectedNames.put(indexHash, "index.dat");
            for (int id = 0; id < 10000; id++) {
                expectedNames.put(HashUtils.hashName(id + ".dat"), id + ".dat");
            }

            for (File file : files) {
                byte[] data = file.getData();
                String name = expectedNames.getOrDefault(file.getHashName(), "?");
                System.out.println("file id=" + file.getId() + " hash=" + file.getHashName()
                    + " name=" + name + " bytes=" + (data == null ? -1 : data.length)
                    + " head=" + hex(data, 24));
                if (!"index.dat".equals(name) && !"?".equals(name)) {
                    System.out.println("  extended=true  " + outcome(archive, file.getId(), true));
                    System.out.println("  extended=false " + outcome(archive, file.getId(), false));
                }
            }
        } finally {
            cache.close();
        }
    }
}
