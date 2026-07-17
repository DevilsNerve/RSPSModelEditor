package editor.exporter.mqo;

import editor.exporter.Exporter;
import editor.model.RSMaterial;
import editor.model.format.mqo.StateType;
import editor.rs.Model;
import editor.util.ColorUtils;
import editor.util.HSLColor;
import editor.util.MathUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javafx.scene.paint.Color;

public class MqoExporter implements Exporter {
   private final Model model;
   private final Map<RSMaterial, List<Integer>> materialMap = new LinkedHashMap<>();

   public MqoExporter(Model model) {
      this.model = model;
   }

   public Model getModel() {
      return this.model;
   }

   @Override
   public List<String> writeHeader() {
      List<String> result = new ArrayList<>();
      result.add("Metasequoia Document\nFormat Text Ver 1.1\n");
      return result;
   }

   public List<String> writeScene() {
      List<String> result = new ArrayList<>();
      result.add(
         "Scene {\n\tpos 6.85959339 -30.8681774 1500\n\tlookat 0 0 0\n\thead -3.1400\n\tpich 0.1900\n\tbank 0.0000\n\tortho 0\n\tzoom2 5.0000\n\tamb 0.250 0.250 0.250\n\tfrontclip 225.000015\n\tbackclip 45000\n\tdirlights 1 {\n\t\tlight {\n\t\t\tdir 0.408 0.408 0.816\n\t\t\tcolor 1.000 1.000 1.000\n\t\t}\n\t}\n}\n"
      );
      return result;
   }

   @Override
   public List<String> writeVertices() {
      List<String> result = new ArrayList<>();
      result.add("\tvertex " + this.model.vertexCount + " {");

      for (int vertex = 0; vertex < this.model.vertexCount; vertex++) {
         result.add(
            "\t".repeat(2)
               + this.model.verticesXCoordinate[vertex]
               + " "
               + this.model.verticesYCoordinate[vertex] * -1
               + " "
               + this.model.verticesZCoordinate[vertex] * -1
         );
      }

      result.add("\t}");
      return result;
   }

