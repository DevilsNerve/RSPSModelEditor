package editor.model.definition;

import com.displee.cache.index.Index;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.ArchiveSector;
import com.displee.cache.index.archive.file.File;
import com.displee.compress.CompressionExtKt;
import editor.loaders.Cache;
import editor.loaders.SeqFrame;
import editor.loaders.SeqTransform;
import editor.loaders.codec.decode.Decoder;
import editor.loaders.codec.decode.impl.SeqFrameDecoder;
import editor.loaders.codec.decode.impl.SeqFrameDecoderOSRS;
import editor.loaders.codec.decode.impl.SeqTransformDecoderOSRS;
import editor.rs.Buffer;
import editor.util.CompressionUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

public class SeqFrameDefs {
   private final SeqFrame[][] definitions;

   public SeqFrame forID(int frameId) {
      System.out.println("Def length: " + this.definitions.length);
      System.out.println("Frame id >> 16 = " + (frameId >> 16));
      System.out.println("Length of that: " + this.definitions[frameId >> 16].length);
      return this.definitions[frameId >> 16][frameId & 65535];
   }

   public static SeqFrameDefs load(Cache cache) {
      return new SeqFrameDefs(new SeqFrame[0][0]);
   }

   private static SeqFrameDefs loadOSRS(Cache cache) {
      System.err.println("Loading OSRS");
      Index frameIndex = cache.getIndex(0);
      Index framemapIndex = cache.getIndex(1);
      int count = frameIndex.archives().length;
      SeqFrame[][] definitions = new SeqFrame[count][0];
      System.err.println("Count = " + count);

      for (int i = 0; i < count; i++) {
         for (File file : frameIndex.archive(i).getFiles().values()) {
            byte[] contents = file.getData();
            int transformsArchiveId = (contents[0] & 255) << 8 | contents[1] & 255;
            ArchiveSector archiveSector = framemapIndex.readArchiveSector(transformsArchiveId);
            byte[] transformData = CompressionExtKt.decompress(archiveSector, null);
            Buffer transformBuffer = new Buffer(transformData);
            Decoder<SeqTransform> transformDecoder = new SeqTransformDecoderOSRS();
            SeqTransform transform = new SeqTransform();
            transformDecoder.decode(transformBuffer, transform);
            Buffer dataBuffer = new Buffer(contents);
            Buffer indicesBuffer = new Buffer(contents);
            Decoder<SeqFrame> decoder = new SeqFrameDecoderOSRS();
            decoder.decode(dataBuffer, indicesBuffer, transform, definitions, file.getId());
         }
      }

      return new SeqFrameDefs(definitions);
   }

   private static SeqFrameDefs load317(Cache cache) {
      Index index = cache.isOsrs() ? cache.getIndexTemp(2) : cache.getIndex(2);
      int count = index.archives().length;
      SeqFrame[][] definitions = new SeqFrame[count][0];

      for (int i = 0; i < count - 1; i++) {
         Archive archive = index.archive(i);
         File file = (File)archive.getFiles().get(0);
         byte[] data = file.getData();
         if (CompressionUtils.isGZipped(new ByteArrayInputStream(data))) {
            try {
               data = CompressionUtils.degzip(ByteBuffer.wrap(data));
            } catch (IOException e) {
               e.printStackTrace();
            }
         }

         Buffer dataBuffer = new Buffer(data);
         Decoder<SeqFrame> decoder = new SeqFrameDecoder();
         decoder.decode(dataBuffer, definitions, i);
      }

      return new SeqFrameDefs(definitions);
   }

   public SeqFrame[][] getDefinitions() {
      return this.definitions;
   }

   public SeqFrameDefs(SeqFrame[][] definitions) {
      this.definitions = definitions;
   }
}
