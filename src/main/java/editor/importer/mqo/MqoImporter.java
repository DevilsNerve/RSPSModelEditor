package editor.importer.mqo;

import editor.importer.Importer;
import editor.math.Vector3i;
import editor.model.IndexedTextureInfo;
import editor.model.RSMaterial;
import editor.model.TriangleUV;
import editor.model.format.mqo.MqoFace;
import editor.model.format.mqo.MqoVertex;
import editor.model.format.mqo.StateType;
import editor.rs.Model;
import editor.util.ColorUtils;
import editor.util.MathUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javafx.scene.paint.Color;
import one.util.streamex.IntStreamEx;
import org.apache.commons.math3.geometry.euclidean.threed.Vector3D;

public class MqoImporter implements Importer {
   private final Path path;
   private final String FACE_REGEX = "\\d (?:V\\()(\\d+ \\d+ \\d+)(?:\\)) (?:M\\()([-]?\\d+)(?:\\))(?: UV\\()?((?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)?)?(?:\\)?)";
   private final String MATERIAL_REGEX = "\"(?:.*?)\" shader\\(\\d\\) col\\(([0-9]\\d*(?:\\.\\d+)? [0-9]\\d*(?:\\.\\d+)? [0-9]\\d*(?:\\.\\d+)? [0-9]\\d*(?:\\.\\d+)?)\\)? dif\\([0-9]\\d*(?:\\.\\d+)\\) amb\\([0-9]\\d*(?:\\.\\d+)\\) emi\\([0-9]\\d*(?:\\.\\d+)\\) spc\\([0-9]\\d*(?:\\.\\d+)\\) power\\([0-9]\\d*(?:\\.\\d+)\\)( tex.+)?";
   private final String TEXTURE_REGEX = "(\\d+).png|jpg";
   private final Pattern FACE_PATTERN = Pattern.compile(
      "\\d (?:V\\()(\\d+ \\d+ \\d+)(?:\\)) (?:M\\()([-]?\\d+)(?:\\))(?: UV\\()?((?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)? (?:-)?[0-9]\\d*(?:\\.\\d+)?)?(?:\\)?)"
   );
   private final Pattern MATERIAL_PATTERN = Pattern.compile(
      "\"(?:.*?)\" shader\\(\\d\\) col\\(([0-9]\\d*(?:\\.\\d+)? [0-9]\\d*(?:\\.\\d+)? [0-9]\\d*(?:\\.\\d+)? [0-9]\\d*(?:\\.\\d+)?)\\)? dif\\([0-9]\\d*(?:\\.\\d+)\\) amb\\([0-9]\\d*(?:\\.\\d+)\\) emi\\([0-9]\\d*(?:\\.\\d+)\\) spc\\([0-9]\\d*(?:\\.\\d+)\\) power\\([0-9]\\d*(?:\\.\\d+)\\)( tex.+)?"
   );
   private final Pattern TEXTURE_PATTERN = Pattern.compile("(\\d+).png|jpg");

   public MqoImporter(Path path) {
      this.path = path;
   }

   @Override
   public MqoVertex readVertex(String line) {
      String[] data = line.split(" ");
      return new MqoVertex((int)Double.parseDouble(data[0]), (int)Double.parseDouble(data[1]) * -1, (int)Double.parseDouble(data[2]) * -1);
   }

   @Override
   public MqoFace readFace(String line, boolean reverse) {
      Matcher matcher = this.FACE_PATTERN.matcher(line);
      if (!matcher.matches()) {
         System.err.println("pattern didn't match " + line);
         return null;
      }

      String[] indicesData = matcher.group(1).split(" ");
      Vector3i indices;
      if (reverse) {
         indices = new Vector3i(Integer.parseInt(indicesData[2]), Integer.parseInt(indicesData[1]), Integer.parseInt(indicesData[0]));
      } else {
         indices = new Vector3i(Integer.parseInt(indicesData[0]), Integer.parseInt(indicesData[1]), Integer.parseInt(indicesData[2]));
      }

      int materialIndex = Integer.parseInt(matcher.group(2));
      String uvGroup = matcher.group(3);
      TriangleUV uv = null;
      if (uvGroup != null) {
         String[] uvData = uvGroup.split(" ");
         float[] u = new float[]{Float.parseFloat(uvData[0]), Float.parseFloat(uvData[2]), Float.parseFloat(uvData[4])};
         float[] v = new float[]{Float.parseFloat(uvData[1]), Float.parseFloat(uvData[3]), Float.parseFloat(uvData[5])};
         uv = new TriangleUV(u[2], u[1], u[0], v[2], v[1], v[0]);
      }

      return new MqoFace(indices, materialIndex, uv);
   }

