package editor.exporter.gltf;

import de.javagl.jgltf.impl.v2.Accessor;
import de.javagl.jgltf.impl.v2.Asset;
import de.javagl.jgltf.impl.v2.Buffer;
import de.javagl.jgltf.impl.v2.BufferView;
import de.javagl.jgltf.impl.v2.GlTF;
import de.javagl.jgltf.impl.v2.Material;
import de.javagl.jgltf.impl.v2.MaterialPbrMetallicRoughness;
import de.javagl.jgltf.impl.v2.Mesh;
import de.javagl.jgltf.impl.v2.MeshPrimitive;
import de.javagl.jgltf.impl.v2.Node;
import de.javagl.jgltf.impl.v2.Scene;
import de.javagl.jgltf.impl.v2.TextureInfo;
import de.javagl.jgltf.model.Accessors;
import de.javagl.jgltf.model.GltfModel;
import de.javagl.jgltf.model.GltfModels;
import de.javagl.jgltf.model.Optionals;
import de.javagl.jgltf.model.impl.creation.BufferStructure;
import de.javagl.jgltf.model.impl.creation.BufferStructureBuilder;
import de.javagl.jgltf.model.impl.creation.BufferStructureGltfV2;
import de.javagl.jgltf.model.impl.creation.BufferStructures;
import de.javagl.jgltf.model.io.Buffers;
import de.javagl.jgltf.model.io.GltfModelWriter;
import de.javagl.jgltf.model.io.GltfReference;
import de.javagl.jgltf.model.io.GltfReferenceResolver;
import de.javagl.jgltf.model.io.IO;
import de.javagl.jgltf.model.io.UriResolvers;
import de.javagl.jgltf.model.io.v2.GltfAssetV2;
import editor.loaders.Cache;
import editor.model.RSMesh;
import editor.rs.Model;
import editor.util.ColorUtils;
import editor.util.buffer.IntBuffers;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import javafx.scene.paint.Color;

public class GltfExporterV2 {
   private TextureHandlerV2 textureHandler;
   private AnimationHandler animationHandler;
   private Model model;
   private Cache cache;
   private GlTF gltf;
   private BufferStructureBuilder bufferStructureBuilder;
   private int indicesComponentType = 5123;

   public static void main(String[] var0) throws IOException {
      GltfExporterV2 var1 = new GltfExporterV2();
      char var2 = '궜';
      Path var3 = Path.of("./" + var2 + ".dat");
      Model var4 = Model.decode(Files.readAllBytes(var3), -1);
      var1.setModel(var4);
      var1.setCache(new Cache());
      GltfAssetV2 var5 = var1.create(var4, Path.of("./" + var2 + "gltf.gltf").toUri());
      GltfModel var6 = GltfModels.create(var5);
      String var7 = "./" + var2 + "gltf.gltf";
      GltfModelWriter var8 = new GltfModelWriter();
      File var9 = new File(var7);
      File var10 = var9.getParentFile();
      if (var10 != null) {
         var10.mkdirs();
      }

      var8.writeEmbedded(var6, var9);
   }

   public GltfAssetV2 create(Model model, URI meshUri) throws IOException {
      URI baseUri = IO.getParent(meshUri);
      return this.convert(model, baseUri);
   }

   private static String stripFileNameExtension(String fileName) {
      int lastDotIndex = fileName.lastIndexOf(46);
      return lastDotIndex < 0 ? fileName : fileName.substring(0, lastDotIndex);
   }

   public GltfAssetV2 convert(Model model, URI baseUri) {
      RSMesh rsMesh = new RSMesh();
      Map<Integer, RSMesh> meshes = rsMesh.buildGroups(model);
      this.gltf = new GlTF();
      this.gltf.setAsset(this.createAsset());
      this.textureHandler = new TextureHandlerV2(this.gltf);
      this.bufferStructureBuilder = new BufferStructureBuilder();
      List<MeshPrimitive> meshPrimitives = this.createMeshPrimitives(meshes);
      int bufferCounter = this.bufferStructureBuilder.getNumBufferModels();
      String bufferName = "buffer" + bufferCounter;
      String uri = bufferName + ".bin";
      this.bufferStructureBuilder.createBufferModel(bufferName, uri);
      BufferStructure bufferStructure = this.bufferStructureBuilder.build();
      List<Accessor> accessors = BufferStructureGltfV2.createAccessors(bufferStructure);
      this.gltf.setAccessors(accessors);
      List<BufferView> bufferViews = BufferStructureGltfV2.createBufferViews(bufferStructure);
      this.gltf.setBufferViews(bufferViews);
      List<Buffer> buffers = BufferStructureGltfV2.createBuffers(bufferStructure);
      this.gltf.setBuffers(buffers);
      Mesh mesh = new Mesh();
      mesh.setPrimitives(meshPrimitives);
      int meshIndex = Optionals.of(this.gltf.getMeshes()).size();
      this.gltf.addMeshes(mesh);
      Node node = new Node();
      node.setMesh(meshIndex);
      int nodeIndex = Optionals.of(this.gltf.getNodes()).size();
      this.gltf.addNodes(node);
      Scene scene = new Scene();
      scene.setNodes(Collections.singletonList(nodeIndex));
      int sceneIndex = Optionals.of(this.gltf.getScenes()).size();
      this.gltf.addScenes(scene);
      this.gltf.setScene(sceneIndex);
      GltfAssetV2 gltfAsset = new GltfAssetV2(this.gltf, null);
      List<GltfReference> bufferReferences = gltfAsset.getBufferReferences();
      BufferStructures.resolve(bufferReferences, bufferStructure);
      if (baseUri != null) {
         Function<String, ByteBuffer> externalUriResolver = UriResolvers.createBaseUriResolver(baseUri);
         List<GltfReference> imageReferences = gltfAsset.getImageReferences();
         GltfReferenceResolver.resolveAll(imageReferences, externalUriResolver);
      }

      return gltfAsset;
   }