   @Override
   public List<String> writeFaces(StateType type) {
      this.model.computeUVCoordinates();
      List<String> result = new ArrayList<>();
      result.add("\tface " + this.model.triangleCount + " {");

      for (int i = 0; i < this.model.triangleCount; i++) {
         int faceA = this.model.faceIndicesC[i];
         int faceB = this.model.faceIndicesB[i];
         int faceC = this.model.faceIndicesA[i];
         int var10000;
         switch (type) {
            case MODEL:
               var10000 = this.getIndex(this.model.triangleColors[i]);
               break;
            case PRIORITY:
               var10000 = this.model.trianglePriorities[i];
               break;
            case TRIANGLE_SKIN:
               var10000 = this.model.triangleSkin[i];
               break;
            case TEXTURE:
               int info = this.model.triangleInfo[i];
               var10000 = info < 2 ? 256 : info >> 2;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         int materialIndex = var10000;
         if (this.model.triangleInfo[i] >= 2 && type == StateType.MODEL) {
            this.model.textureUCoordinates[i][0] = this.getFractional(this.model.textureUCoordinates[i][0]);
            this.model.textureUCoordinates[i][1] = this.getFractional(this.model.textureUCoordinates[i][1]);
            this.model.textureUCoordinates[i][2] = this.getFractional(this.model.textureUCoordinates[i][2]);
            this.model.textureVCoordinates[i][0] = this.getFractional(this.model.textureVCoordinates[i][0]);
            this.model.textureVCoordinates[i][1] = this.getFractional(this.model.textureVCoordinates[i][1]);
            this.model.textureVCoordinates[i][2] = this.getFractional(this.model.textureVCoordinates[i][2]);
            result.add(
               "\t".repeat(2)
                  + "3 V("
                  + faceA
                  + " "
                  + faceB
                  + " "
                  + faceC
                  + ") M("
                  + materialIndex
                  + ") UV("
                  + this.model.textureUCoordinates[i][2]
                  + " "
                  + this.model.textureVCoordinates[i][2]
                  + " "
                  + this.model.textureUCoordinates[i][1]
                  + " "
                  + this.model.textureVCoordinates[i][1]
                  + " "
                  + this.model.textureUCoordinates[i][0]
                  + " "
                  + this.model.textureVCoordinates[i][0]
                  + ")"
            );
         } else {
            result.add("\t".repeat(2) + "3 V(" + faceA + " " + faceB + " " + faceC + ") M(" + materialIndex + ")");
         }
      }

      if (type == StateType.MODEL || type == StateType.TEXTURE) {
         for (int i = this.model.texturedFaces - 1; i >= 0; i--) {
            int a = this.model.textureVertexA[i];
            int b = this.model.textureVertexB[i];
            int c = this.model.textureVertexC[i];
            result.add("\t".repeat(2) + "3 V(" + a + " " + b + " " + c + ") M(255)");
         }
      }

      result.add("\t}");
      return result;
   }

   private float getFractional(float value) {
      return value % 1.0F;
   }

   @Override
   public List<String> writeMaterials() {
      List<String> result = new ArrayList<>();
      this.generateRandomPalette();

      for (int i = 0; i < this.model.triangleCount; i++) {
         int color = this.model.triangleColors[i];
         int alpha = this.model.triangleAlpha != null ? this.model.triangleAlpha[i] : 255;
         boolean textured = this.model.triangleInfo != null && this.model.triangleInfo[i] >= 2;
         RSMaterial material = new RSMaterial(color, alpha, textured);
         this.materialMap.computeIfAbsent(material, k -> new ArrayList<>()).add(i);
      }

      result.add("Material " + this.materialMap.size() + " {");
      int index = 0;

      for (RSMaterial material : this.materialMap.keySet()) {
         int id = material.id();
         String materialName = index >= 255 ? "mat" + id : "material" + index;
         if (material.textured()) {
            result.add(
               "\t\"" + materialName + "\" shader(3) col(1.000 1.000 1.000 1.000) dif(0.5) amb(0.250) emi(0.45) spc(0.000) power(5.00) tex(\"" + id + ".png\")"
            );
         } else {
            Color color = ColorUtils.hslToColor(id, material.alpha());
            result.add(
               "\t\""
                  + materialName
                  + "\" shader(3) col("
                  + color.getRed()
                  + " "
                  + color.getGreen()
                  + " "
                  + color.getBlue()
                  + " "
                  + color.getOpacity()
                  + ") dif(0.5) amb(0.250) emi(0.45) spc(0.000) power(5.00)"
            );
            index++;
         }
      }

      result.add("}");
      return result;
   }

   @Override
   public List<String> writeWeights() {
      if (this.model.vertexWeights == null) {
         return null;
      }

      List<String> result = new ArrayList<>();
      result.add("\tvertexattr {");
      result.add("\t".repeat(2) + "weit {");
      System.out.println(Arrays.toString(this.model.vertexWeights));

      for (int vertex = 0; vertex < this.model.vertexCount; vertex++) {
         float mappedWeight = MathUtils.map(this.model.vertexWeights[vertex], 0.0F, 255.0F, 0.0F, 0.255F);
         result.add("\t".repeat(3) + vertex + " " + mappedWeight);
      }

      result.add("\t}");
      result.add("}");
      return result;
   }

   public List<String> writeModelHeader() {
      return List.of("Object \"MODEL " + this.model.getModelId() + "\" {");
   }

   public List<String> writePriorityHeader() {
      return List.of("Object \"PRIORITY\" {", "\tvisible 0");
   }

   public List<String> writeTSkinHeader() {
      return List.of("Object \"TSKIN\" {", "\tvisible 0");
   }

   public List<String> writeObjectFooter() {
      return List.of("}");
   }

   @Override
   public List<String> writeModel() {
      return Stream.of(this.writeModelHeader(), this.writeVertices(), this.writeFaces(StateType.MODEL), this.writeWeights(), this.writeObjectFooter())
         .filter(Objects::nonNull)
         .flatMap(Collection::stream)
         .collect(Collectors.toList());
   }

   @Override
   public List<String> writePriorities() {
      return this.model.trianglePriorities == null
         ? null
         : Stream.of(this.writePriorityHeader(), this.writeVertices(), this.writeFaces(StateType.PRIORITY), this.writeObjectFooter())
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .collect(Collectors.toList());
   }

   @Override
   public List<String> writeTSkins() {
      return this.model.triangleSkin == null
         ? null
         : Stream.of(this.writeTSkinHeader(), this.writeVertices(), this.writeFaces(StateType.TRIANGLE_SKIN), this.writeObjectFooter())
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .collect(Collectors.toList());
   }

   @Override
   public List<String> writeTexIndices() {
      return this.model.texturedFaces == 0
         ? null
         : Stream.of(this.writeTexIndicesHeader(), this.writeVertices(), this.writeFaces(StateType.TEXTURE), this.writeObjectFooter())
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .collect(Collectors.toList());
   }

   private List<String> writeTexIndicesHeader() {
      return List.of("Object \"TEXTURE\" {", "\tvisible 0");
   }

   @Override
   public List<String> writeFooter() {
      return List.of("Eof");
   }

   @Override
   public List<String> write() {
      return Stream.of(
            this.writeHeader(),
            this.writeScene(),
            this.writeMaterials(),
            this.writeModel(),
            this.writePriorities(),
            this.writeTSkins(),
            this.writeTexIndices(),
            this.writeFooter()
         )
         .filter(Objects::nonNull)
         .flatMap(Collection::stream)
         .collect(Collectors.toList());
   }

   private int getIndex(int materialId) {
      int index = 0;

      for (RSMaterial material : this.materialMap.keySet()) {
         if (material.id() == materialId) {
            return index;
         }

         index++;
      }

      return 0;
   }

   private void generateRandomPalette() {
      IntStream.rangeClosed(0, 255).forEach(x -> {
         int hue = (int)MathUtils.map(x, 0.0F, 31.0F, 0.0F, 360.0F);
         java.awt.Color hslColor = HSLColor.toRGB(hue, 10 + x % 40 + x % 35, 10 + x % 35 + x % 40);
         int hsl = ColorUtils.colorToHSL(Color.rgb(hslColor.getRed(), hslColor.getGreen(), hslColor.getBlue()));
         RSMaterial material = new RSMaterial(hsl, 0, false);
         this.materialMap.put(material, new ArrayList<>());
      });
   }
}
