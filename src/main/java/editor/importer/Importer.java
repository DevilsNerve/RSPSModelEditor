package editor.importer;

import editor.model.IndexedTextureInfo;
import editor.model.RSMaterial;
import editor.model.format.mqo.MqoFace;
import editor.model.format.mqo.MqoVertex;
import editor.rs.Model;
import java.io.IOException;

public interface Importer {
   MqoVertex readVertex(String var1);

   MqoFace readFace(String var1, boolean var2);

   RSMaterial readMaterial(String var1);

   int readWeight(String var1);

   byte readPriority(String var1);

   int readTSkin(String var1);

   IndexedTextureInfo readTexIndices(String var1);

   Model read() throws IOException;
}