   @Override
   public RSMaterial readMaterial(String line) {
      Matcher matcher = this.MATERIAL_PATTERN.matcher(line);
      if (!matcher.matches()) {
         System.out.println("Didn't match for " + line);
         return null;
      }

      String[] colorData = matcher.group(1).split(" ");
      Color color = new Color(
         Double.parseDouble(colorData[0]), Double.parseDouble(colorData[1]), Double.parseDouble(colorData[2]), Double.parseDouble(colorData[3])
      );
      Map<Color, Integer> table = ColorUtils.getRGBToHSLTable();
      int hsl = table.get(color) == null ? ColorUtils.colorToHSL(color) : table.get(color);
      int alpha = (int)(color.getOpacity() * 255.0);
      String texGroup = matcher.group(2);
      int textureId = -1;
      if (texGroup != null) {
         Matcher textureMatcher = this.TEXTURE_PATTERN.matcher(texGroup);
         textureId = textureMatcher.find() ? Integer.parseInt(texGroup.substring(textureMatcher.start(), textureMatcher.end() - 4)) : -1;
      }

      boolean textured = textureId != -1;
      return new RSMaterial(textured ? textureId : hsl, alpha, textured);
   }

   @Override
   public int readWeight(String line) {
      return (int)MathUtils.map(Float.parseFloat(line.split(" ")[1]), 0.0F, 0.255F, 0.0F, 255.0F);
   }

   @Override
   public byte readPriority(String line) {
      Matcher matcher = this.FACE_PATTERN.matcher(line);
      return !matcher.matches() ? -1 : Byte.parseByte(matcher.group(2));
   }

   @Override
   public int readTSkin(String line) {
      Matcher matcher = this.FACE_PATTERN.matcher(line);
      return !matcher.matches() ? -1 : Integer.parseInt(matcher.group(2));
   }

   @Override
   public IndexedTextureInfo readTexIndices(String line) {
      MqoFace face = this.readFace(line, false);
      return new IndexedTextureInfo(face.materialIndex(), face.indices());
   }

