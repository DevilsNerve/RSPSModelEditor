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
import de.javagl.jgltf.model.Accessors;
import de.javagl.jgltf.model.GltfConstants;
import de.javagl.jgltf.model.Optionals;
import de.javagl.jgltf.model.impl.creation.BufferStructure;
import de.javagl.jgltf.model.impl.creation.BufferStructureBuilder;
import de.javagl.jgltf.model.impl.creation.BufferStructureGltfV2;
import de.javagl.jgltf.model.impl.creation.BufferStructures;
import de.javagl.jgltf.model.io.Buffers;
import de.javagl.jgltf.model.io.GltfReference;
import de.javagl.jgltf.model.io.GltfReferenceResolver;
import de.javagl.jgltf.model.io.IO;
import de.javagl.jgltf.model.io.UriResolvers;
import de.javagl.jgltf.model.io.v2.GltfAssetV2;
import editor.math.Vector3f;
import editor.rs.Model;
import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

public class GltfExporter {
   private final Model model;
   private GlTF gltf;
   private BufferStructureBuilder bufferStructureBuilder;
   private int indicesComponentType = 5123;

   public GltfExporter(Model model) {
      this.model = model;
      this.setIndicesComponentType(5123);
   }

   public void setIndicesComponentType(int indicesComponentType) {
      List<Integer> validTypes = Arrays.asList(5121, 5123, 5125);
      if (!validTypes.contains(indicesComponentType)) {
         throw new IllegalArgumentException(
            "The indices component type must be GL_UNSIGNED_BYTE,GL_UNSIGNED_SHORT or GL_UNSIGNED_INT, but is " + GltfConstants.stringFor(indicesComponentType)
         );
      }

      this.indicesComponentType = indicesComponentType;
   }

   public static void main(String[] args) throws IOException {
      Path path = Path.of("./9638.dat");
      Model model = Model.decode(Files.readAllBytes(path), -1);
      new GltfExporter(model).create(path.toUri());
   }

   public GltfAssetV2 create(URI uri) {
      URI baseUri = IO.getParent(uri);
      return this.convert(baseUri);
   }