   private List<MeshPrimitive> createMeshPrimitives(Map<Integer, RSMesh> meshes) {
      List<MeshPrimitive> meshPrimitives = new ArrayList<>();
      int index = 0;

      for (Entry<Integer, RSMesh> entry : meshes.entrySet()) {
         int color = entry.getKey();
         RSMesh rsMesh = entry.getValue();
         String partName = "materialGroup_" + index;
         MeshPrimitive meshPrimitive = new MeshPrimitive();
         this.assignMaterial(meshPrimitive, color);
         meshPrimitive.setMode(4);
         int indicesAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
         this.bufferStructureBuilder
            .createAccessorModel(
               "indicesAccessor_" + indicesAccessorIndex, this.indicesComponentType, "SCALAR", createIndicesByteBuffer(rsMesh, this.indicesComponentType)
            );
         meshPrimitive.setIndices(indicesAccessorIndex);
         this.bufferStructureBuilder.createArrayElementBufferViewModel(partName + "_indices_bufferView");
         int positionsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
         FloatBuffer meshVertices = rsMesh.getVertices();
         this.bufferStructureBuilder
            .createAccessorModel("positionsAccessor_" + positionsAccessorIndex, 5126, "VEC3", Buffers.createByteBufferFrom(meshVertices));
         meshPrimitive.addAttributes("POSITION", positionsAccessorIndex);
         FloatBuffer texCoords = rsMesh.getTexCoords();
         if (texCoords.capacity() > 0) {
            int texCoordsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
            this.bufferStructureBuilder
               .createAccessorModel("texCoordsAccessor_" + texCoordsAccessorIndex, 5126, "VEC2", Buffers.createByteBufferFrom(texCoords));
            meshPrimitive.addAttributes("TEXCOORD_0", texCoordsAccessorIndex);
         }

         this.bufferStructureBuilder.createArrayBufferViewModel(partName + "_attributes_bufferView");
         meshPrimitives.add(meshPrimitive);
         index++;
      }

      return meshPrimitives;
   }

   private void assignMaterial(MeshPrimitive meshPrimitive, int color) {
      Material material = this.createMaterial(color);
      int materialIndex = Optionals.of(this.gltf.getMaterials()).size();
      this.gltf.addMaterials(material);
      meshPrimitive.setMaterial(materialIndex);
   }

   private Material createMaterialWithTexture(int var1) {
      String var2 = "file:textures/" + var1 + ".png";
      int var3 = this.textureHandler.getTextureIndex(var2);
      TextureInfo var4 = new TextureInfo();
      var4.setIndex(var3);
      MaterialPbrMetallicRoughness var5 = new MaterialPbrMetallicRoughness();
      var5.setBaseColorTexture(var4);
      var5.setMetallicFactor(0.0F);
      Material var6 = new Material();
      var6.setPbrMetallicRoughness(var5);
      return var6;
   }

   private Material createMaterial(int hsl) {
      if (hsl == 40) {
         return this.createMaterialWithTexture(hsl);
      }

      Color color = ColorUtils.hslToColor(hsl);
      Material material = this.createMaterialWithColor(0.75F, 0.75F, 0.75F);
      float r = (float)color.getRed();
      float g = (float)color.getGreen();
      float b = (float)color.getBlue();
      float opacity = (float)color.getOpacity();
      System.out.println("Assigned color " + r + ", " + g + ", " + b + ", " + opacity);
      if (opacity < 1.0F) {
         material.setAlphaMode("BLEND");
      }

      MaterialPbrMetallicRoughness pbr = material.getPbrMetallicRoughness();
      float[] baseColorFactor = new float[]{r, g, b, opacity};
      pbr.setBaseColorFactor(baseColorFactor);
      return material;
   }

   private Material createMaterialWithColor(float r, float g, float b) {
      MaterialPbrMetallicRoughness pbrMetallicRoughness = new MaterialPbrMetallicRoughness();
      float[] baseColorFactor = new float[]{r, g, b, 1.0F};
      pbrMetallicRoughness.setBaseColorFactor(baseColorFactor);
      pbrMetallicRoughness.setMetallicFactor(0.0F);
      Material material = new Material();
      material.setPbrMetallicRoughness(pbrMetallicRoughness);
      return material;
   }

   private static ByteBuffer createIndicesByteBuffer(RSMesh rsMesh, int indicesComponentType) {
      IntBuffer indices = rsMesh.getFaceVertexIndices();
      int indicesComponentSize = Accessors.getNumBytesForAccessorComponentType(indicesComponentType);
      return IntBuffers.convertToByteBuffer(indices, indicesComponentSize);
   }

   public Asset createAsset() {
      Asset var1 = new Asset();
      var1.setVersion("2.0");
      return var1;
   }

   public void setModel(Model model) {
      this.model = model;
   }

   public void setCache(Cache cache) {
      this.cache = cache;
   }
}
