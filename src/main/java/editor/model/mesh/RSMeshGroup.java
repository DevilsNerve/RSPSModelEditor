package editor.model.mesh;

import editor.camera.OrbitCamera;
import editor.loaders.SeqDefinition;
import editor.loaders.SeqFrame;
import editor.loaders.SeqTransform;
import editor.math.Vector3i;
import editor.model.EditMode;
import editor.model.IndexedCircularFifoQueue;
import editor.model.InformativeTriangle;
import editor.model.MaskedMaterial;
import editor.model.MaterialEditMode;
import editor.model.RSMaterial;
import editor.model.RSSkin;
import editor.model.Saveable;
import editor.model.SelectedVertexWrapper;
import editor.model.Skeleton;
import editor.model.TextureInfo;
import editor.model.TriMesh;
import editor.model.Triangle;
import editor.model.TriangleMaterial;
import editor.model.TriangleMaterialCoordinate;
import editor.model.TriangleUV;
import editor.model.VertexWeight;
import editor.model.animation.BoneTransform;
import editor.model.animation.TransformType;
import editor.model.definition.NPCDefs;
import editor.model.definition.SeqDefs;
import editor.model.definition.SeqFrameDefs;
import editor.model.texture.TextureAnimationDirection;
import editor.model.texture.TexturePoint;
import editor.model.texture.TextureWrapper;
import editor.rs.Model;
import editor.scenes.StageManager;
import editor.user.UserPreferences;
import editor.util.ColorUtils;
import editor.util.Perspective;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Point2D;
import javafx.geometry.Point3D;
import javafx.scene.DepthTest;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.paint.Material;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.DrawMode;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Scale;
import javafx.util.Duration;
import javax.imageio.ImageIO;
import one.util.streamex.EntryStream;
import one.util.streamex.IntStreamEx;
import one.util.streamex.StreamEx;
import org.apache.commons.lang3.ArrayUtils;
import org.fxyz3d.shapes.composites.PolyLine3D;
import org.fxyz3d.shapes.primitives.FrustumMesh;

public class RSMeshGroup {
   private Model model;
   private Skeleton skeleton;
   private RSSkin rsSkin;
   private List<TextureWrapper> textures;
   public final float MODEL_SCALE = 0.03F;
   private List<InformativeTriangle> triangles = new ArrayList<>();
   private List<InformativeTriangle> originalTriangles = new ArrayList<>();
   private final PhongMaterial SELECTED_MATERIAL = new PhongMaterial(Color.CYAN);
   private final Map<Integer, RSTriangleMeshView> meshes = new HashMap<>();
   private RSTriangleMeshView meshView;
   private RSTriangleMeshView lastHoveredMesh = null;
   private final editor.SharedProperties sharedProperties;
   private Group scene;
   private OrbitCamera camera;
   private final StageManager stageManager;
   private final NPCDefs npcDefs;
   private final SeqDefs seqDefs;
   private final SeqFrameDefs seqFrameDefs;
   private final IndexedCircularFifoQueue<Saveable> savedMeshes = new IndexedCircularFifoQueue<>(100);
   int cycle = 0;
   int frames = 0;
   int current = 0;
   private int transformX = 0;
   private int transformY = 0;
   private int transformZ = 0;
   int id = 1314;
   private AnimationTimer animator;
   int frameId = 0;
   int i = 0;
   public static final int TYPE_BONE = 0;
   public static final int TYPE_POSITION = 1;
   public static final int TYPE_ROTATION = 2;
   public static final int TYPE_SCALE = 3;
   public static final int TYPE_ALPHA = 5;
   public static boolean debug = false;
   private final Color SELECTED_COLOR = Color.GREEN;
   private Timeline timeline;
   private static final String[] PARTICLE_COLOR_MAP = new String[]{
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236",
      "#b23636",
      "#b27436",
      "#b2b236",
      "#74b236",
      "#36b236"
   };

   public RSMeshGroup(
      Model model,
      List<TextureWrapper> textures,
      editor.SharedProperties sharedProperties,
      StageManager stageManager,
      SeqDefs seqDefs,
      SeqFrameDefs seqFrameDefs,
      NPCDefs npcDefs
   ) {
      this.model = model;
      this.textures = textures;
      this.sharedProperties = sharedProperties;
      this.stageManager = stageManager;
      this.seqFrameDefs = seqFrameDefs;
      this.seqDefs = seqDefs;
      this.npcDefs = npcDefs;
      this.skeleton = new Skeleton(model);
      this.rsSkin = new RSSkin(this.skeleton);
   }

   public void setWeights() {
      if (this.model.vertexWeights != null) {
         Set<Integer> weights = Arrays.stream(this.model.vertexWeights).boxed().collect(Collectors.toCollection(TreeSet::new));
         this.sharedProperties.getWeightProperty().set(FXCollections.observableArrayList(weights));
      } else {
         this.sharedProperties.getWeightProperty().set(FXCollections.emptyObservableList());
      }
   }

   public void buildAMesh() {
      this.model.computeUVCoordinates();
      Map<Vector3i, InformativeTriangle> map = IntStream.range(0, this.model.triangleCount)
         .mapToObj(
            facex -> {
               boolean texturedx = this.model.triangleInfo != null && this.model.triangleInfo[facex] >= 2;
               int faceAx = this.model.faceIndicesA[facex];
               int faceBx = this.model.faceIndicesB[facex];
               int faceCx = this.model.faceIndicesC[facex];
               Point3D a = new Point3D(this.model.verticesXCoordinate[faceAx], this.model.verticesYCoordinate[faceAx], this.model.verticesZCoordinate[faceAx]);
               Point3D b = new Point3D(this.model.verticesXCoordinate[faceBx], this.model.verticesYCoordinate[faceBx], this.model.verticesZCoordinate[faceBx]);
               Point3D c = new Point3D(this.model.verticesXCoordinate[faceCx], this.model.verticesYCoordinate[faceCx], this.model.verticesZCoordinate[faceCx]);
               TriangleUV uv;
               if (texturedx) {
                  uv = new TriangleUV(
                     this.model.textureUCoordinates[facex][0],
                     this.model.textureUCoordinates[facex][1],
                     this.model.textureUCoordinates[facex][2],
                     this.model.textureVCoordinates[facex][0],
                     this.model.textureVCoordinates[facex][1],
                     this.model.textureVCoordinates[facex][2]
                  );
               } else {
                  uv = new TriangleUV(0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F);
               }

               InformativeTriangle triangle = new InformativeTriangle(a, b, c, facex, faceAx, faceBx, faceCx, uv);
               return new SimpleEntry<>(new Vector3i(faceAx, faceBx, faceCx), triangle);
            }
         )
         .collect(Collectors.toMap(Entry::getKey, Entry::getValue));
      new HashMap();

      for (int face = 0; face < this.model.triangleCount; face++) {
         int faceA = this.model.faceIndicesA[face];
         int faceB = this.model.faceIndicesB[face];
         int faceC = this.model.faceIndicesC[face];
         Vector3i f = new Vector3i(faceA, faceB, faceC);
         boolean textured = this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2;
         if (!textured) {
            map.remove(f);
            this.model.verticesXCoordinate = ArrayUtils.remove(this.model.verticesXCoordinate, faceA);
            this.model.verticesXCoordinate = ArrayUtils.remove(this.model.verticesXCoordinate, faceB);
            this.model.verticesXCoordinate = ArrayUtils.remove(this.model.verticesXCoordinate, faceC);
            this.model.verticesYCoordinate = ArrayUtils.remove(this.model.verticesYCoordinate, faceA);
            this.model.verticesYCoordinate = ArrayUtils.remove(this.model.verticesYCoordinate, faceB);
            this.model.verticesYCoordinate = ArrayUtils.remove(this.model.verticesYCoordinate, faceC);
            this.model.verticesZCoordinate = ArrayUtils.remove(this.model.verticesZCoordinate, faceA);
            this.model.verticesZCoordinate = ArrayUtils.remove(this.model.verticesZCoordinate, faceB);
            this.model.verticesZCoordinate = ArrayUtils.remove(this.model.verticesZCoordinate, faceC);
         }
      }

      System.out.println(map.keySet().size());
      System.out.println(this.model.verticesXCoordinate.length);
   }