   public GltfAssetV2 convert(URI baseUri) {
      this.gltf = new GlTF();
      this.gltf.setAsset(createAsset());
      this.bufferStructureBuilder = new BufferStructureBuilder();
      List<MeshPrimitive> meshPrimitives = List.of(this.createMeshPrimitive(this.model, "_part_1"));
      BufferStructure bufferStructure = this.bufferStructureBuilder.build();
      int bufferCounter = this.bufferStructureBuilder.getNumBufferModels();
      String bufferName = "buffer" + bufferCounter;
      String uri = bufferName + ".bin";
      this.bufferStructureBuilder.createBufferModel(bufferName, uri);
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

   private void assignDefaultMaterial(Iterable<? extends MeshPrimitive> meshPrimitives, boolean withNormals) {
      Material material = this.createMaterialWithColor(withNormals, 0.75F, 0.75F, 0.75F);
      int materialIndex = Optionals.of(this.gltf.getMaterials()).size();
      this.gltf.addMaterials(material);

      for (MeshPrimitive meshPrimitive : meshPrimitives) {
         meshPrimitive.setMaterial(materialIndex);
      }
   }

   private MeshPrimitive createMeshPrimitive(Model part, String partName) {
      MeshPrimitive meshPrimitive = new MeshPrimitive();
      meshPrimitive.setMode(4);
      int indicesAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
      this.bufferStructureBuilder
         .createAccessorModel(
            "indicesAccessor_" + indicesAccessorIndex, this.indicesComponentType, "SCALAR", createIndicesByteBuffer(part, this.indicesComponentType)
         );
      meshPrimitive.setIndices(indicesAccessorIndex);
      this.bufferStructureBuilder.createArrayElementBufferViewModel(partName + "_indices_bufferView");
      int positionsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
      FloatBuffer objVertices = getVertices(part);
      this.bufferStructureBuilder.createAccessorModel("positionsAccessor_" + positionsAccessorIndex, 5126, "VEC3", Buffers.createByteBufferFrom(objVertices));
      meshPrimitive.addAttributes("POSITION", positionsAccessorIndex);
      boolean flipY = true;
      FloatBuffer objTexCoords = this.getTexCoords(part, 2, flipY);
      if (objTexCoords.capacity() > 0) {
         int texCoordsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
         this.bufferStructureBuilder
            .createAccessorModel("texCoordsAccessor_" + texCoordsAccessorIndex, 5126, "VEC2", Buffers.createByteBufferFrom(objTexCoords));
         meshPrimitive.addAttributes("TEXCOORD_0", texCoordsAccessorIndex);
      }

      FloatBuffer objNormals = this.getNormals(part);
      if (objNormals.capacity() > 0) {
         int normalsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
         this.bufferStructureBuilder.createAccessorModel("normalsAccessor_" + normalsAccessorIndex, 5126, "VEC3", Buffers.createByteBufferFrom(objNormals));
         meshPrimitive.addAttributes("NORMAL", normalsAccessorIndex);
      }

      this.bufferStructureBuilder.createArrayBufferViewModel(partName + "_attributes_bufferView");
      return meshPrimitive;
   }

   private FloatBuffer getTexCoords(Model model, int p, boolean b) {
      return createDirectFloatBuffer(0);
   }

   private FloatBuffer getNormals(Model model) {
      return createDirectFloatBuffer(0);
   }

   private static ByteBuffer createIndicesByteBuffer(Model obj, int indicesComponentType) {
      int numVerticesPerFace = 3;
      IntBuffer objIndices = getFaceVertexIndices(obj, numVerticesPerFace);
      int indicesComponentSize = Accessors.getNumBytesForAccessorComponentType(indicesComponentType);
      return convertToByteBuffer(objIndices, indicesComponentSize);
   }

   public static ByteBuffer convertToByteBuffer(IntBuffer inputBuffer, int elementSize) {
      switch (elementSize) {
         case 1:
            return Buffers.castToByteBuffer(inputBuffer);
         case 2:
            return Buffers.castToShortByteBuffer(inputBuffer);
         case 3:
         default:
            throw new IllegalArgumentException("The elementSize must be 1, 2 or 4, but is " + elementSize);
         case 4:
            return Buffers.createByteBufferFrom(inputBuffer);
      }
   }

   public static FloatBuffer getVertices(Model model) {
      FloatBuffer buffer = createDirectFloatBuffer(model.vertexCount * 3);
      getVertices(model, buffer);
      buffer.position(0);
      return buffer;
   }

   public static void getFaceVertexIndices(Model model, IntBuffer target) {
      for (int i = 0; i < model.triangleCount; i++) {
         target.put(model.faceIndicesA[i]);
         target.put(model.faceIndicesB[i]);
         target.put(model.faceIndicesC[i]);
      }
   }

   public static IntBuffer getFaceVertexIndices(Model model, int numVerticesPerFace) {
      IntBuffer buffer = createDirectIntBuffer(model.triangleCount * numVerticesPerFace);
      getFaceVertexIndices(model, buffer);
      buffer.position(0);
      return buffer;
   }

   private static IntBuffer createDirectIntBuffer(int size) {
      return ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asIntBuffer();
   }

   public static void getVertices(Model model, FloatBuffer target) {
      for (int i = 0; i < model.vertexCount; i++) {
         Vector3f tuple = new Vector3f(model.verticesXCoordinate[i], model.verticesYCoordinate[i], model.verticesZCoordinate[i]);
         target.put(tuple.getX());
         target.put(tuple.getY());
         target.put(tuple.getZ());
      }
   }

   private static FloatBuffer createDirectFloatBuffer(int size) {
      return ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
   }

   private void assignRandomColorMaterials(Iterable<? extends MeshPrimitive> meshPrimitives, boolean withNormals) {
      Random random = new Random(0L);

      for (MeshPrimitive meshPrimitive : meshPrimitives) {
         float r = random.nextFloat();
         float g = random.nextFloat();
         float b = random.nextFloat();
         Material material = this.createMaterialWithColor(withNormals, r, g, b);
         int materialIndex = Optionals.of(this.gltf.getMaterials()).size();
         this.gltf.addMaterials(material);
         meshPrimitive.setMaterial(materialIndex);
      }
   }

   Material createMaterialWithColor(boolean withNormals, float r, float g, float b) {
      MaterialPbrMetallicRoughness pbrMetallicRoughness = new MaterialPbrMetallicRoughness();
      float[] baseColorFactor = new float[]{r, g, b, 1.0F};
      pbrMetallicRoughness.setBaseColorFactor(baseColorFactor);
      pbrMetallicRoughness.setMetallicFactor(0.0F);
      Material material = new Material();
      material.setPbrMetallicRoughness(pbrMetallicRoughness);
      return material;
   }

   private static Asset createAsset() {
      Asset asset = new Asset();
      asset.setGenerator("RS to glTF");
      asset.setVersion("2.0");
      return asset;
   }

   private static String stripFileNameExtension(String fileName) {
      int lastDotIndex = fileName.lastIndexOf(46);
      return lastDotIndex < 0 ? fileName : fileName.substring(0, lastDotIndex);
   }
}
