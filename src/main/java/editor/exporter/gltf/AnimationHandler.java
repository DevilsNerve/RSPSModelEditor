package editor.exporter.gltf;

import de.javagl.jgltf.impl.v2.GlTF;
import de.javagl.jgltf.impl.v2.MeshPrimitive;
import de.javagl.jgltf.impl.v2.Skin;
import de.javagl.jgltf.model.impl.creation.BufferStructureBuilder;
import de.javagl.jgltf.model.io.Buffers;
import editor.loaders.Cache;
import editor.loaders.SeqDefinition;
import editor.loaders.SeqFrame;
import editor.math.Vector3i;
import editor.model.RSMesh;
import editor.model.RSSkin;
import editor.model.Skeleton;
import editor.model.animation.BoneTransform;
import editor.model.animation.TransformType;
import editor.model.definition.SeqDefs;
import editor.model.definition.SeqFrameDefs;
import editor.rs.Model;
import editor.util.buffer.ByteBufferUtils;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class AnimationHandler {
   private final GlTF gltf;
   private final Cache cache;
   private final Model model;
   private final BufferStructureBuilder bufferStructureBuilder;
   private final MeshPrimitive meshPrimitive;
   private final RSMesh rsMesh;
   private final RSSkin rsSkin;
   private final Skeleton skeleton;

   public AnimationHandler(GlTF gltf, Cache cache, BufferStructureBuilder bufferStructureBuilder, MeshPrimitive meshPrimitive, RSMesh rsMesh, Model model) {
      this.gltf = gltf;
      this.cache = cache;
      this.model = model;
      this.bufferStructureBuilder = bufferStructureBuilder;
      this.meshPrimitive = meshPrimitive;
      this.rsMesh = rsMesh;
      this.skeleton = new Skeleton(model);
      this.rsSkin = new RSSkin(this.skeleton);
   }

   public void init() {
      SeqDefs seqDefs = SeqDefs.load(this.cache);
      SeqFrameDefs seqFrameDefs = SeqFrameDefs.load(this.cache);
      SeqDefinition seqDefinition = seqDefs.getDefinitions()[5481];
      int[] frameIds = seqDefinition.getFrameIDs();
      List<Matrix4f> inverseBindMatrices = new ArrayList<>();

      for (int frameId : frameIds) {
         SeqFrame frame = seqFrameDefs.forID(frameId);

         for (int i = 0; i < frame.getGroupCount(); i++) {
            int group = frame.getGroups()[i];
            int type = frame.getTransform().getTypes()[group];
            int[] labels = frame.getTransform().getGroupLabels()[group];
            int x = frame.getXModifier()[i];
            int y = frame.getYModifier()[i];
            int z = frame.getZModifier()[i];
            Vector3f finalPosition = new Vector3f(x, y, z);
            Matrix4f inverseBindMatrix = new Matrix4f().translate(finalPosition).invert();
            inverseBindMatrices.add(inverseBindMatrix);
         }
      }

      this.createBones(inverseBindMatrices);
   }

   public static void main(String[] var0) throws IOException {
      short var1 = 28299;
      Path var2 = Path.of("./" + var1 + ".dat");
      Model var3 = Model.decode(Files.readAllBytes(var2), -1);
      Skeleton var4 = new Skeleton(var3);
      new RSSkin(var4);
      Cache var6 = new Cache();
      SeqDefs var7 = SeqDefs.load(var6);
      SeqFrameDefs var8 = SeqFrameDefs.load(var6);
      SeqDefinition var9 = var7.getDefinitions()[5481];
      System.out.println("-".repeat(100));
      int[] var10 = var9.getFrameIDs();
      HashSet var11 = new HashSet();
      int var12 = 0;

      for (int var16 : var10) {
         SeqFrame var17 = var8.forID(var16);

         for (int var18 = 0; var18 < var17.getGroupCount(); var18++) {
            int var19 = var17.getGroups()[var18];
            int var20 = var17.getTransform().getTypes()[var19];
            int[] var21 = var17.getTransform().getGroupLabels()[var19];
            int var22 = var17.getXModifier()[var18];
            int var23 = var17.getYModifier()[var18];
            int var24 = var17.getZModifier()[var18];
            if (var21.length != 0) {
               BoneTransform var25 = new BoneTransform();
               var25.set(var12, TransformType.getByValue(var20), new Vector3i(var22, var23, var24), var21);
               var11.add(var25);
               var12++;
            }
         }
      }

      for (BoneTransform var28 : var11) {
         Set var30 = Arrays.stream(var28.getLabels()).boxed().collect(Collectors.toSet());

         for (BoneTransform var33 : var11) {
            if (!var28.equals(var33)) {
               Set var34 = Arrays.stream(var33.getLabels()).boxed().collect(Collectors.toSet());
               if (var30.containsAll(var34)) {
                  var28.addChild(var33);
               }
            }
         }
      }

      int var27 = (int)var11.stream().mapToInt(t -> t.getChildren().size()).count();
      int var29 = (int)var11.stream().mapToInt(t -> t.getChildren().size()).filter(x -> x > 75).count();
      List var31 = var11.stream()
         .sorted(Collections.reverseOrder(Comparator.comparingInt(t -> t.getChildren().size())))
         .limit(10L)
         .collect(Collectors.toList());
      var31.forEach(t -> System.out.println(t.getChildren().size()));
   }

   private void createBones(List<Matrix4f> inverseBindMatrices) {
      int jointsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
      this.bufferStructureBuilder
         .createAccessorModel("jointsAccessor_" + jointsAccessorIndex, 5121, "VEC4", Buffers.createByteBufferFrom(this.rsMesh.getJoints()));
      this.meshPrimitive.addAttributes("JOINTS_0", jointsAccessorIndex);
      int weightsAccessorIndex = this.bufferStructureBuilder.getNumAccessorModels();
      this.bufferStructureBuilder
         .createAccessorModel("weightsAccessor_" + weightsAccessorIndex, 5126, "VEC4", Buffers.createByteBufferFrom(this.rsMesh.getWeights()));
      this.meshPrimitive.addAttributes("WEIGHTS_0", weightsAccessorIndex);
      Skin skin = new Skin();
      skin.addJoints(0);
      skin.setInverseBindMatrices(0);
      this.getMatrix(inverseBindMatrices);
      this.gltf.addSkins(skin);
      System.out.println("Wrote");
   }

   private FloatBuffer getMatrix(List<Matrix4f> matrices) {
      FloatBuffer buffer = ByteBufferUtils.createDirectFloatBuffer(matrices.size() * 64);
      matrices.forEach(matrix -> matrix.get(buffer));
      return buffer;
   }
}