   public void computeProperIndices() {
      new HashMap();
      new ArrayList();

      for (int i = 0; i < this.model.triangleCount; i++) {
         int faceA = this.model.faceIndicesA[i];
         int faceB = this.model.faceIndicesB[i];
         int faceC = this.model.faceIndicesC[i];
         Vector3i v1 = new Vector3i(this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]);
         Vector3i v2 = new Vector3i(this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]);
         Vector3i v3 = new Vector3i(this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]);
         new Triangle(v1, v2, v3);
      }
   }

   public void computeIndices() {
      Map<Vector3i, Integer> map = new HashMap<>();
      List<Integer> indices = new ArrayList<>();
      int index = 0;

      for (Vector3i vertex : (List)IntStream.range(0, this.model.triangleCount).mapToObj(i -> {
         int faceA = this.model.faceIndicesA[i];
         int faceB = this.model.faceIndicesB[i];
         int faceC = this.model.faceIndicesC[i];
         Vector3i a = new Vector3i(this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]);
         Vector3i b = new Vector3i(this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]);
         Vector3i c = new Vector3i(this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]);
         return List.of(a, b, c);
      }).flatMap(Collection::stream).collect(Collectors.toList())) {
         if (map.containsKey(vertex)) {
            int existingIndex = map.get(vertex);
            indices.add(existingIndex);
         } else {
            map.put(vertex, index);
            indices.add(index);
            index++;
         }
      }

      System.out.println(map);
      System.out.println(indices);
   }

   public List<TriMesh> buildTest(Model model) {
      Map<Vector3i, Integer> newVertices = new LinkedHashMap<>();
      List<Vector3i> newIndices = new ArrayList<>();
      List<Integer> triangleIndices = new ArrayList<>();
      SimpleIntegerProperty counter = new SimpleIntegerProperty();
      List<TriMesh> result = new ArrayList<>();
      Set<RSMaterial> materials = IntStreamEx.range(model.triangleCount)
         .mapToObj(i -> new RSMaterial(model.triangleColors[i], model.triangleAlpha == null ? 255 : model.triangleAlpha[i], model.triangleColors[i] == 40))
         .toSet();
      materials.forEach(material -> {
         for (int i = 0; i < model.triangleCount; i++) {
            int c = model.triangleColors[i];
            if (material.id() == c) {
               int v1X = model.verticesXCoordinate[model.faceIndicesA[i]];
               int v1Y = model.verticesYCoordinate[model.faceIndicesA[i]];
               int v1Z = model.verticesZCoordinate[model.faceIndicesA[i]];
               int v2X = model.verticesXCoordinate[model.faceIndicesB[i]];
               int v2Y = model.verticesYCoordinate[model.faceIndicesB[i]];
               int v2Z = model.verticesZCoordinate[model.faceIndicesB[i]];
               int v3X = model.verticesXCoordinate[model.faceIndicesC[i]];
               int v3Y = model.verticesYCoordinate[model.faceIndicesC[i]];
               int v3Z = model.verticesZCoordinate[model.faceIndicesC[i]];
               int newA = this.getNewIndex(new Vector3i(v1X, v1Y, v1Z), newVertices, counter);
               int newB = this.getNewIndex(new Vector3i(v2X, v2Y, v2Z), newVertices, counter);
               int newC = this.getNewIndex(new Vector3i(v3X, v3Y, v3Z), newVertices, counter);
               Vector3i newIndex = new Vector3i(newA, newB, newC);
               newIndices.add(newIndex);
               triangleIndices.add(i);
            }
         }

         TriMesh mesh = new TriMesh(new ArrayList<>(newVertices.keySet()), new ArrayList<>(newIndices), new ArrayList<>(triangleIndices));
         result.add(mesh);
         newVertices.clear();
         newIndices.clear();
         triangleIndices.clear();
         counter.set(0);
      });
      return result;
   }

   private int getNewIndex(Vector3i vertex, Map<Vector3i, Integer> newVertices, SimpleIntegerProperty counter) {
      int idx = newVertices.getOrDefault(vertex, -1);
      if (idx == -1) {
         newVertices.put(vertex, counter.get());
         counter.set(counter.get() + 1);
         return newVertices.get(vertex);
      } else {
         return idx;
      }
   }

   public void buildAsOneMesh() {
      this.model.computeUVCoordinates();
      RSTriangleMesh mesh = new RSTriangleMesh();
      if (this.model.triangleInfo == null) {
         this.model.triangleInfo = new int[this.model.triangleCount];
      }

      List<Color> colors = IntStream.range(0, this.model.triangleCount)
         .filter(i -> this.model.triangleInfo[i] < 2)
         .mapToObj(i -> ColorUtils.hslToColor(this.model.triangleColors[i]))
         .collect(Collectors.toList());
      List<TextureWrapper> textures = IntStream.range(0, this.model.triangleCount)
         .filter(i -> this.model.triangleInfo[i] >= 2)
         .mapToObj(i -> this.getTextures().get(this.model.triangleColors[i]))
         .distinct()
         .collect(Collectors.toList());
      List<Float> vCoordinates = new ArrayList<>(this.model.triangleCount);

      for (int i = 0; i < this.model.triangleCount; i++) {
         if (this.model.textureVCoordinates[i] != null) {
            vCoordinates.add(this.model.textureVCoordinates[i][0]);
            vCoordinates.add(this.model.textureVCoordinates[i][1]);
            vCoordinates.add(this.model.textureVCoordinates[i][2]);
         }
      }

      float minV = vCoordinates.stream().min(Comparator.naturalOrder()).map(vx -> (float)Math.floor(vx.floatValue())).orElse(-1.0F);
      float maxV = vCoordinates.stream().max(Comparator.naturalOrder()).map(vx -> (float)Math.ceil(vx.floatValue())).orElse(-1.0F);
      int copies = (int)(Math.abs(maxV) + Math.abs(minV));
      System.out.println("Copies = " + copies + " for " + minV + ", " + maxV);
      int width = 128;
      int rows = Math.max(1, colors.size() > width && colors.size() % width != 0 ? colors.size() / width + 1 : colors.size() / width);
      if (colors.size() == 0) {
         rows = 0;
      }

      WritableImage atlas = new WritableImage(width, rows + textures.size() * 128 * copies);
      int colorIdx = 0;
      int remaining = colors.size();
      int col = Math.min(Math.max(1, colors.size()), width);

      for (int i = 0; i < rows * col; i++) {
         atlas.getPixelWriter().setColor(i % col, i / col, colors.get(colorIdx++));
         if (--remaining <= 0) {
            break;
         }
      }

      int heightOff = rows;

      for (TextureWrapper texture : textures) {
         Image image = texture.getImage();
         int texWidth = (int)image.getWidth();
         int texHeight = (int)image.getHeight();

         for (int i = 0; i < copies; i++) {
            for (int j = 0; j < texWidth; j++) {
               for (int k = 0; k < texHeight; k++) {
                  Color colorToWrite = image.getPixelReader().getColor(j, k);
                  int y = i * texHeight + k;
                  atlas.getPixelWriter().setColor(j, y + heightOff, colorToWrite);
               }
            }
         }

         heightOff += 384;
      }

      try {
         ImageIO.write(SwingFXUtils.fromFXImage(atlas, null), "png", new File("./palette.png"));
      } catch (IOException e) {
         e.printStackTrace();
      }

      int idx = 0;
      List<Integer> texturedIndices = IntStream.range(0, this.model.triangleCount)
         .boxed()
         .filter(i -> this.model.triangleInfo[i] >= 2)
         .collect(Collectors.toList());
      List<Integer> indices = IntStream.range(0, this.model.triangleCount)
         .boxed()
         .sorted(Comparator.comparing(i -> this.model.triangleInfo[i] >= 2))
         .collect(Collectors.toList());

      for (int i = 0; i < this.model.triangleCount; i++) {
         int faceA = this.model.faceIndicesA[i];
         int faceB = this.model.faceIndicesB[i];
         int faceC = this.model.faceIndicesC[i];
         int vertexIndex1 = mesh.addVertex(
            faceA, this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]
         );
         int vertexIndex2 = mesh.addVertex(
            faceB, this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]
         );
         int vertexIndex3 = mesh.addVertex(
            faceC, this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]
         );
         mesh.addTriangle(i);
         if (this.model.triangleInfo[i] >= 2) {
            float u1 = this.model.textureUCoordinates[i][0];
            float u2 = this.model.textureUCoordinates[i][1];
            float u3 = this.model.textureUCoordinates[i][2];
            float v1 = this.model.textureVCoordinates[i][0];
            float v2 = this.model.textureVCoordinates[i][1];
            float v3 = this.model.textureVCoordinates[i][2];
            v1 = (v1 + minV) / (maxV - minV);
            v2 = (v2 + minV) / (maxV - minV);
            v3 = (v3 + minV) / (maxV - minV);
            int texIndex1 = mesh.addUV(u1, v1);
            int texIndex2 = mesh.addUV(u2, v2);
            int texIndex3 = mesh.addUV(u3, v3);
            mesh.getFaces().addAll(new int[]{vertexIndex1, texIndex1, vertexIndex2, texIndex2, vertexIndex3, texIndex3});
         } else {
            float u = (idx % width + 0.5F) / width;
            float v = (idx / width + 0.5F) / (float)atlas.getHeight();
            int texIndex1 = mesh.addUV(u, v);
            int texIndex2 = mesh.addUV(u, v);
            int texIndex3 = mesh.addUV(u, v);
            mesh.getFaces().addAll(new int[]{vertexIndex1, texIndex1, vertexIndex2, texIndex2, vertexIndex3, texIndex3});
            idx++;
         }
      }

      RSTriangleMeshView view = new RSTriangleMeshView(mesh);
      PhongMaterial mat = new PhongMaterial();
      mat.setDiffuseMap(atlas);
      view.setMaterial(mat);
      view.getTransforms().add(new Scale(0.03F, 0.03F, 0.03F));
      view.drawModeProperty().bind(Bindings.when(this.sharedProperties.getWireframeProperty()).then(DrawMode.LINE).otherwise(DrawMode.FILL));
      view.setDepthTest(DepthTest.ENABLE);
      view.setCullFace(CullFace.BACK);
      view.setOnMouseClicked(event -> this.animate(5481));
      this.meshView = view;
   }

   private void renderHierarchy() {
      this.removeNodes("vertexgroupsphere");
      List<BoneTransform> transforms = this.skeleton.buildHierarchy(this.seqDefs.getDefinitions()[5481], this.seqFrameDefs, 9999);
      Color parentColor = Color.YELLOW;
      Color childColor = Color.PURPLE;
      float parentScale = 4.0F;
      float childScale = 2.0F;
      transforms.forEach(parent -> {
         if (parent.getType() == TransformType.ORIGIN && parent.getLabels().length > 0) {
            int[] indices = this.skeleton.getVertexGroup(parent.getLabels()[0]);
            if (indices != null && indices.length > 0) {
               int index = indices[0];
               Point3D point = new Point3D(this.model.verticesXCoordinate[index], this.model.verticesYCoordinate[index], this.model.verticesZCoordinate[index]);
               this.renderSphere(parent, point, 5.0, Color.GREEN);
            }
         }

         parent.getChildren().forEach(child -> {
            if (child.getType() == TransformType.ORIGIN) {
            }
         });
      });
   }

   public void renderVertexGroups(int animationId) {
      List<List<Point3D>> pointList = new ArrayList<>();
      SeqDefinition seqDefinition = this.seqDefs.getDefinitions()[animationId];
      int[] frameIds = seqDefinition.getFrameIDs();

      for (int frameId : frameIds) {
         SeqFrame frame = this.seqFrameDefs.forID(frameId);

         for (int i = 0; i < frame.getGroupCount(); i++) {
            int group = frame.getGroups()[i];
            int[] labels = frame.getTransform().getGroupLabels()[group];

            for (int label : labels) {
               if (this.skeleton.getVertexGroup(label) != null) {
                  List<Point3D> points = new ArrayList<>();

                  for (int vertex : this.skeleton.getVertexGroup(label)) {
                     Point3D point = new Point3D(
                        this.model.verticesXCoordinate[vertex], this.model.verticesYCoordinate[vertex], this.model.verticesZCoordinate[vertex]
                     );
                     points.add(point);
                  }

                  pointList.add(points);
               }
            }
         }
      }

      for (int i = 0; i < pointList.size(); i++) {
         for (Point3D point : pointList.get(i)) {
            Sphere sphere = new Sphere(0.03749999916180968);
            sphere.setTranslateX(point.getX() * 0.03F);
            sphere.setTranslateY(point.getY() * 0.03F);
            sphere.setTranslateZ(point.getZ() * 0.03F);
            PhongMaterial material = new PhongMaterial(Color.hsb(Math.random() * 360.0, 1.0, 1.0));
            sphere.setMaterial(material);
            this.scene.getChildren().add(sphere);
         }
      }
   }

   public void renderVertexGroup(int[] labels, Color color, float scale) {
      System.out.println("Rendering " + labels.length);
      List<List<Point3D>> pointList = new ArrayList<>();

      for (int label : labels) {
         if (this.skeleton.getVertexGroup(label) != null) {
            List<Point3D> points = new ArrayList<>();

            for (int vertex : this.skeleton.getVertexGroup(label)) {
               Point3D point = new Point3D(
                  this.model.verticesXCoordinate[vertex], this.model.verticesYCoordinate[vertex], this.model.verticesZCoordinate[vertex]
               );
               points.add(point);
            }

            pointList.add(points);
         }
      }

      for (List<Point3D> points : pointList) {
         PhongMaterial material = new PhongMaterial(color);

         for (Point3D point : points) {
            Sphere sphere = new Sphere(0.03F * scale);
            sphere.setTranslateX(point.getX() * 0.03F);
            sphere.setTranslateY(point.getY() * 0.03F);
            sphere.setTranslateZ(point.getZ() * 0.03F);
            sphere.setMaterial(material);
            sphere.setId("vertexgroupsphere");
            this.scene.getChildren().addAll(new Node[]{sphere});
         }
      }
   }

   private void renderLine(Point3D parent, Point3D child) {
      FrustumMesh line3D = new FrustumMesh(
         0.02,
         0.02,
         1.0,
         0,
         new org.fxyz3d.geometry.Point3D(parent.getX(), parent.getY(), parent.getZ()),
         new org.fxyz3d.geometry.Point3D(child.getX(), child.getY(), child.getZ())
      );
      this.scene.getChildren().add(line3D);
   }

   private void renderSphere(BoneTransform parent, Point3D point, double scale, Color color) {
      Sphere sphere = new Sphere(0.03F * scale);
      sphere.setTranslateX(point.getX() * 0.03F);
      sphere.setTranslateY(point.getY() * 0.03F);
      sphere.setTranslateZ(point.getZ() * 0.03F);
      sphere.setMaterial(new PhongMaterial(color));
      sphere.setId("parentsphere");
      this.removeNodes("vertexgroupsphere");
      sphere.setOnMouseClicked(x -> {
         System.out.println("Rendering " + parent.getLabels().length);
         parent.getChildren().forEach(child -> this.renderVertexGroup(child.getLabels(), Color.WHITE, 1.25F));
      });
      sphere.setCullFace(CullFace.NONE);
      sphere.setDepthTest(DepthTest.DISABLE);
      this.scene.getChildren().addAll(new Node[]{sphere});
   }

   private void rebuildGeometry() {
      int faceIndex = 0;
      RSTriangleMesh mesh = this.meshView.toRSTriangleMesh();
      mesh.getPoints().clear();
      mesh.getFaces().clear();

      for (int i = 0; i < this.model.triangleCount; i++) {
         int v1X = this.model.verticesXCoordinate[this.model.faceIndicesA[i]];
         int v1Y = this.model.verticesYCoordinate[this.model.faceIndicesA[i]];
         int v1Z = this.model.verticesZCoordinate[this.model.faceIndicesA[i]];
         int v2X = this.model.verticesXCoordinate[this.model.faceIndicesB[i]];
         int v2Y = this.model.verticesYCoordinate[this.model.faceIndicesB[i]];
         int v2Z = this.model.verticesZCoordinate[this.model.faceIndicesB[i]];
         int v3X = this.model.verticesXCoordinate[this.model.faceIndicesC[i]];
         int v3Y = this.model.verticesYCoordinate[this.model.faceIndicesC[i]];
         int v3Z = this.model.verticesZCoordinate[this.model.faceIndicesC[i]];
         mesh.getPoints().addAll(new float[]{v1X, v1Y, v1Z, v2X, v2Y, v2Z, v3X, v3Y, v3Z});
         mesh.getFaces().addAll(new int[]{faceIndex, faceIndex, faceIndex + 1, faceIndex + 1, faceIndex + 2, faceIndex + 2});
         faceIndex += 3;
      }
   }

   private void transform(int type, int[] labels, int x, int y, int z) {
      RSTriangleMesh mesh = this.meshView.toRSTriangleMesh();
      if (type <= 1) {
         if (type == 0) {
            int i = 0;
            this.transformX = 0;
            this.transformY = 0;
            this.transformZ = 0;

            for (int l : labels) {
               if (l < this.model.labelVertices.length) {
                  int[] vertices = this.model.labelVertices[l];

                  for (int v : vertices) {
                     this.transformX = this.transformX + this.model.verticesXCoordinate[v];
                     this.transformY = this.transformY + this.model.verticesYCoordinate[v];
                     this.transformZ = this.transformZ + this.model.verticesZCoordinate[v];
                     i++;
                  }
               }
            }

            if (i > 0) {
               this.transformX = this.transformX / i + x;
               this.transformY = this.transformY / i + y;
               this.transformZ = this.transformZ / i + z;
            } else {
               this.transformX = x;
               this.transformY = y;
               this.transformZ = z;
            }
         } else if (type == 1) {
            for (int label : labels) {
               if (label < this.model.labelVertices.length) {
                  int[] vertices = this.model.labelVertices[label];
                  Set<Integer> set = new HashSet<>();

                  for (int v : vertices) {
                     for (int idx = 0; idx < this.model.triangleCount; idx++) {
                        int index = -1;
                        if (this.model.faceIndicesA[idx] == v) {
                           index = 9 * idx;
                        } else if (this.model.faceIndicesB[idx] == v) {
                           index = 9 * idx + 3;
                        } else if (this.model.faceIndicesC[idx] == v) {
                           index = 9 * idx + 6;
                        }

                        if (index >= 0) {
                           if (!set.add(index)) {
                              System.out.println(index + " was used more than once");
                           }

                           mesh.getPoints().set(index, mesh.getPoints().get(index) + x);
                           mesh.getPoints().set(index + 1, mesh.getPoints().get(index + 1) + y);
                           mesh.getPoints().set(index + 2, mesh.getPoints().get(index + 2) + z);
                        }
                     }

                     this.model.verticesXCoordinate[v] = this.model.verticesXCoordinate[v] + x;
                     this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] + y;
                     this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] + z;
                     System.out.println(x + ", " + y + ", " + z);
                  }
               }
            }
         } else if (type == 2) {
            for (int l : labels) {
               if (l < this.model.labelVertices.length) {
                  int[] vertices = this.model.labelVertices[l];

                  for (int v : vertices) {
                     this.model.verticesXCoordinate[v] = this.model.verticesXCoordinate[v] - this.transformX;
                     this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] - this.transformY;
                     this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] - this.transformZ;
                     int pitch = (x & 0xFF) * 8;
                     int yaw = (y & 0xFF) * 8;
                     int roll = (z & 0xFF) * 8;
                     if (roll != 0) {
                        int sine = Perspective.SINE[roll];
                        int cosine = Perspective.COSINE[roll];
                        int x0 = this.model.verticesYCoordinate[v] * sine + this.model.verticesXCoordinate[v] * cosine >> 16;
                        this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] * cosine - this.model.verticesXCoordinate[v] * sine >> 16;
                        this.model.verticesXCoordinate[v] = x0;
                     }

                     if (pitch != 0) {
                        int sine = Perspective.SINE[pitch];
                        int cosine = Perspective.COSINE[pitch];
                        int y0 = this.model.verticesYCoordinate[v] * cosine - this.model.verticesZCoordinate[v] * sine >> 16;
                        this.model.verticesZCoordinate[v] = this.model.verticesYCoordinate[v] * sine + this.model.verticesZCoordinate[v] * cosine >> 16;
                        this.model.verticesYCoordinate[v] = y0;
                     }

                     if (yaw != 0) {
                        int sine = Perspective.SINE[yaw];
                        int cosine = Perspective.COSINE[yaw];
                        int x0 = this.model.verticesZCoordinate[v] * sine + this.model.verticesXCoordinate[v] * cosine >> 16;
                        this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] * cosine - this.model.verticesXCoordinate[v] * sine >> 16;
                        this.model.verticesXCoordinate[v] = x0;
                     }

                     this.model.verticesXCoordinate[v] = this.model.verticesXCoordinate[v] + this.transformX;
                     this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] + this.transformY;
                     this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] + this.transformZ;
                  }
               }
            }
         } else if (type == 3) {
            for (int l : labels) {
               if (l < this.model.labelVertices.length) {
                  int[] vertices = this.model.labelVertices[l];

                  for (int v : vertices) {
                     this.model.verticesXCoordinate[v] = this.model.verticesXCoordinate[v] - this.transformX;
                     this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] - this.transformY;
                     this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] - this.transformZ;
                     this.model.verticesXCoordinate[v] = this.model.verticesXCoordinate[v] * x / 128;
                     this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] * y / 128;
                     this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] * z / 128;
                     this.model.verticesXCoordinate[v] = this.model.verticesXCoordinate[v] + this.transformX;
                     this.model.verticesYCoordinate[v] = this.model.verticesYCoordinate[v] + this.transformY;
                     this.model.verticesZCoordinate[v] = this.model.verticesZCoordinate[v] + this.transformZ;
                  }
               }
            }
         } else if (type == 5 && this.model.faceSkin != null && this.model.triangleAlpha != null) {
            for (int l : labels) {
               if (l < this.model.faceSkin.length) {
                  int[] triangles = this.model.faceSkin[l];

                  for (int t : triangles) {
                     this.model.triangleAlpha[t] = this.model.triangleAlpha[t] + x * 8;
                     if (this.model.triangleAlpha[t] < 0) {
                        this.model.triangleAlpha[t] = 0;
                     }

                     if (this.model.triangleAlpha[t] > 255) {
                        this.model.triangleAlpha[t] = 255;
                     }
                  }
               }
            }
         }
      }
   }

   public void animate(int id) {
      final SeqDefinition seqDef = this.seqDefs.getDefinitions()[id];
      final int[] frameIds = seqDef.getFrameIDs();
      final SeqFrame firstFrame = this.seqFrameDefs.forID(frameIds[0]);
      System.out.println(this.seqDefs.getDefinitions().length);
      if (this.animator != null) {
         this.animator.stop();
         this.animator = null;
      }

      this.animator = new AnimationTimer() {
         long lastUpdate = -1L;

         public void handle(long now) {
            if (now > this.lastUpdate) {
               int fps = RSMeshGroup.this.sharedProperties.getAnimationFPS().get();
               int frame = frameIds[RSMeshGroup.this.frameId];
               SeqFrame currentFrame = RSMeshGroup.this.seqFrameDefs.forID(frame);
               if (currentFrame == null) {
                  return;
               }

               SeqFrame nextFrame = RSMeshGroup.this.frameId == frameIds.length - 1
                  ? firstFrame
                  : RSMeshGroup.this.seqFrameDefs.forID(frameIds[RSMeshGroup.this.frameId + 1]);
               int delay = seqDef.getDelays()[RSMeshGroup.this.cycle % seqDef.getDelays().length] * (fps < 100 ? 1 : 3);
               RSMeshGroup.this.animate(currentFrame, nextFrame, delay);
               if (RSMeshGroup.this.cycle > delay) {
                  RSMeshGroup.this.frameId = (RSMeshGroup.this.frameId + 1) % frameIds.length;
                  RSMeshGroup.this.cycle = 1;
               } else {
                  RSMeshGroup.this.cycle++;
               }

               this.lastUpdate = now + TimeUnit.SECONDS.toNanos(currentFrame.getGroupCount() * 300L);
            }
         }
      };
      this.animator.start();
   }

   private String typeToString(int type) {
      String var10000;
      switch (type) {
         case 0:
            var10000 = "Origin";
            break;
         case 1:
            var10000 = "Translation";
            break;
         case 2:
            var10000 = "Rotation";
            break;
         case 3:
            var10000 = "Scale";
            break;
         case 4:
         default:
            var10000 = "None [" + type + "]";
            break;
         case 5:
            var10000 = "Alpha";
      }

      return var10000;
   }

   public void animate(SeqFrame firstFrame, SeqFrame nextFrame, int end) {
      this.rsSkin.resetOffset();
      this.skeleton.restoreCachedVertexPositions();

      for (int i = 0; i < firstFrame.getGroupCount(); i++) {
         int group = firstFrame.getGroups()[i];
         int type = firstFrame.getTransform().getTypes()[group];
         int[] labels = firstFrame.getTransform().getGroupLabels()[group];
         int x = firstFrame.getXModifier()[i];
         int y = firstFrame.getYModifier()[i];
         int z = firstFrame.getZModifier()[i];
         if (nextFrame != null && nextFrame.getTransform() != null) {
            boolean found = false;
            SeqTransform nextTransform = nextFrame.getTransform();

            for (int j = 0; j < nextFrame.getGroupCount(); j++) {
               int nextGroup = nextFrame.getGroups()[j];
               if (Arrays.equals(nextTransform.getGroupLabels()[nextGroup], labels)) {
                  if (type != 2) {
                     x += (nextFrame.getXModifier()[j] - x) * this.cycle / end;
                     y += (nextFrame.getYModifier()[j] - y) * this.cycle / end;
                     z += (nextFrame.getZModifier()[j] - z) * this.cycle / end;
                  } else {
                     x &= 2047;
                     y &= 2047;
                     z &= 2047;
                     int dx = nextFrame.getXModifier()[j] - x & 2047;
                     int dy = nextFrame.getYModifier()[j] - y & 2047;
                     int dz = nextFrame.getZModifier()[j] - z & 2047;
                     if (dx >= 1024) {
                        dx -= 2048;
                     }

                     if (dy >= 1024) {
                        dy -= 2048;
                     }

                     if (dz >= 1024) {
                        dz -= 2048;
                     }

                     x = x + dx * this.cycle / end & 2047;
                     y = y + dy * this.cycle / end & 2047;
                     z = z + dz * this.cycle / end & 2047;
                  }

                  found = true;
                  break;
               }
            }

            if (!found) {
               if (type != 3 && type != 2) {
                  x = x * (end - this.cycle) / end;
                  y = y * (end - this.cycle) / end;
                  z = z * (end - this.cycle) / end;
               } else if (type == 3) {
                  x = (x * (end - this.cycle) + (this.cycle << 7)) / end;
                  y = (y * (end - this.cycle) + (this.cycle << 7)) / end;
                  z = (z * (end - this.cycle) + (this.cycle << 7)) / end;
               } else {
                  x &= 2047;
                  y &= 2047;
                  z &= 2047;
                  int dx = -x & 2047;
                  int dy = -y & 2047;
                  int dz = -z & 2047;
                  if (dx >= 1024) {
                     dx -= 2048;
                  }

                  if (dy >= 1024) {
                     dy -= 2048;
                  }

                  if (dz >= 1024) {
                     dz -= 2048;
                  }

                  x = x + dx * this.cycle / end & 2047;
                  y = y + dy * this.cycle / end & 2047;
                  z = z + dz * this.cycle / end & 2047;
               }
            }
         } else {
            this.rsSkin.animate(type, labels, x, y, z);
            if (type == 0) {
            }
         }

         this.rsSkin.animate(type, labels, x, y, z);
      }

      this.meshView.toRSTriangleMesh().updatePoints(this.skeleton);
   }

   private void writePalette(WritableImage palette) {
      try {
         ImageIO.write(SwingFXUtils.fromFXImage(palette, null), "png", new File("./palette.png"));
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   private WritableImage write3x3() {
      Image texture = this.textures.get(40).getImage();
      int width = (int)texture.getWidth();
      int height = (int)texture.getHeight();
      WritableImage result = new WritableImage(width * 3, height * 3);
      int rows = 3;
      int columns = 3;
      int images = rows * columns;

      for (int i = 0; i < images; i++) {
         for (int j = 0; j < width; j++) {
            for (int k = 0; k < height; k++) {
               Color colorToWrite = texture.getPixelReader().getColor(j, k);
               int x = i % columns * width + j;
               int y = i / columns * height + k;
               result.getPixelWriter().setColor(x, y, colorToWrite);
            }
         }
      }

      try {
         ImageIO.write(SwingFXUtils.fromFXImage(result, null), "png", new File("./palette3.png"));
      } catch (IOException e) {
         e.printStackTrace();
      }

      return result;
   }

   public static boolean almostEqual(double a, double b, double eps) {
      return Math.abs(a - b) < eps;
   }

   public void buildATestMesh() {
      this.model.computeUVCoordinates();
      List<TriMesh> triMeshes = this.buildTest(this.model);
      int idx = 0;

      for (TriMesh mesh : triMeshes) {
         int faceIndex = 0;
         RSTriangleMesh triangleMesh = new RSTriangleMesh();
         triangleMesh.setTriangleIndex(idx);

         for (int i = 0; i < mesh.indices().size(); i++) {
            Vector3i index = mesh.indices().get(i);
            Vector3i v1 = mesh.vertices().get(index.getX());
            Vector3i v2 = mesh.vertices().get(index.getY());
            Vector3i v3 = mesh.vertices().get(index.getZ());
            triangleMesh.getPoints().addAll(new float[]{v1.getX(), v1.getY(), v1.getZ(), v2.getX(), v2.getY(), v2.getZ(), v3.getX(), v3.getY(), v3.getZ()});
            triangleMesh.getFaces().addAll(new int[]{faceIndex, faceIndex, faceIndex + 1, faceIndex + 1, faceIndex + 2, faceIndex + 2});
            int face = mesh.triangleIndices().get(i);
            if (this.model.textureVCoordinates != null
               && this.model.textureUCoordinates != null
               && this.model.textureUCoordinates[face] != null
               && this.model.textureVCoordinates[face] != null) {
               triangleMesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][0], this.model.textureVCoordinates[face][0]});
               triangleMesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][1], this.model.textureVCoordinates[face][1]});
               triangleMesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][2], this.model.textureVCoordinates[face][2]});
            } else {
               triangleMesh.getTexCoords().addAll(new float[]{0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F});
            }

            faceIndex += 3;
         }

         RSTriangleMeshView view = new RSTriangleMeshView(triangleMesh);
         if (this.model.triangleInfo != null && this.model.triangleInfo[mesh.triangleIndices().get(0)] >= 2) {
            PhongMaterial mat = new PhongMaterial();
            Image texture = this.textures.get(this.findIndexById(this.model.triangleColors[mesh.triangleIndices().get(0)])).getImage();
            mat.setDiffuseMap(texture);
            view.setMaterial(mat);
            ((RSTriangleMesh)view.getMesh()).setTextured(true);
         } else {
            view.setMaterial(new PhongMaterial(ColorUtils.hslToColor(this.model.triangleColors[mesh.triangleIndices().get(0)], 255)));
            ((RSTriangleMesh)view.getMesh()).setTextured(false);
         }

         view.getTransforms().add(new Scale(0.03F, 0.03F, 0.03F));
         view.drawModeProperty().bind(Bindings.when(this.sharedProperties.getWireframeProperty()).then(DrawMode.LINE).otherwise(DrawMode.FILL));
         this.meshes.put(idx, view);
         idx++;
      }
   }

   public void buildOptimizedMeshes() {
      this.model.computeUVCoordinates();
      List<Vector3i> vertices = IntStream.range(0, this.model.triangleCount).mapToObj(i -> {
         int faceAx = this.model.faceIndicesA[i];
         int faceBx = this.model.faceIndicesB[i];
         int faceCx = this.model.faceIndicesC[i];
         Vector3i a = new Vector3i(this.model.verticesXCoordinate[faceAx], this.model.verticesYCoordinate[faceAx], this.model.verticesZCoordinate[faceAx]);
         Vector3i b = new Vector3i(this.model.verticesXCoordinate[faceBx], this.model.verticesYCoordinate[faceBx], this.model.verticesZCoordinate[faceBx]);
         Vector3i c = new Vector3i(this.model.verticesXCoordinate[faceCx], this.model.verticesYCoordinate[faceCx], this.model.verticesZCoordinate[faceCx]);
         return List.of(a, b, c);
      }).flatMap(Collection::stream).collect(Collectors.toList());
      List<Vector3i> indices = IntStream.range(0, this.model.triangleCount).mapToObj(i -> {
         int faceAx = this.model.faceIndicesA[i];
         int faceBx = this.model.faceIndicesB[i];
         int faceCx = this.model.faceIndicesC[i];
         return new Vector3i(faceAx, faceBx, faceCx);
      }).collect(Collectors.toList());
      Map<Short, List<InformativeTriangle>> groupedMeshes = new HashMap<>();

      for (int face = 0; face < this.model.triangleCount; face++) {
         boolean textured = this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2;
         int faceA = this.model.faceIndicesA[face];
         int faceB = this.model.faceIndicesB[face];
         int faceC = this.model.faceIndicesC[face];
         Point3D v1 = new Point3D(this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]);
         Point3D v2 = new Point3D(this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]);
         Point3D v3 = new Point3D(this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]);
         TriangleUV uv;
         if (textured) {
            uv = new TriangleUV(
               this.model.textureUCoordinates[face][0],
               this.model.textureUCoordinates[face][1],
               this.model.textureUCoordinates[face][2],
               this.model.textureVCoordinates[face][0],
               this.model.textureVCoordinates[face][1],
               this.model.textureVCoordinates[face][2]
            );
         } else {
            uv = new TriangleUV(0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F);
         }

         InformativeTriangle triangle = new InformativeTriangle(v1, v2, v3, face, faceA, faceB, faceC, uv);
         groupedMeshes.computeIfAbsent(this.model.triangleColors[face], k -> new ArrayList<>()).add(triangle);
      }

      groupedMeshes.forEach(
         (color, triangles) -> {
            RSTriangleMesh mesh = new RSTriangleMesh();
            triangles.forEach(
               trianglex -> {
                  Point3D v1x = trianglex.getV1();
                  Point3D v2x = trianglex.getV2();
                  Point3D v3x = trianglex.getV3();
                  TriangleUV uvx = trianglex.getTriangleUvCoordinates();
                  float[] points = new float[]{
                     (float)v1x.getX(),
                     (float)v1x.getY(),
                     (float)v1x.getZ(),
                     (float)v2x.getX(),
                     (float)v2x.getY(),
                     (float)v2x.getZ(),
                     (float)v3x.getX(),
                     (float)v3x.getY(),
                     (float)v3x.getZ()
                  };
                  float[] uvs = new float[]{uvx.u1(), uvx.v1(), uvx.u2(), uvx.v2(), uvx.u3(), uvx.v3()};
                  int faceAx = trianglex.getV1Index();
                  int faceBx = trianglex.getV2Index();
                  int faceCx = trianglex.getV3Index();
                  mesh.getPoints().addAll(points);
                  System.out.println(faceAx + ", " + faceBx + ", " + faceCx);
                  mesh.getFaces().addAll(new int[]{faceAx, faceAx, faceBx, faceBx, faceCx, faceCx});
                  mesh.getTexCoords().addAll(uvs);
               }
            );
            RSTriangleMeshView view = new RSTriangleMeshView(mesh);
            view.getTransforms().add(new Scale(0.03F, 0.03F, 0.03F));
            PhongMaterial mat = new PhongMaterial();
            Image texture = this.textures.get(this.findIndexById(this.model.triangleColors[color])).getImage();
            mat.setDiffuseMap(texture);
            view.setMaterial(mat);
            ((RSTriangleMesh)view.getMesh()).setTextured(true);
            this.meshes.put(-1, view);
         }
      );
   }

   public void buildMeshes() {
      if (debug) {
         this.buildAsOneMesh();
      } else {
         this.model.computeUVCoordinates();

         for (int face = 0; face < this.model.triangleCount; face++) {
            RSTriangleMesh mesh = new RSTriangleMesh();
            int faceA = this.model.faceIndicesA[face];
            int faceB = this.model.faceIndicesB[face];
            int faceC = this.model.faceIndicesC[face];
            Point3D a = new Point3D(this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]);
            Point3D b = new Point3D(this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]);
            Point3D c = new Point3D(this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]);
            if (this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2) {
               TriangleUV uv = new TriangleUV(
                  this.model.textureUCoordinates[face][0],
                  this.model.textureUCoordinates[face][1],
                  this.model.textureUCoordinates[face][2],
                  this.model.textureVCoordinates[face][0],
                  this.model.textureVCoordinates[face][1],
                  this.model.textureVCoordinates[face][2]
               );
               this.triangles.add(new InformativeTriangle(a.multiply(0.03F), b.multiply(0.03F), c.multiply(0.03F), face, faceA, faceB, faceC, uv));
               this.originalTriangles.add(new InformativeTriangle(a, b, c, face, faceA, faceB, faceC, uv));
            } else {
               this.triangles
                  .add(
                     new InformativeTriangle(
                        a.multiply(0.03F), b.multiply(0.03F), c.multiply(0.03F), face, faceA, faceB, faceC, new TriangleUV(0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F)
                     )
                  );
               this.originalTriangles.add(new InformativeTriangle(a, b, c, face, faceA, faceB, faceC, new TriangleUV(0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F)));
            }

            mesh.getPoints()
               .addAll(
                  new float[]{
                     (float)a.getX(),
                     (float)a.getY(),
                     (float)a.getZ(),
                     (float)b.getX(),
                     (float)b.getY(),
                     (float)b.getZ(),
                     (float)c.getX(),
                     (float)c.getY(),
                     (float)c.getZ()
                  }
               );
            mesh.getFaces().addAll(new int[]{0, 0, 1, 1, 2, 2});
            if (this.model.textureVCoordinates != null
               && this.model.textureUCoordinates != null
               && this.model.textureUCoordinates[face] != null
               && this.model.textureVCoordinates[face] != null) {
               mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][0], this.model.textureVCoordinates[face][0]});
               mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][1], this.model.textureVCoordinates[face][1]});
               mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][2], this.model.textureVCoordinates[face][2]});
            } else {
               mesh.getTexCoords().addAll(new float[]{0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F});
            }

            mesh.setVertexIndices(faceA, faceB, faceC);
            mesh.setTriangleIndex(face);
            mesh.setMaterialId(this.model.triangleColors[face]);
            mesh.setTextured(this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2);
            if (this.model.triangleInfo != null) {
               int mask = this.model.triangleInfo[face];
               mesh.setMask(mask);
            }

            if (this.model.triangleInfo != null && this.model.texturedFaces > 0) {
               int textureCoordinate = this.model.triangleInfo[face] >> 2;
               mesh.setTexPoints(
                  this.model.textureVertexA[textureCoordinate], this.model.textureVertexB[textureCoordinate], this.model.textureVertexC[textureCoordinate]
               );
            }

            if (this.model.trianglePriorities != null) {
               mesh.setPriority(this.model.trianglePriorities[face]);
            }

            if (this.model.triangleAlpha != null) {
               mesh.setAlpha(this.model.triangleAlpha[face]);
            }

            RSTriangleMeshView view = new RSTriangleMeshView(mesh);
            view.getTransforms().add(new Scale(0.03F, 0.03F, 0.03F));
            this.setListeners(view);
            view.drawModeProperty().bind(Bindings.when(this.sharedProperties.getWireframeProperty()).then(DrawMode.LINE).otherwise(DrawMode.FILL));
            if (this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2) {
               PhongMaterial mat = new PhongMaterial();
               Image texture = this.textures.get(this.findIndexById(this.model.triangleColors[face])).getImage();
               mat.setDiffuseMap(texture);
               view.setMaterial(mat);
               ((RSTriangleMesh)view.getMesh()).setTextured(true);
            } else {
               view.setMaterial(
                  new PhongMaterial(
                     ColorUtils.hslToColor(this.model.triangleColors[face], this.model.triangleAlpha == null ? 0 : this.model.triangleAlpha[face])
                  )
               );
               ((RSTriangleMesh)view.getMesh()).setTextured(false);
            }

            view.setOriginalMaterial(view.getMaterial());
            this.meshes.put(face, view);
         }

         System.out.println("Total meshes: " + this.meshes.size());
      }
   }

   private void buildMeshesTest() {
      this.model.computeUVCoordinates();
      RSTriangleMesh mesh = new RSTriangleMesh();

      for (int face = 0; face < this.model.triangleCount; face++) {
         int faceA = this.model.faceIndicesA[face];
         int faceB = this.model.faceIndicesB[face];
         int faceC = this.model.faceIndicesC[face];
         Point3D a = new Point3D(this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]);
         Point3D b = new Point3D(this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]);
         Point3D c = new Point3D(this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]);
         if (this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2) {
            TriangleUV uv = new TriangleUV(
               this.model.textureUCoordinates[face][0],
               this.model.textureUCoordinates[face][1],
               this.model.textureUCoordinates[face][2],
               this.model.textureVCoordinates[face][0],
               this.model.textureVCoordinates[face][1],
               this.model.textureVCoordinates[face][2]
            );
            this.triangles.add(new InformativeTriangle(a.multiply(0.03F), b.multiply(0.03F), c.multiply(0.03F), face, faceA, faceB, faceC, uv));
            this.originalTriangles.add(new InformativeTriangle(a, b, c, face, faceA, faceB, faceC, uv));
         } else {
            this.triangles
               .add(
                  new InformativeTriangle(
                     a.multiply(0.03F), b.multiply(0.03F), c.multiply(0.03F), face, faceA, faceB, faceC, new TriangleUV(0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F)
                  )
               );
            this.originalTriangles.add(new InformativeTriangle(a, b, c, face, faceA, faceB, faceC, new TriangleUV(0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F)));
         }

         mesh.getPoints()
            .addAll(
               new float[]{
                  (float)a.getX(),
                  (float)a.getY(),
                  (float)a.getZ(),
                  (float)b.getX(),
                  (float)b.getY(),
                  (float)b.getZ(),
                  (float)c.getX(),
                  (float)c.getY(),
                  (float)c.getZ()
               }
            );
         if (this.model.textureVCoordinates != null
            && this.model.textureUCoordinates != null
            && this.model.textureUCoordinates[face] != null
            && this.model.textureVCoordinates[face] != null) {
            mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][0], this.model.textureVCoordinates[face][0]});
            mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][1], this.model.textureVCoordinates[face][1]});
            mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][2], this.model.textureVCoordinates[face][2]});
         }

         mesh.getFaces().addAll(new int[]{faceA, faceB, faceC});
         mesh.setVertexIndices(faceA, faceB, faceC);
         mesh.setTriangleIndex(face);
         mesh.setMaterialId(this.model.triangleColors[face]);
         mesh.setTextured(this.model.triangleInfo != null && this.model.triangleInfo[face] >= 2);
         if (this.model.triangleInfo != null) {
            int mask = this.model.triangleInfo[face];
            mesh.setTextured(true);
            mesh.setMask(mask);
         }
      }

      RSTriangleMeshView view = new RSTriangleMeshView(mesh);
      if (this.model.triangleInfo != null) {
         PhongMaterial mat = new PhongMaterial();
         Image texture = this.textures.get(40).getImage();
         mat.setDiffuseMap(texture);
         view.setMaterial(mat);
         ((RSTriangleMesh)view.getMesh()).setTextured(true);
      }

      view.setOriginalMaterial(view.getMaterial());
      this.meshes.put(-1, view);
      view.getTransforms().add(new Scale(0.03F, 0.03F, 0.03F));
      System.out.println("Total meshes: " + this.meshes.size());
   }

   public void cleanup() {
      if (this.timeline != null) {
         this.timeline.stop();
      }

      this.timeline = null;
      this.meshes.clear();
      this.triangles = null;
      this.originalTriangles = null;
      this.model = null;
      this.textures = null;
      this.savedMeshes.clear();
      this.scene = null;
   }

   public void setAnimationBinding() {
      if (this.timeline != null) {
         this.timeline.stop();
      }

      this.timeline = new Timeline(new KeyFrame[]{new KeyFrame(Duration.millis(10.0), e -> {
         float speed = UserPreferences.textureAnimatingSpeed.get() / 450.0F;
         TextureAnimationDirection direction = (TextureAnimationDirection)UserPreferences.textureAnimatingDirection.get();
         if (UserPreferences.animateTextures.get()) {
            this.meshes.forEach((index, view) -> {
               RSTriangleMesh mesh = view.toRSTriangleMesh();
               if (mesh.isTextured()) {
                  float[] coordinates = new float[6];
                  mesh.getTexCoords().toArray(coordinates);
                  switch (direction) {
                     case LEFT:
                        coordinates[0] -= speed;
                        coordinates[2] -= speed;
                        coordinates[4] -= speed;
                        break;
                     case RIGHT:
                        coordinates[0] += speed;
                        coordinates[2] += speed;
                        coordinates[4] += speed;
                        break;
                     case UP:
                        coordinates[1] += speed;
                        coordinates[3] += speed;
                        coordinates[5] += speed;
                        break;
                     case DOWN:
                        coordinates[1] -= speed;
                        coordinates[3] -= speed;
                        coordinates[5] -= speed;
                  }

                  mesh.getTexCoords().setAll(coordinates);
               }
            });
         }
      }, new KeyValue[0])});
      this.timeline.setCycleCount(-1);
      this.timeline.play();
   }

   private void setListeners(RSTriangleMeshView view) {
      view.setOnMouseEntered(
         event -> {
            if (event.isAltDown()) {
               RSTriangleMesh clickedMesh = (RSTriangleMesh)view.getMesh();
               if (event.getButton() != MouseButton.SECONDARY) {
                  if (this.sharedProperties.getMaterialEditModeProperty().get() == MaterialEditMode.PAINTING_TEXTURES) {
                     this.paintTexture(view, true);
                  } else {
                     this.paintColor(view, true);
                  }
               } else {
                  ((ObservableList)this.sharedProperties.getGeneratedTexPoints().get()).setAll(this.generateForFace(clickedMesh.getTriangleIndex()));
               }
            } else {
               if (this.lastHoveredMesh != null && !this.lastHoveredMesh.getPhongMaterial().getDiffuseColor().equals(this.SELECTED_COLOR)) {
                  this.lastHoveredMesh.resetColor();
               }

               if (this.sharedProperties.getEditModeProperty().get() != EditMode.VERTEX_PICKING
                  && !view.getPhongMaterial().getDiffuseColor().equals(this.SELECTED_COLOR)) {
                  PhongMaterial phongMaterial = (PhongMaterial)view.getMaterial();
                  Material selectedMaterial;
                  if (phongMaterial.getDiffuseMap() == null) {
                     Color color = phongMaterial.getDiffuseColor();
                     Color brighterColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0.2F);
                     selectedMaterial = new PhongMaterial(brighterColor);
                  } else {
                     PhongMaterial mat = new PhongMaterial();
                     mat.setDiffuseMap(ColorUtils.darken(phongMaterial.getDiffuseMap()));
                     selectedMaterial = mat;
                  }

                  view.setMaterial(selectedMaterial);
                  this.lastHoveredMesh = view;
               }
            }
         }
      );
      view.setOnMouseClicked(event -> {
         RSTriangleMesh clickedMesh = view.toRSTriangleMesh();
         if (event.getButton() == MouseButton.PRIMARY) {
            if (this.sharedProperties.getEditModeProperty().get() == EditMode.TRIANGLE_PICKING) {
               this.handleTrianglePick(view);
               return;
            }

            if (event.isControlDown()) {
               this.sharedProperties.getATexProperty().set(clickedMesh.getTexPoint1());
               this.sharedProperties.getBTexProperty().set(clickedMesh.getTexPoint2());
               this.sharedProperties.getCTexProperty().set(clickedMesh.getTexPoint3());
               this.paintTexture(view, true);
            } else if (this.sharedProperties.getMaterialEditModeProperty().get() == MaterialEditMode.PAINTING_TEXTURES) {
               this.paintTexture(view, true);
            } else {
               this.paintColor(view, true);
            }
         } else {
            ((ObservableList)this.sharedProperties.getGeneratedTexPoints().get()).setAll(this.generateForFace(clickedMesh.getTriangleIndex()));
         }
      });
      view.setOnMouseExited(event -> {
         if (this.lastHoveredMesh != null && !this.lastHoveredMesh.getPhongMaterial().getDiffuseColor().equals(this.SELECTED_COLOR)) {
            this.lastHoveredMesh.resetColor();
         }
      });
   }

   public void handleIntersection(Rectangle rectangle) {
      this.meshes.forEach((index, view) -> {
         boolean intersects = view.localToScene(view.getBoundsInLocal(), true).intersects(rectangle.getBoundsInParent());
         if (intersects) {
            PhongMaterial mat = new PhongMaterial(Color.DARKGREEN);
            view.setMaterial(mat);
            view.setOriginalMaterial(mat);
         }
      });
   }

   static boolean intersects(Point2D a1, Point2D a2, Point2D b1, Point2D b2) {
      Point2D intersection = Point2D.ZERO;
      Point2D b = a2.subtract(a1);
      Point2D d = b2.subtract(b1);
      double bDotDPerp = b.getX() * d.getY() - b.getY() * d.getX();
      if (bDotDPerp == 0.0) {
         return false;
      }

      Point2D c = b1.subtract(a1);
      double t = (c.getX() * d.getY() - c.getY() * d.getX()) / bDotDPerp;
      if (!(t < 0.0) && !(t > 1.0)) {
         double u = (c.getX() * b.getY() - c.getY() * b.getX()) / bDotDPerp;
         if (!(u < 0.0) && !(u > 1.0)) {
            intersection = a1.add(b.multiply(t));
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   float sign(Point2D p1, Point3D p2, Point3D p3) {
      return (float)((p1.getX() - p3.getX()) * (p2.getY() - p3.getY()) - (p2.getX() - p3.getX()) * (p1.getY() - p3.getY()));
   }

   boolean insideTriangle(Point2D pt, Point3D v1, Point3D v2, Point3D v3) {
      float d1 = this.sign(pt, v1, v2);
      float d2 = this.sign(pt, v2, v3);
      float d3 = this.sign(pt, v3, v1);
      boolean has_neg = d1 < 0.0F || d2 < 0.0F || d3 < 0.0F;
      boolean has_pos = d1 > 0.0F || d2 > 0.0F || d3 > 0.0F;
      return !has_neg || !has_pos;
   }

   private void handleTrianglePick(RSTriangleMeshView view) {
      this.sharedProperties.getSelectedMesh().set(view);
      if (view.getPhongMaterial().getDiffuseColor() == this.SELECTED_COLOR) {
         view.resetColor();
      } else {
         this.resetColor("selectedmaterial");
         PhongMaterial mat = view.getPhongMaterial();
         if (mat.getDiffuseMap() != null) {
            view.setMaterial(new PhongMaterial(this.SELECTED_COLOR));
         } else {
            view.setMaterial(new PhongMaterial(this.SELECTED_COLOR));
         }

         view.setId("selectedmaterial");
      }
   }

   private void paintTexture(RSTriangleMeshView view, boolean save) {
      if (this.sharedProperties.getEditModeProperty().get() == EditMode.PAINTING) {
         RSTriangleMesh mesh = view.toRSTriangleMesh();
         boolean sameId = mesh.getMaterialId() == ((TextureWrapper)this.sharedProperties.getSelectedTexture().get()).getId();
         boolean sameTexCoords = mesh.getTexPoint1() == this.sharedProperties.getATexProperty().get()
            && mesh.getTexPoint2() == this.sharedProperties.getBTexProperty().get()
            && mesh.getTexPoint3() == this.sharedProperties.getCTexProperty().get();
         if (sameId && sameTexCoords) {
            System.out.println("same detected");
         } else {
            int face = mesh.getTriangleIndex();
            this.model
               .computeUvTest(
                  face,
                  this.sharedProperties.getATexProperty().get(),
                  this.sharedProperties.getBTexProperty().get(),
                  this.sharedProperties.getCTexProperty().get(),
                  (float)this.sharedProperties.getTexScale().get()
               );
            if (!Float.isNaN(this.model.textureUCoordinates[face][0])) {
               if (save) {
                  this.onEdit(new Saveable(Set.of(view.copy())));
               }

               mesh.getTexCoords().clear();
               mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][0], this.model.textureVCoordinates[face][0]});
               mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][1], this.model.textureVCoordinates[face][1]});
               mesh.getTexCoords().addAll(new float[]{this.model.textureUCoordinates[face][2], this.model.textureVCoordinates[face][2]});
               PhongMaterial tex = new PhongMaterial();
               Image texture = ((TextureWrapper)this.sharedProperties.getSelectedTexture().get()).getImage();
               tex.setDiffuseMap(texture);
               view.setMaterial(tex);
               view.setOriginalMaterial(tex);
               mesh.setTexPoints(
                  this.sharedProperties.getATexProperty().get(), this.sharedProperties.getBTexProperty().get(), this.sharedProperties.getCTexProperty().get()
               );
               view.setModified(true);
               mesh.setMaterialId(((TextureWrapper)this.sharedProperties.getSelectedTexture().get()).getId());
               mesh.setTextured(true);
            } else {
               System.out.println("IS NAN");
            }
         }
      }
   }

   private void paintColor(RSTriangleMeshView view, boolean save) {
      if (this.sharedProperties.getEditModeProperty().get() == EditMode.PAINTING) {
         System.out.println("Painted color");
         Color color = (Color)this.sharedProperties.getSelectedColor().get();
         if (!view.getPhongMaterial().getDiffuseColor().equals(color)) {
            if (save) {
               this.onEdit(new Saveable(Set.of(view.copy())));
            }

            RSTriangleMesh mesh = view.toRSTriangleMesh();
            PhongMaterial material = new PhongMaterial(color);
            view.setMaterial(material);
            view.setOriginalMaterial(material);
            mesh.setTexPoints(
               this.sharedProperties.getATexProperty().get(), this.sharedProperties.getBTexProperty().get(), this.sharedProperties.getCTexProperty().get()
            );
            view.setModified(true);
            mesh.setMaterialId(ColorUtils.colorToHSL(color));
            mesh.setTextured(false);
         }
      }
   }

   private int findIndexById(int id) {
      for (int i = 0; i < this.textures.size(); i++) {
         if (this.textures.get(i).getId() == id) {
            return i;
         }
      }

      return 40;
   }

   public void onEdit(Saveable saveable) {
      this.savedMeshes.add(saveable);
      this.savedMeshes.setIndex();
   }

   public void onEdit() {
      this.savedMeshes.add(new Saveable(Set.of(((RSTriangleMeshView)this.sharedProperties.getSelectedMesh().get()).copy())));
      this.savedMeshes.setIndex();
   }

   private Set<TexturePoint> generateForFace(int face) {
      Set<TexturePoint> texturePoints = new HashSet<>();
      Random random = new Random();
      int iterations = this.sharedProperties.getIterationsProperty().intValue();
      double uLower = this.sharedProperties.getULowerBoundProperty().get();
      double uUpper = this.sharedProperties.getUUpperBoundProperty().get();
      double vLower = this.sharedProperties.getVLowerBoundProperty().get();
      double vUpper = this.sharedProperties.getVUpperBoundProperty().get();

      while (iterations-- > 0) {
         int a = 0;
         int b = random.nextInt(this.model.vertexCount);
         int c = random.nextInt(this.model.vertexCount);
         this.model.computeUv(face, a, b, c);
         if (this.model.uvBetween(face, uLower, uUpper, vLower, vUpper)) {
            texturePoints.add(new TexturePoint(face, a, b, c));
         }
      }

      return texturePoints;
   }

   public byte[] calculateAndEncode(String fileName) {
      int id = fileName.isEmpty() ? this.model.getModelId() : Integer.parseInt(fileName);
      List<RSTriangleMeshView> meshViews = new ArrayList<>(this.meshes.values());
      List<RSTriangleMesh> modifiedMeshes = meshViews.stream().map(RSTriangleMeshView::toRSTriangleMesh).collect(Collectors.toList());
      List<TextureInfo> textureInfo = modifiedMeshes.stream()
         .filter(RSTriangleMesh::isTextured)
         .map(mesh -> new TextureInfo(mesh.getTexPoint1(), mesh.getTexPoint2(), mesh.getTexPoint3()))
         .collect(Collectors.toList());
      int texturedCount = textureInfo.size();
      if (texturedCount != 0 && texturedCount != this.model.texturedFaces) {
         short[] newTextureVertexA = new short[texturedCount];
         short[] newTextureVertexB = new short[texturedCount];
         short[] newTextureVertexC = new short[texturedCount];
         int count = Math.min(texturedCount, this.model.texturedFaces);
         if (this.model.texturedFaces != 0) {
            for (int i = 0; i < count; i++) {
               newTextureVertexA[i] = this.model.textureVertexA[i];
               newTextureVertexB[i] = this.model.textureVertexB[i];
               newTextureVertexC[i] = this.model.textureVertexC[i];
            }
         }

         this.model.texturedFaces = texturedCount;
         this.model.textureVertexA = newTextureVertexA;
         this.model.textureVertexB = newTextureVertexB;
         this.model.textureVertexC = newTextureVertexC;
         System.out.println("created new");
      }

      if (this.model.triangleInfo == null) {
         this.model.triangleInfo = new int[this.model.triangleCount];
      }

      int mask = 2;

      for (RSTriangleMesh mesh : modifiedMeshes) {
         int index = mesh.getTriangleIndex();
         boolean textured = mesh.isTextured();
         if (textured) {
            this.model.textureVertexA[mask >> 2] = (short)mesh.getTexPoint1();
            this.model.textureVertexB[mask >> 2] = (short)mesh.getTexPoint2();
            this.model.textureVertexC[mask >> 2] = (short)mesh.getTexPoint3();
            this.model.triangleInfo[index] = mask;
            mask += 4;
         } else {
            this.model.triangleInfo[index] = 0;
         }

         if (this.model.triangleAlpha == null) {
            this.model.triangleAlpha = new int[this.model.triangleCount];
         }

         this.model.triangleAlpha[index] = mesh.getAlpha();
         this.model.triangleColors[index] = (short)mesh.getMaterialId();
      }

      this.merge();
      if (this.model.texturedFaces > 0 && this.model.textureMap == null) {
         this.model.textureMap = new short[this.model.texturedFaces];
      }

      byte[] encoded = this.model.encode();

      try {
         Files.write(Path.of("./savedmodels/" + id + ".dat"), encoded);
      } catch (IOException e) {
         e.printStackTrace();
      }

      System.out.println("Saved pris: " + Arrays.toString(this.model.trianglePriorities));
      return encoded;
   }

   private void merge() {
      Map<TextureInfo, List<Integer>> seenCoordinates = new LinkedHashMap<>();

      for (int triangleIndex = 0; triangleIndex < this.model.triangleCount; triangleIndex++) {
         int mask = this.model.triangleInfo[triangleIndex];
         if (mask >= 2) {
            int a = this.model.textureVertexA[mask >> 2];
            int b = this.model.textureVertexB[mask >> 2];
            int c = this.model.textureVertexC[mask >> 2];
            if (a != 0 || b != 0 || c != 0) {
               TextureInfo textureInfo = new TextureInfo(a, b, c);
               seenCoordinates.computeIfAbsent(textureInfo, k -> new ArrayList<>()).add(triangleIndex);
            }
         }
      }

      if (seenCoordinates.size() != 0) {
         int count = seenCoordinates.size();
         this.model.texturedFaces = count;
         this.model.textureVertexA = new short[count];
         this.model.textureVertexB = new short[count];
         this.model.textureVertexC = new short[count];
         int mask = 2;

         for (Entry<TextureInfo, List<Integer>> entry : seenCoordinates.entrySet()) {
            TextureInfo info = entry.getKey();

            for (int index : entry.getValue()) {
               this.model.triangleInfo[index] = mask;
            }

            this.model.textureVertexA[mask >> 2] = (short)info.getTexPoint1();
            this.model.textureVertexB[mask >> 2] = (short)info.getTexPoint2();
            this.model.textureVertexC[mask >> 2] = (short)info.getTexPoint3();
            mask += 4;
         }
      }
   }

   public void modifyColor(TriangleMaterial material, Color color) {
      if (material != null) {
         RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
         List<Integer> indices = material.getTriangleIndices();
         List<RSTriangleMeshView> candidates = new ArrayList<>();
         int hsb = ColorUtils.colorToHSL(color);
         material.setId(hsb);

         for (RSTriangleMeshView view : meshGroup.getMeshes().values()) {
            for (int index : indices) {
               RSTriangleMesh mesh = view.toRSTriangleMesh();
               if (mesh.getTriangleIndex() == index) {
                  candidates.add(view);
               }
            }
         }

         Set<RSTriangleMeshView> views = candidates.stream().map(RSTriangleMeshView::copy).collect(Collectors.toSet());
         this.onEdit(new Saveable(views));

         for (RSTriangleMeshView view : candidates) {
            PhongMaterial newMaterial = new PhongMaterial(color);
            view.setOriginalMaterial(newMaterial);
            view.setMaterial(newMaterial);
            RSTriangleMesh mesh = view.toRSTriangleMesh();
            mesh.setMaterialId(hsb);
            mesh.setTextured(false);
            view.setModified(true);
         }

         this.setSortedMaterials();
      }
   }

   public void modifyTexture(TriangleMaterial material, TextureWrapper textureWrapper, boolean useCoordinate, boolean save) {
      System.out.println(material + " | " + textureWrapper + " | " + useCoordinate);
      if (material != null && textureWrapper != null) {
         RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
         List<Integer> indices;
         if (this.sharedProperties.getSelectedMaterial().get() == null) {
            indices = ((TriangleMaterialCoordinate)material).getIndices();
            System.out.println("I am here");
         } else {
            indices = material.getTriangleIndices();
            System.out.println("I am here ;o");
         }

         System.out.println("Modifying | " + indices.size());
         List<RSTriangleMeshView> candidates = new ArrayList<>();
         material.setId(textureWrapper.getId());

         for (RSTriangleMeshView view : meshGroup.getMeshes().values()) {
            for (int index : indices) {
               RSTriangleMesh mesh = view.toRSTriangleMesh();
               if (mesh.getTriangleIndex() == index) {
                  candidates.add(view);
               }
            }
         }

         Set<RSTriangleMeshView> views = candidates.stream().map(RSTriangleMeshView::copy).collect(Collectors.toSet());
         this.onEdit(new Saveable(views));

         for (RSTriangleMeshView view : candidates) {
            if (useCoordinate) {
               this.paintTexture(view, save);
            } else {
               PhongMaterial newMaterial = new PhongMaterial();
               newMaterial.setDiffuseMap(textureWrapper.getImage());
               view.setOriginalMaterial(newMaterial);
               view.setMaterial(newMaterial);
               RSTriangleMesh mesh = view.toRSTriangleMesh();
               mesh.setMaterialId(textureWrapper.getId());
               mesh.setTextured(true);
               view.setModified(true);
            }
         }

         this.setSortedMaterials();
      }
   }

   public void drawAllTriangleVertices() {
      this.triangles.forEach(triangle -> this.drawTriangleVertices(triangle, this.sharedProperties.getDisplayVerticesProperty()));
   }

   public void drawSelectedTriangleVertices(TriangleMaterial material, String id) {
      List<InformativeTriangle> triangles = material.getTriangleIndices().stream().map(this::toTriangle).collect(Collectors.toList());
      triangles.forEach(triangle -> this.drawTriangleVertices(triangle, id));
   }

   public void removeNodes(String id) {
      this.scene.getChildren().removeIf(node -> id.equalsIgnoreCase(node.getId()));
   }

   public void highlightTriangles(TriangleMaterial material, String id) {
      if (material != null) {
         System.out.println(UserPreferences.highlightFacesColor.get());
         material.getTriangleIndices().stream().map(this.meshes::get).forEach(view -> {
            view.setId(id);
            PhongMaterial mat = new PhongMaterial();
            mat.diffuseColorProperty().bind(UserPreferences.highlightFacesColor);
            view.setMaterial(mat);
         });
      }
   }

   public void resetColor(String id) {
      this.meshes.values().forEach(view -> {
         if (id.equals(view.getId())) {
            view.resetColor();
         }
      });
   }

   private InformativeTriangle toTriangle(int index) {
      int faceA = this.model.faceIndicesA[index];
      int faceB = this.model.faceIndicesB[index];
      int faceC = this.model.faceIndicesC[index];
      Point3D a = new Point3D(this.model.verticesXCoordinate[faceA], this.model.verticesYCoordinate[faceA], this.model.verticesZCoordinate[faceA]);
      Point3D b = new Point3D(this.model.verticesXCoordinate[faceB], this.model.verticesYCoordinate[faceB], this.model.verticesZCoordinate[faceB]);
      Point3D c = new Point3D(this.model.verticesXCoordinate[faceC], this.model.verticesYCoordinate[faceC], this.model.verticesZCoordinate[faceC]);
      TriangleUV uv = null;
      if (this.model.textureUCoordinates[index] != null) {
         uv = new TriangleUV(
            this.model.textureUCoordinates[index][0],
            this.model.textureUCoordinates[index][1],
            this.model.textureUCoordinates[index][2],
            this.model.textureVCoordinates[index][0],
            this.model.textureVCoordinates[index][1],
            this.model.textureVCoordinates[index][2]
         );
      }

      return new InformativeTriangle(a.multiply(0.03F), b.multiply(0.03F), c.multiply(0.03F), index, faceA, faceB, faceC, uv);
   }

   public void renderSelectedTriangle() {
   }

   public void renderSelectedTriangle(double p1X, double p1Y, double p1Z, double p2X, double p2Y, double p2Z, double p3X, double p3Y, double p3Z) {
   }

   private void drawTriangleVertices(InformativeTriangle triangle, ObservableValue<Boolean> observableValue) {
      if (this.model.particleVertices == null) {
         this.model.particleVertices = new int[this.model.triangleCount];
      }

      PhongMaterial mat = new PhongMaterial();
      mat.diffuseColorProperty().bind(UserPreferences.highlightVerticesColor);
      Point3D v1 = triangle.getV1();
      Point3D v2 = triangle.getV2();
      Point3D v3 = triangle.getV3();
      Sphere v1Sphere = new Sphere(0.03749999916180968);
      v1Sphere.setMaterial(
         this.model.particleVertices[triangle.getV1Index()] > 0
            ? new PhongMaterial(Color.web(PARTICLE_COLOR_MAP[this.model.particleVertices[triangle.getV1Index()]]))
            : mat
      );
      v1Sphere.setTranslateX(v1.getX());
      v1Sphere.setTranslateY(v1.getY());
      v1Sphere.setTranslateZ(v1.getZ());
      v1Sphere.setId("vertexDisplaySphere");
      v1Sphere.visibleProperty().bind(observableValue);
      Sphere v2Sphere = new Sphere(0.03749999916180968);
      v2Sphere.setMaterial(
         this.model.particleVertices[triangle.getV2Index()] > 0
            ? new PhongMaterial(Color.web(PARTICLE_COLOR_MAP[this.model.particleVertices[triangle.getV2Index()]]))
            : mat
      );
      v2Sphere.setTranslateX(v2.getX());
      v2Sphere.setTranslateY(v2.getY());
      v2Sphere.setTranslateZ(v2.getZ());
      v2Sphere.setId("vertexDisplaySphere");
      v2Sphere.visibleProperty().bind(observableValue);
      Sphere v3Sphere = new Sphere(0.03749999916180968);
      v3Sphere.setMaterial(
         this.model.particleVertices[triangle.getV3Index()] > 0
            ? new PhongMaterial(Color.web(PARTICLE_COLOR_MAP[this.model.particleVertices[triangle.getV3Index()]]))
            : mat
      );
      v3Sphere.setTranslateX(v3.getX());
      v3Sphere.setTranslateY(v3.getY());
      v3Sphere.setTranslateZ(v3.getZ());
      v3Sphere.setId("vertexDisplaySphere");
      v3Sphere.visibleProperty().bind(observableValue);
      v1Sphere.setOnMouseClicked(
         x -> {
            if (this.model.particleVertices[triangle.getV1Index()] == this.sharedProperties.getParticleIndexProperty().get()) {
               v1Sphere.setMaterial(mat);
               this.model.particleVertices[triangle.getV1Index()] = 0;
            } else {
               int particleIndex = this.sharedProperties.getParticleIndexProperty().get();
               v1Sphere.setMaterial(
                  new PhongMaterial(particleIndex >= PARTICLE_COLOR_MAP.length ? Color.web("#FF00FF") : Color.web(PARTICLE_COLOR_MAP[particleIndex]))
               );
               if (this.model.particleVertices == null) {
                  this.model.particleVertices = new int[this.model.vertexCount];
               }

               this.model.particleVertices[triangle.getV1Index()] = particleIndex;
            }

            System.out.println("Clicked " + triangle.getV1Index());
         }
      );
      v2Sphere.setOnMouseClicked(
         x -> {
            if (this.model.particleVertices[triangle.getV2Index()] == this.sharedProperties.getParticleIndexProperty().get()) {
               v2Sphere.setMaterial(mat);
               this.model.particleVertices[triangle.getV2Index()] = 0;
            } else {
               int particleIndex = this.sharedProperties.getParticleIndexProperty().get();
               v2Sphere.setMaterial(
                  new PhongMaterial(particleIndex >= PARTICLE_COLOR_MAP.length ? Color.web("#FF00FF") : Color.web(PARTICLE_COLOR_MAP[particleIndex]))
               );
               if (this.model.particleVertices == null) {
                  this.model.particleVertices = new int[this.model.vertexCount];
               }

               this.model.particleVertices[triangle.getV2Index()] = particleIndex;
            }

            System.out.println("Clicked " + triangle.getV2Index());
         }
      );
      v3Sphere.setOnMouseClicked(
         x -> {
            if (this.model.particleVertices[triangle.getV3Index()] == this.sharedProperties.getParticleIndexProperty().get()) {
               v3Sphere.setMaterial(mat);
               this.model.particleVertices[triangle.getV3Index()] = 0;
            } else {
               int particleIndex = this.sharedProperties.getParticleIndexProperty().get();
               v3Sphere.setMaterial(
                  new PhongMaterial(particleIndex >= PARTICLE_COLOR_MAP.length ? Color.web("#FF00FF") : Color.web(PARTICLE_COLOR_MAP[particleIndex]))
               );
               if (this.model.particleVertices == null) {
                  this.model.particleVertices = new int[this.model.vertexCount];
               }

               this.model.particleVertices[triangle.getV3Index()] = particleIndex;
            }

            System.out.println("Clicked " + triangle.getV3Index());
         }
      );
      v1Sphere.setOnMouseEntered(
         x -> {
            if (x.isAltDown()) {
               int particleIndex = this.sharedProperties.getParticleIndexProperty().get();
               v1Sphere.setMaterial(
                  new PhongMaterial(particleIndex >= PARTICLE_COLOR_MAP.length ? Color.web("#FF00FF") : Color.web(PARTICLE_COLOR_MAP[particleIndex]))
               );
               if (this.model.particleVertices == null) {
                  this.model.particleVertices = new int[this.model.vertexCount];
               }

               this.model.particleVertices[triangle.getV3Index()] = particleIndex;
            }
         }
      );
      v2Sphere.setOnMouseEntered(
         x -> {
            if (x.isAltDown()) {
               int particleIndex = this.sharedProperties.getParticleIndexProperty().get();
               v2Sphere.setMaterial(
                  new PhongMaterial(particleIndex >= PARTICLE_COLOR_MAP.length ? Color.web("#FF00FF") : Color.web(PARTICLE_COLOR_MAP[particleIndex]))
               );
               if (this.model.particleVertices == null) {
                  this.model.particleVertices = new int[this.model.vertexCount];
               }

               this.model.particleVertices[triangle.getV2Index()] = particleIndex;
            }
         }
      );
      v3Sphere.setOnMouseEntered(
         x -> {
            if (x.isAltDown()) {
               int particleIndex = this.sharedProperties.getParticleIndexProperty().get();
               v3Sphere.setMaterial(
                  new PhongMaterial(particleIndex >= PARTICLE_COLOR_MAP.length ? Color.web("#FF00FF") : Color.web(PARTICLE_COLOR_MAP[particleIndex]))
               );
               if (this.model.particleVertices == null) {
                  this.model.particleVertices = new int[this.model.vertexCount];
               }

               this.model.particleVertices[triangle.getV3Index()] = particleIndex;
            }
         }
      );
      this.scene.getChildren().addAll(new Node[]{v1Sphere, v2Sphere, v3Sphere});
   }

   public void drawWeights(Set<VertexWeight> weights, String id) {
      weights.forEach(weight -> this.drawWeight(weight, id));
   }

   private void drawWeight(VertexWeight weight, String id) {
      PhongMaterial mat = new PhongMaterial();
      mat.diffuseColorProperty().bind(UserPreferences.highlightVerticesColor);
      SelectedVertexWrapper sphere = new SelectedVertexWrapper(0.03749999916180968, -1, weight.getVertexIndex());
      Point3D vertex = weight.getPosition();
      sphere.setTranslateX(vertex.getX());
      sphere.setTranslateY(vertex.getY());
      sphere.setTranslateZ(vertex.getZ());
      sphere.setId(id);
      ObjectProperty<SelectedVertexWrapper> selectedVertex = this.sharedProperties.getSelectedVertex();
      ObjectProperty<SelectedVertexWrapper> hoveredVertex = this.sharedProperties.getHoveredVertex();
      PhongMaterial highlightedMaterial = new PhongMaterial(Color.PURPLE);
      PhongMaterial highlightedHoverMaterial = new PhongMaterial(Color.PURPLE.brighter().brighter());
      PhongMaterial hoveredMaterial = new PhongMaterial(Color.DARKGREEN);
      ObjectBinding<PhongMaterial> sphereColorBinding = Bindings.createObjectBinding(() -> {
         boolean selected = selectedVertex.get() == sphere || hoveredVertex.get() == sphere;
         if (!selected || this.sharedProperties.getEditModeProperty().get() != EditMode.VERTEX_PICKING) {
            return mat;
         } else if (hoveredVertex.get() != null && hoveredVertex.get() == sphere) {
            System.out.println("is = " + (selectedVertex.get() == sphere));
            return selectedVertex.get() == sphere ? highlightedHoverMaterial : hoveredMaterial;
         } else {
            return selectedVertex.get() == sphere ? highlightedMaterial : mat;
         }
      }, new Observable[]{new SimpleObjectProperty(UserPreferences.highlightVerticesColor), selectedVertex, hoveredVertex});
      sphere.materialProperty().bind(sphereColorBinding);
      ObjectBinding<DepthTest> depthTestBinding = Bindings.when(UserPreferences.depthTestVertices).then(DepthTest.ENABLE).otherwise(DepthTest.DISABLE);
      sphere.depthTestProperty().bind(depthTestBinding);
      sphere.setOnMouseClicked(x -> {
         if (this.sharedProperties.getEditModeProperty().get() == EditMode.VERTEX_PICKING) {
            this.sharedProperties.getHoveredVertex().set(null);
            this.sharedProperties.getSelectedVertex().set(sphere);
         }
      });
      sphere.setOnMouseEntered(x -> this.sharedProperties.getHoveredVertex().set(sphere));
      sphere.setOnMouseExited(x -> this.sharedProperties.getHoveredVertex().set(null));
      this.scene.getChildren().add(sphere);
   }

   private void drawTriangleVertices(InformativeTriangle triangle, String id) {
      PhongMaterial mat = new PhongMaterial();
      mat.diffuseColorProperty().bind(UserPreferences.highlightVerticesColor);
      Point3D v1 = triangle.getV1();
      Point3D v2 = triangle.getV2();
      Point3D v3 = triangle.getV3();
      SelectedVertexWrapper v1Sphere = new SelectedVertexWrapper(0.03749999916180968, triangle.getTriangleIndex(), triangle.getV1Index());
      v1Sphere.setTranslateX(v1.getX());
      v1Sphere.setTranslateY(v1.getY());
      v1Sphere.setTranslateZ(v1.getZ());
      v1Sphere.setId(id);
      SelectedVertexWrapper v2Sphere = new SelectedVertexWrapper(0.03749999916180968, triangle.getTriangleIndex(), triangle.getV2Index());
      v2Sphere.setTranslateX(v2.getX());
      v2Sphere.setTranslateY(v2.getY());
      v2Sphere.setTranslateZ(v2.getZ());
      v2Sphere.setId(id);
      SelectedVertexWrapper v3Sphere = new SelectedVertexWrapper(0.03749999916180968, triangle.getTriangleIndex(), triangle.getV3Index());
      v3Sphere.setTranslateX(v3.getX());
      v3Sphere.setTranslateY(v3.getY());
      v3Sphere.setTranslateZ(v3.getZ());
      v3Sphere.setId(id);
      ObjectProperty<SelectedVertexWrapper> selectedVertex = this.sharedProperties.getSelectedVertex();
      ObjectProperty<SelectedVertexWrapper> hoveredVertex = this.sharedProperties.getHoveredVertex();
      PhongMaterial highlightedMaterial = new PhongMaterial(Color.PURPLE);
      PhongMaterial highlightedHoverMaterial = new PhongMaterial(Color.PURPLE.brighter().brighter());
      PhongMaterial hoveredMaterial = new PhongMaterial(Color.DARKGREEN);
      ObjectBinding<PhongMaterial> v1ColorBinding = Bindings.createObjectBinding(() -> {
         boolean selected = selectedVertex.get() == v1Sphere || hoveredVertex.get() == v1Sphere;
         if (!selected || this.sharedProperties.getEditModeProperty().get() != EditMode.VERTEX_PICKING) {
            return mat;
         } else if (hoveredVertex.get() != null && hoveredVertex.get() == v1Sphere) {
            System.out.println("is = " + (selectedVertex.get() == v1Sphere));
            return selectedVertex.get() == v1Sphere ? highlightedHoverMaterial : hoveredMaterial;
         } else {
            return selectedVertex.get() == v1Sphere ? highlightedMaterial : mat;
         }
      }, new Observable[]{new SimpleObjectProperty(UserPreferences.highlightVerticesColor), selectedVertex, hoveredVertex});
      ObjectBinding<PhongMaterial> v2ColorBinding = Bindings.createObjectBinding(() -> {
         boolean selected = selectedVertex.get() == v2Sphere || hoveredVertex.get() == v2Sphere;
         if (!selected || this.sharedProperties.getEditModeProperty().get() != EditMode.VERTEX_PICKING) {
            return mat;
         } else if (hoveredVertex.get() != null && hoveredVertex.get() == v2Sphere) {
            System.out.println("is = " + (selectedVertex.get() == v1Sphere));
            return selectedVertex.get() == v2Sphere ? highlightedHoverMaterial : hoveredMaterial;
         } else {
            return selectedVertex.get() == v2Sphere ? highlightedMaterial : mat;
         }
      }, new Observable[]{new SimpleObjectProperty(UserPreferences.highlightVerticesColor), selectedVertex, hoveredVertex});
      ObjectBinding<PhongMaterial> v3ColorBinding = Bindings.createObjectBinding(() -> {
         boolean selected = selectedVertex.get() == v3Sphere || hoveredVertex.get() == v3Sphere;
         if (!selected || this.sharedProperties.getEditModeProperty().get() != EditMode.VERTEX_PICKING) {
            return mat;
         } else if (hoveredVertex.get() != null && hoveredVertex.get() == v3Sphere) {
            return selectedVertex.get() == v3Sphere ? highlightedHoverMaterial : hoveredMaterial;
         } else {
            return selectedVertex.get() == v3Sphere ? highlightedMaterial : mat;
         }
      }, new Observable[]{new SimpleObjectProperty(UserPreferences.highlightVerticesColor), selectedVertex, hoveredVertex});
      v1Sphere.materialProperty().bind(v1ColorBinding);
      v2Sphere.materialProperty().bind(v2ColorBinding);
      v3Sphere.materialProperty().bind(v3ColorBinding);
      ObjectBinding<DepthTest> depthTestBinding = Bindings.when(UserPreferences.depthTestVertices).then(DepthTest.ENABLE).otherwise(DepthTest.DISABLE);
      v1Sphere.depthTestProperty().bind(depthTestBinding);
      v2Sphere.depthTestProperty().bind(depthTestBinding);
      v3Sphere.depthTestProperty().bind(depthTestBinding);
      v1Sphere.setOnMouseClicked(x -> {
         if (this.sharedProperties.getEditModeProperty().get() == EditMode.VERTEX_PICKING) {
            this.sharedProperties.getHoveredVertex().set(null);
            this.sharedProperties.getSelectedVertex().set(v1Sphere);
         }
      });
      v2Sphere.setOnMouseClicked(x -> {
         if (this.sharedProperties.getEditModeProperty().get() == EditMode.VERTEX_PICKING) {
            this.sharedProperties.getHoveredVertex().set(null);
            this.sharedProperties.getSelectedVertex().set(v2Sphere);
         }
      });
      v3Sphere.setOnMouseClicked(x -> {
         if (this.sharedProperties.getEditModeProperty().get() == EditMode.VERTEX_PICKING) {
            this.sharedProperties.getHoveredVertex().set(null);
            this.sharedProperties.getSelectedVertex().set(v3Sphere);
         }
      });
      v1Sphere.setOnMouseEntered(x -> this.sharedProperties.getHoveredVertex().set(v1Sphere));
      v2Sphere.setOnMouseEntered(x -> this.sharedProperties.getHoveredVertex().set(v2Sphere));
      v3Sphere.setOnMouseEntered(x -> this.sharedProperties.getHoveredVertex().set(v3Sphere));
      v1Sphere.setOnMouseExited(x -> this.sharedProperties.getHoveredVertex().set(null));
      v2Sphere.setOnMouseExited(x -> this.sharedProperties.getHoveredVertex().set(null));
      v3Sphere.setOnMouseExited(x -> this.sharedProperties.getHoveredVertex().set(null));
      Tooltip v1Tooltip = new Tooltip(String.valueOf(triangle.getV1Index()));
      Tooltip v2Tooltip = new Tooltip(String.valueOf(triangle.getV2Index()));
      Tooltip v3Tooltip = new Tooltip(String.valueOf(triangle.getV3Index()));
      v1Tooltip.setShowDelay(Duration.ZERO);
      v2Tooltip.setShowDelay(Duration.ZERO);
      v3Tooltip.setShowDelay(Duration.ZERO);
      Tooltip.install(v1Sphere, v1Tooltip);
      Tooltip.install(v2Sphere, v2Tooltip);
      Tooltip.install(v3Sphere, v3Tooltip);
      this.scene.getChildren().addAll(new Node[]{v1Sphere, v2Sphere, v3Sphere});
   }

   public void setSortedMaterials() {
      Map<MaskedMaterial, TriangleMaterial> idToMaterial = new HashMap<>();

      for (RSTriangleMesh mesh : (List)EntryStream.of(this.meshes).values().map(RSTriangleMeshView::toRSTriangleMesh).collect(Collectors.toList())) {
         int materialId = mesh.getMaterialId();
         boolean textured = mesh.isTextured();
         MaskedMaterial maskedMaterial = new MaskedMaterial(materialId, textured);
         idToMaterial.computeIfAbsent(maskedMaterial, k -> new TriangleMaterial(materialId, textured)).update(mesh.getTriangleIndex(), mesh.toTextureInfo());
      }

      List<TriangleMaterial> sortedByCount = (List<TriangleMaterial>)((StreamEx)((EntryStream)EntryStream.of(idToMaterial)
               .sortedBy(e -> ((TriangleMaterial)e.getValue()).getCount()))
            .values()
            .sorted(Comparator.comparingInt(TriangleMaterial::getCount).reversed().thenComparing(mat -> !mat.isTextured())))
         .collect(Collectors.toList());
      this.sharedProperties.getSortedMaterialsProperty().set(FXCollections.observableArrayList(sortedByCount));
   }

   public void drawEdges(Group scene) {
      for (InformativeTriangle triangle : this.triangles) {
         Point3D v1 = triangle.getV1();
         Point3D v2 = triangle.getV2();
         Point3D v3 = triangle.getV3();
         List<org.fxyz3d.geometry.Point3D> points = List.of(
            new org.fxyz3d.geometry.Point3D(v1.getX(), v1.getY(), v1.getZ()),
            new org.fxyz3d.geometry.Point3D(v2.getX(), v2.getY(), v2.getZ()),
            new org.fxyz3d.geometry.Point3D(v3.getX(), v3.getY(), v3.getZ()),
            new org.fxyz3d.geometry.Point3D(v1.getX(), v1.getY(), v1.getZ())
         );
         PolyLine3D polyLine = new PolyLine3D(points, 0.1F, Color.GREEN);
         scene.getChildren().add(polyLine);
      }
   }

   public void drawLines(Group scene) {
      for (InformativeTriangle triangle : this.triangles) {
         Point3D v1 = triangle.getV1();
         Point3D v2 = triangle.getV2();
         Point3D v3 = triangle.getV3();
         Line first = new Line(v1.getX(), v1.getY(), v2.getX(), v2.getY());
         Line second = new Line(v2.getX(), v2.getY(), v3.getX(), v3.getY());
         Line third = new Line(v3.getX(), v3.getY(), v1.getX(), v1.getY());
         first.setStroke(Color.ORANGE);
         first.setTranslateX(v1.getX());
         first.setTranslateY(v1.getY());
         first.setTranslateZ(v1.getZ());
         first.setStrokeWidth(1.0);
         first.visibleProperty().bind(this.sharedProperties.getDisplayVerticesProperty());
         second.setStroke(Color.YELLOW);
         second.setTranslateX(v2.getX());
         second.setTranslateY(v2.getY());
         second.setTranslateZ(v2.getZ());
         second.setStrokeWidth(1.0);
         second.visibleProperty().bind(this.sharedProperties.getDisplayVerticesProperty());
         third.setStroke(Color.YELLOW);
         third.setTranslateX(v3.getX());
         third.setTranslateY(v3.getY());
         third.setTranslateZ(v3.getZ());
         third.setStrokeWidth(1.0);
         third.visibleProperty().bind(this.sharedProperties.getDisplayVerticesProperty());
         scene.getChildren().addAll(new Node[]{first, second, third});
      }
   }

   public Model getModel() {
      return this.model;
   }

   public Skeleton getSkeleton() {
      return this.skeleton;
   }

   public RSSkin getRsSkin() {
      return this.rsSkin;
   }

   public List<TextureWrapper> getTextures() {
      return this.textures;
   }

   public float getMODEL_SCALE() {
      return 0.03F;
   }

   public List<InformativeTriangle> getTriangles() {
      return this.triangles;
   }

   public List<InformativeTriangle> getOriginalTriangles() {
      return this.originalTriangles;
   }

   public PhongMaterial getSELECTED_MATERIAL() {
      return this.SELECTED_MATERIAL;
   }

   public Map<Integer, RSTriangleMeshView> getMeshes() {
      return this.meshes;
   }

   public RSTriangleMeshView getMeshView() {
      return this.meshView;
   }

   public RSTriangleMeshView getLastHoveredMesh() {
      return this.lastHoveredMesh;
   }

   public editor.SharedProperties getSharedProperties() {
      return this.sharedProperties;
   }

   public Group getScene() {
      return this.scene;
   }

   public OrbitCamera getCamera() {
      return this.camera;
   }

   public StageManager getStageManager() {
      return this.stageManager;
   }

   public NPCDefs getNpcDefs() {
      return this.npcDefs;
   }

   public SeqDefs getSeqDefs() {
      return this.seqDefs;
   }

   public SeqFrameDefs getSeqFrameDefs() {
      return this.seqFrameDefs;
   }

   public IndexedCircularFifoQueue<Saveable> getSavedMeshes() {
      return this.savedMeshes;
   }

   public int getCycle() {
      return this.cycle;
   }

   public int getFrames() {
      return this.frames;
   }

   public int getCurrent() {
      return this.current;
   }

   public int getTransformX() {
      return this.transformX;
   }

   public int getTransformY() {
      return this.transformY;
   }

   public int getTransformZ() {
      return this.transformZ;
   }

   public int getId() {
      return this.id;
   }

   public AnimationTimer getAnimator() {
      return this.animator;
   }

   public int getFrameId() {
      return this.frameId;
   }

   public int getI() {
      return this.i;
   }

   public Color getSELECTED_COLOR() {
      return this.SELECTED_COLOR;
   }

   public Timeline getTimeline() {
      return this.timeline;
   }

   public void setModel(Model model) {
      this.model = model;
   }

   public void setSkeleton(Skeleton skeleton) {
      this.skeleton = skeleton;
   }

   public void setRsSkin(RSSkin rsSkin) {
      this.rsSkin = rsSkin;
   }

   public void setTextures(List<TextureWrapper> textures) {
      this.textures = textures;
   }

   public void setTriangles(List<InformativeTriangle> triangles) {
      this.triangles = triangles;
   }

   public void setOriginalTriangles(List<InformativeTriangle> originalTriangles) {
      this.originalTriangles = originalTriangles;
   }

   public void setMeshView(RSTriangleMeshView meshView) {
      this.meshView = meshView;
   }

   public void setLastHoveredMesh(RSTriangleMeshView lastHoveredMesh) {
      this.lastHoveredMesh = lastHoveredMesh;
   }

   public void setScene(Group scene) {
      this.scene = scene;
   }

   public void setCamera(OrbitCamera camera) {
      this.camera = camera;
   }

   public void setCycle(int cycle) {
      this.cycle = cycle;
   }

   public void setFrames(int frames) {
      this.frames = frames;
   }

   public void setCurrent(int current) {
      this.current = current;
   }

   public void setTransformX(int transformX) {
      this.transformX = transformX;
   }

   public void setTransformY(int transformY) {
      this.transformY = transformY;
   }

   public void setTransformZ(int transformZ) {
      this.transformZ = transformZ;
   }

   public void setId(int id) {
      this.id = id;
   }

   public void setAnimator(AnimationTimer animator) {
      this.animator = animator;
   }

   public void setFrameId(int frameId) {
      this.frameId = frameId;
   }

   public void setI(int i) {
      this.i = i;
   }

   public void setTimeline(Timeline timeline) {
      this.timeline = timeline;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof RSMeshGroup)) {
         return false;
      }

      RSMeshGroup other = (RSMeshGroup)o;
      if (!other.canEqual(this)) {
         return false;
      }

      if (Float.compare(this.getMODEL_SCALE(), other.getMODEL_SCALE()) != 0) {
         return false;
      }

      if (this.getCycle() != other.getCycle()) {
         return false;
      }

      if (this.getFrames() != other.getFrames()) {
         return false;
      }

      if (this.getCurrent() != other.getCurrent()) {
         return false;
      }

      if (this.getTransformX() != other.getTransformX()) {
         return false;
      }

      if (this.getTransformY() != other.getTransformY()) {
         return false;
      }

      if (this.getTransformZ() != other.getTransformZ()) {
         return false;
      }

      if (this.getId() != other.getId()) {
         return false;
      }

      if (this.getFrameId() != other.getFrameId()) {
         return false;
      }

      if (this.getI() != other.getI()) {
         return false;
      }

      Object this$model = this.getModel();
      Object other$model = other.getModel();
      if (this$model == null ? other$model == null : this$model.equals(other$model)) {
         Object this$skeleton = this.getSkeleton();
         Object other$skeleton = other.getSkeleton();
         if (this$skeleton == null ? other$skeleton == null : this$skeleton.equals(other$skeleton)) {
            Object this$rsSkin = this.getRsSkin();
            Object other$rsSkin = other.getRsSkin();
            if (this$rsSkin == null ? other$rsSkin == null : this$rsSkin.equals(other$rsSkin)) {
               Object this$textures = this.getTextures();
               Object other$textures = other.getTextures();
               if (this$textures == null ? other$textures == null : this$textures.equals(other$textures)) {
                  Object this$triangles = this.getTriangles();
                  Object other$triangles = other.getTriangles();
                  if (this$triangles == null ? other$triangles == null : this$triangles.equals(other$triangles)) {
                     Object this$originalTriangles = this.getOriginalTriangles();
                     Object other$originalTriangles = other.getOriginalTriangles();
                     if (this$originalTriangles == null ? other$originalTriangles == null : this$originalTriangles.equals(other$originalTriangles)) {
                        Object this$SELECTED_MATERIAL = this.getSELECTED_MATERIAL();
                        Object other$SELECTED_MATERIAL = other.getSELECTED_MATERIAL();
                        if (this$SELECTED_MATERIAL == null ? other$SELECTED_MATERIAL == null : this$SELECTED_MATERIAL.equals(other$SELECTED_MATERIAL)) {
                           Object this$meshes = this.getMeshes();
                           Object other$meshes = other.getMeshes();
                           if (this$meshes == null ? other$meshes == null : this$meshes.equals(other$meshes)) {
                              Object this$meshView = this.getMeshView();
                              Object other$meshView = other.getMeshView();
                              if (this$meshView == null ? other$meshView == null : this$meshView.equals(other$meshView)) {
                                 Object this$lastHoveredMesh = this.getLastHoveredMesh();
                                 Object other$lastHoveredMesh = other.getLastHoveredMesh();
                                 if (this$lastHoveredMesh == null ? other$lastHoveredMesh == null : this$lastHoveredMesh.equals(other$lastHoveredMesh)) {
                                    Object this$sharedProperties = this.getSharedProperties();
                                    Object other$sharedProperties = other.getSharedProperties();
                                    if (this$sharedProperties == null ? other$sharedProperties == null : this$sharedProperties.equals(other$sharedProperties)) {
                                       Object this$scene = this.getScene();
                                       Object other$scene = other.getScene();
                                       if (this$scene == null ? other$scene == null : this$scene.equals(other$scene)) {
                                          Object this$camera = this.getCamera();
                                          Object other$camera = other.getCamera();
                                          if (this$camera == null ? other$camera == null : this$camera.equals(other$camera)) {
                                             Object this$stageManager = this.getStageManager();
                                             Object other$stageManager = other.getStageManager();
                                             if (this$stageManager == null ? other$stageManager == null : this$stageManager.equals(other$stageManager)) {
                                                Object this$npcDefs = this.getNpcDefs();
                                                Object other$npcDefs = other.getNpcDefs();
                                                if (this$npcDefs == null ? other$npcDefs == null : this$npcDefs.equals(other$npcDefs)) {
                                                   Object this$seqDefs = this.getSeqDefs();
                                                   Object other$seqDefs = other.getSeqDefs();
                                                   if (this$seqDefs == null ? other$seqDefs == null : this$seqDefs.equals(other$seqDefs)) {
                                                      Object this$seqFrameDefs = this.getSeqFrameDefs();
                                                      Object other$seqFrameDefs = other.getSeqFrameDefs();
                                                      if (this$seqFrameDefs == null ? other$seqFrameDefs == null : this$seqFrameDefs.equals(other$seqFrameDefs)
                                                         )
                                                       {
                                                         Object this$savedMeshes = this.getSavedMeshes();
                                                         Object other$savedMeshes = other.getSavedMeshes();
                                                         if (this$savedMeshes == null ? other$savedMeshes == null : this$savedMeshes.equals(other$savedMeshes)) {
                                                            Object this$animator = this.getAnimator();
                                                            Object other$animator = other.getAnimator();
                                                            if (this$animator == null ? other$animator == null : this$animator.equals(other$animator)) {
                                                               Object this$SELECTED_COLOR = this.getSELECTED_COLOR();
                                                               Object other$SELECTED_COLOR = other.getSELECTED_COLOR();
                                                               if (this$SELECTED_COLOR == null
                                                                  ? other$SELECTED_COLOR == null
                                                                  : this$SELECTED_COLOR.equals(other$SELECTED_COLOR)) {
                                                                  Object this$timeline = this.getTimeline();
                                                                  Object other$timeline = other.getTimeline();
                                                                  return this$timeline == null ? other$timeline == null : this$timeline.equals(other$timeline);
                                                               } else {
                                                                  return false;
                                                               }
                                                            } else {
                                                               return false;
                                                            }
                                                         } else {
                                                            return false;
                                                         }
                                                      } else {
                                                         return false;
                                                      }
                                                   } else {
                                                      return false;
                                                   }
                                                } else {
                                                   return false;
                                                }
                                             } else {
                                                return false;
                                             }
                                          } else {
                                             return false;
                                          }
                                       } else {
                                          return false;
                                       }
                                    } else {
                                       return false;
                                    }
                                 } else {
                                    return false;
                                 }
                              } else {
                                 return false;
                              }
                           } else {
                              return false;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof RSMeshGroup;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + Float.floatToIntBits(this.getMODEL_SCALE());
      result = result * 59 + this.getCycle();
      result = result * 59 + this.getFrames();
      result = result * 59 + this.getCurrent();
      result = result * 59 + this.getTransformX();
      result = result * 59 + this.getTransformY();
      result = result * 59 + this.getTransformZ();
      result = result * 59 + this.getId();
      result = result * 59 + this.getFrameId();
      result = result * 59 + this.getI();
      Object $model = this.getModel();
      result = result * 59 + ($model == null ? 43 : $model.hashCode());
      Object $skeleton = this.getSkeleton();
      result = result * 59 + ($skeleton == null ? 43 : $skeleton.hashCode());
      Object $rsSkin = this.getRsSkin();
      result = result * 59 + ($rsSkin == null ? 43 : $rsSkin.hashCode());
      Object $textures = this.getTextures();
      result = result * 59 + ($textures == null ? 43 : $textures.hashCode());
      Object $triangles = this.getTriangles();
      result = result * 59 + ($triangles == null ? 43 : $triangles.hashCode());
      Object $originalTriangles = this.getOriginalTriangles();
      result = result * 59 + ($originalTriangles == null ? 43 : $originalTriangles.hashCode());
      Object $SELECTED_MATERIAL = this.getSELECTED_MATERIAL();
      result = result * 59 + ($SELECTED_MATERIAL == null ? 43 : $SELECTED_MATERIAL.hashCode());
      Object $meshes = this.getMeshes();
      result = result * 59 + ($meshes == null ? 43 : $meshes.hashCode());
      Object $meshView = this.getMeshView();
      result = result * 59 + ($meshView == null ? 43 : $meshView.hashCode());
      Object $lastHoveredMesh = this.getLastHoveredMesh();
      result = result * 59 + ($lastHoveredMesh == null ? 43 : $lastHoveredMesh.hashCode());
      Object $sharedProperties = this.getSharedProperties();
      result = result * 59 + ($sharedProperties == null ? 43 : $sharedProperties.hashCode());
      Object $scene = this.getScene();
      result = result * 59 + ($scene == null ? 43 : $scene.hashCode());
      Object $camera = this.getCamera();
      result = result * 59 + ($camera == null ? 43 : $camera.hashCode());
      Object $stageManager = this.getStageManager();
      result = result * 59 + ($stageManager == null ? 43 : $stageManager.hashCode());
      Object $npcDefs = this.getNpcDefs();
      result = result * 59 + ($npcDefs == null ? 43 : $npcDefs.hashCode());
      Object $seqDefs = this.getSeqDefs();
      result = result * 59 + ($seqDefs == null ? 43 : $seqDefs.hashCode());
      Object $seqFrameDefs = this.getSeqFrameDefs();
      result = result * 59 + ($seqFrameDefs == null ? 43 : $seqFrameDefs.hashCode());
      Object $savedMeshes = this.getSavedMeshes();
      result = result * 59 + ($savedMeshes == null ? 43 : $savedMeshes.hashCode());
      Object $animator = this.getAnimator();
      result = result * 59 + ($animator == null ? 43 : $animator.hashCode());
      Object $SELECTED_COLOR = this.getSELECTED_COLOR();
      result = result * 59 + ($SELECTED_COLOR == null ? 43 : $SELECTED_COLOR.hashCode());
      Object $timeline = this.getTimeline();
      return result * 59 + ($timeline == null ? 43 : $timeline.hashCode());
   }

   @Override
   public String toString() {
      return "RSMeshGroup(model="
         + this.getModel()
         + ", skeleton="
         + this.getSkeleton()
         + ", rsSkin="
         + this.getRsSkin()
         + ", textures="
         + this.getTextures()
         + ", MODEL_SCALE="
         + this.getMODEL_SCALE()
         + ", triangles="
         + this.getTriangles()
         + ", originalTriangles="
         + this.getOriginalTriangles()
         + ", SELECTED_MATERIAL="
         + this.getSELECTED_MATERIAL()
         + ", meshes="
         + this.getMeshes()
         + ", meshView="
         + this.getMeshView()
         + ", lastHoveredMesh="
         + this.getLastHoveredMesh()
         + ", sharedProperties="
         + this.getSharedProperties()
         + ", scene="
         + this.getScene()
         + ", camera="
         + this.getCamera()
         + ", stageManager="
         + this.getStageManager()
         + ", npcDefs="
         + this.getNpcDefs()
         + ", seqDefs="
         + this.getSeqDefs()
         + ", seqFrameDefs="
         + this.getSeqFrameDefs()
         + ", savedMeshes="
         + this.getSavedMeshes()
         + ", cycle="
         + this.getCycle()
         + ", frames="
         + this.getFrames()
         + ", current="
         + this.getCurrent()
         + ", transformX="
         + this.getTransformX()
         + ", transformY="
         + this.getTransformY()
         + ", transformZ="
         + this.getTransformZ()
         + ", id="
         + this.getId()
         + ", animator="
         + this.getAnimator()
         + ", frameId="
         + this.getFrameId()
         + ", i="
         + this.getI()
         + ", SELECTED_COLOR="
         + this.getSELECTED_COLOR()
         + ", timeline="
         + this.getTimeline()
         + ")";
   }
}