   @Override
   public Model read() throws IOException {
      Model model = new Model();
      List<String> lines = Files.readAllLines(this.path);
      List<MqoVertex> vertices = new ArrayList<>();
      List<MqoFace> faces = new ArrayList<>();
      List<RSMaterial> materials = new ArrayList<>();
      List<Integer> weights = new ArrayList<>();
      List<Byte> priorities = new ArrayList<>();
      List<Integer> triangleSkins = new ArrayList<>();
      List<IndexedTextureInfo> textureIndices = new ArrayList<>();
      MqoImporter.State state = MqoImporter.State.SKIP;
      StateType type = StateType.MODEL;

      for (String line : lines) {
         line = line.trim();
         MqoImporter.State determinedState = this.determineState(line);
         StateType determinedType = this.determineType(line);
         if (determinedState.name().matches("\\w+\\b(?<!\\bSKIP|END_READING)")) {
            state = determinedState;
         } else if (determinedState == MqoImporter.State.END_READING) {
            state = MqoImporter.State.SKIP;
         } else {
            if (determinedType != null) {
               type = determinedType;
            }

            switch (state) {
               case READING_VERTICES:
                  if (type == StateType.MODEL) {
                     vertices.add(this.readVertex(line));
                  }
                  break;
               case READING_FACES:
                  switch (type) {
                     case MODEL:
                        faces.add(this.readFace(line, true));
                        continue;
                     case PRIORITY:
                        priorities.add(this.readPriority(line));
                        continue;
                     case TRIANGLE_SKIN:
                        triangleSkins.add(this.readTSkin(line));
                        continue;
                     case TEXTURE:
                        textureIndices.add(this.readTexIndices(line));
                     default:
                        continue;
                  }
               case READING_MATERIALS:
                  materials.add(this.readMaterial(line));
                  break;
               case READING_WEIGHTS:
                  weights.add(this.readWeight(line));
            }
         }
      }

      boolean generateTextureCoordinates = true;
      int vertexCount = vertices.size();
      System.err.println("Vertex count = " + vertexCount);
      model.vertexCount = vertexCount;
      model.verticesXCoordinate = new int[vertexCount];
      model.verticesYCoordinate = new int[vertexCount];
      model.verticesZCoordinate = new int[vertexCount];
      boolean hasWeights = !weights.isEmpty();
      if (hasWeights) {
         model.vertexWeights = new int[vertexCount];
      }

      for (int i = 0; i < vertexCount; i++) {
         MqoVertex vertex = vertices.get(i);
         model.verticesXCoordinate[i] = vertex.x();
         model.verticesYCoordinate[i] = vertex.y();
         model.verticesZCoordinate[i] = vertex.z();
         if (hasWeights && weights.size() > i) {
            model.vertexWeights[i] = weights.get(i);
         }
      }

      int faceCount = faces.size();
      model.triangleCount = faceCount;
      model.faceIndicesA = new int[faceCount];
      model.faceIndicesB = new int[faceCount];
      model.faceIndicesC = new int[faceCount];
      model.triangleColors = new short[faceCount];
      model.triangleInfo = new int[faceCount];
      boolean hasAlpha = materials.stream().filter(Objects::nonNull).anyMatch(material -> material.alpha() != 255);
      boolean hasPriorities = !priorities.isEmpty();
      boolean hasTriangleSkins = !triangleSkins.isEmpty();
      if (hasAlpha) {
         model.triangleAlpha = new int[faceCount];
      }

      if (hasPriorities) {
         model.trianglePriorities = new byte[faceCount];
      }

      if (hasTriangleSkins) {
         model.triangleSkin = new int[faceCount];
      }

      for (int i = 0; i < faceCount; i++) {
         MqoFace face = faces.get(i);
         Vector3i indices = face.indices();
         RSMaterial material = materials.get(face.materialIndex());
         model.faceIndicesA[i] = indices.getX();
         model.faceIndicesB[i] = indices.getY();
         model.faceIndicesC[i] = indices.getZ();
         if (material != null) {
            model.triangleColors[i] = (short)material.id();
            if (hasAlpha) {
               model.triangleAlpha[i] = material.alpha();
            }
         }

         if (hasTriangleSkins && triangleSkins.size() > i) {
            model.triangleSkin[i] = triangleSkins.get(i);
         }

         if (hasPriorities && priorities.size() > i) {
            model.trianglePriorities[i] = priorities.get(i);
         }
      }

      if (generateTextureCoordinates) {
         Map<Integer, List<Vector3i>> coordinateMap = new HashMap<>();

         for (int i = 0; i < faceCount; i++) {
            MqoFace face = faces.get(i);
            TriangleUV uv = face.uv();
            if (uv != null) {
               TriangleUV normalizedUv = uv.normalize();
               List<Vector3i> texIndices = model.computePMNFromUV(i, normalizedUv);
               texIndices.forEach(texIndex -> {
                  if (texIndex.getX() == 85682) {
                     System.out.println("Found " + texIndices);
                     System.out.println("UV = " + normalizedUv);
                  }
               });
               coordinateMap.put(i, texIndices);
            }
         }

         int len = coordinateMap.size() * 3;
         List<Integer> newVerticesX = new ArrayList<>(vertexCount + len);
         List<Integer> newVerticesY = new ArrayList<>(vertexCount + len);
         List<Integer> newVerticesZ = new ArrayList<>(vertexCount + len);
         model.texturedFaces = len / 3;
         model.textureVertexA = new short[len / 3];
         model.textureVertexB = new short[len / 3];
         model.textureVertexC = new short[len / 3];

         for (int i = 0; i < vertexCount; i++) {
            newVerticesX.add(model.verticesXCoordinate[i]);
            newVerticesY.add(model.verticesYCoordinate[i]);
            newVerticesZ.add(model.verticesZCoordinate[i]);
         }

         int mask = 2;
         List<Vector3i> allCoordinates = coordinateMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
         Vector3i largest = allCoordinates.stream()
            .max(Comparator.comparingInt(Vector3i::getX).thenComparingInt(Vector3i::getY).thenComparingInt(Vector3i::getZ))
            .orElse(null);
         Vector3i smallest = allCoordinates.stream()
            .min(Comparator.comparingInt(Vector3i::getX).thenComparingInt(Vector3i::getY).thenComparingInt(Vector3i::getZ))
            .orElse(null);
         System.out.println("Largest = " + largest);
         System.out.println("Smallest = " + smallest);

         for (Entry<Integer, List<Vector3i>> entry : coordinateMap.entrySet()) {
            int index = entry.getKey();
            List<Vector3i> coordinates = entry.getValue();

            for (int i = 0; i < 3; i++) {
               Vector3i coordinate = coordinates.get(i);
               if (coordinate.getX() == 85682) {
                  Vector3D p1 = new Vector3D(18991.0, -31009.0, 5516.0);
                  Vector3D p2 = new Vector3D(85682.0, -139543.0, 23284.0);
                  Vector3D p3 = new Vector3D(12961.0, -21232.0, 3841.0);
                  TriangleUV result = model.computeUv1(index, p1, p2, p3);
                  System.out.println("Result = " + result);
                  p1 = p1.scalarMultiply(0.5);
                  p2 = p2.scalarMultiply(0.5);
                  p3 = p3.scalarMultiply(0.5);
                  TriangleUV result1 = model.computeUv1(index, p1, p2, p3);
                  System.out.println("Result 1 = " + result1);
               }

               newVerticesX.add(coordinate.getX());
               newVerticesY.add(coordinate.getY());
               newVerticesZ.add(coordinate.getZ());
            }

            int size = newVerticesX.size();
            model.triangleInfo[index] = mask;
            model.textureVertexA[mask >> 2] = (short)(size - 3);
            model.textureVertexB[mask >> 2] = (short)(size - 2);
            model.textureVertexC[mask >> 2] = (short)(size - 1);
            mask += 4;
         }

         int newLen = newVerticesX.size();
         model.verticesXCoordinate = new int[newLen];
         model.verticesYCoordinate = new int[newLen];
         model.verticesZCoordinate = new int[newLen];
         model.vertexCount = newLen;
         if (model.vertexWeights != null) {
            int[] newWeights = new int[newLen];
            System.arraycopy(model.vertexWeights, 0, newWeights, 0, model.vertexWeights.length);
            model.vertexWeights = newWeights;
         }

         for (int i = 0; i < newLen; i++) {
            model.verticesXCoordinate[i] = newVerticesX.get(i);
            model.verticesYCoordinate[i] = newVerticesY.get(i);
            model.verticesZCoordinate[i] = newVerticesZ.get(i);
         }
      } else {
         int count = model.triangleCount;
         model.textureVertexA = new short[count];
         model.textureVertexB = new short[count];
         model.textureVertexC = new short[count];

         for (int i = 0; i < textureIndices.size(); i++) {
            IndexedTextureInfo textureInfo = textureIndices.get(i);
            if (i < count && textureInfo.index() < 255) {
               int index = textureInfo.index();
               Vector3i texIndices = textureIndices.get(textureIndices.size() - 1 - index).textureIndices();
               int mask = 2 + index * 4;
               model.triangleInfo[i] = mask;
               model.textureVertexA[mask >> 2] = (short)texIndices.getX();
               model.textureVertexB[mask >> 2] = (short)texIndices.getY();
               model.textureVertexC[mask >> 2] = (short)texIndices.getZ();
            }
         }

         model.textureVertexA = IntStreamEx.of(model.textureVertexA).filter(num -> num != 0).toShortArray();
         model.textureVertexB = IntStreamEx.of(model.textureVertexB).filter(num -> num != 0).toShortArray();
         model.textureVertexC = IntStreamEx.of(model.textureVertexC).filter(num -> num != 0).toShortArray();
         model.texturedFaces = model.textureVertexA.length;
      }

      return model;
   }

   private MqoImporter.State determineState(String line) {
      if (line.startsWith("}")) {
         return MqoImporter.State.END_READING;
      }

      MqoImporter.State state = MqoImporter.State.SKIP;
      if (line.matches("vertex \\d+ \\{")) {
         state = MqoImporter.State.READING_VERTICES;
      } else if (line.matches("face \\d+ \\{")) {
         state = MqoImporter.State.READING_FACES;
      } else if (line.matches("Material \\d+ \\{")) {
         state = MqoImporter.State.READING_MATERIALS;
      } else if (line.startsWith("weit")) {
         state = MqoImporter.State.READING_WEIGHTS;
      }

      return state;
   }

   private StateType determineType(String line) {
      if (line.contains("MODEL")) {
         return StateType.MODEL;
      } else if (line.contains("PRIORITY")) {
         return StateType.PRIORITY;
      } else if (line.contains("TSKIN")) {
         return StateType.TRIANGLE_SKIN;
      } else {
         return line.contains("TEXTURE") ? StateType.TEXTURE : null;
      }
   }

   private enum State {
      SKIP,
      END_READING,
      READING_VERTICES,
      READING_FACES,
      READING_MATERIALS,
      READING_WEIGHTS,
      READING_TEXTURE;
   }
}
