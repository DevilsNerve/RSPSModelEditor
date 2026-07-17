package editor.rs;

import editor.highrev.EmissiveTriangle;
import editor.math.Vector3i;
import editor.model.InformativeTriangle;
import editor.model.TriangleUV;
import editor.model.Vertex;
import editor.util.buffer.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javafx.geometry.Point3D;
import javafx.scene.paint.Color;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import one.util.streamex.IntStreamEx;
import org.apache.commons.math3.geometry.euclidean.threed.Vector3D;

public class Model {
   public VertexNormal[] vertexNormals;
   public FaceNormal[] faceNormals;
   private static final Map<Integer, Integer> weightMap = new HashMap<>();
   public float[][] textureUCoordinates;
   public float[][] textureVCoordinates;
   public int[] particleVertices;
   private boolean oldModel = true;
   private byte[] texture_render_type;
   public boolean scaling;
   public EmissiveTriangle[] emitters;
   public int version;
   public int numUVCoords;
   public int maxDepth;
   private int modelId;
   public short[] faceMaterial;
   public short[] faceTexture;
   public short[] textureMap;
   public byte[] faceTextureMasks;
   public int[] particle_vertices;
   public static int anInt1620;
   public static Model EMPTY_MODEL = new Model();
   public int vertexCount;
   public int triangleCount;
   public int[] verticesXCoordinate;
   public int[] verticesYCoordinate;
   public int[] verticesZCoordinate;
   public int[] faceIndicesA;
   public int[] faceIndicesB;
   public int[] faceIndicesC;
   public int[] triangle_hue_a;
   public int[] triangle_hue_b;
   public int[] triangle_hue_c;
   public int[] triangleInfo;
   public byte[] trianglePriorities;
   public int[] triangleAlpha;
   public short[] triangleColors;
   public byte modelPriority = 0;
   public int texturedFaces;
   public short[] textureVertexA;
   public short[] textureVertexB;
   public short[] textureVertexC;
   public int min_x;
   public int max_x;
   public int max_z;
   public int min_z;
   public int diagonal_2D;
   public int max_y;
   public int scene_depth;
   public int diagonal_3D;
   public int obj_height;
   public int[] vertexWeights;
   public int[] triangleSkin;
   public int[][] labelVertices;
   public int[][] faceSkin;
   public boolean within_tile;
   public byte[] header_data;
   public int header_vertices;
   public int header_faces;
   public int header_texture_faces;

   public static Color rs2HSBToColor(short hsb, int alpha) {
      int transparency = alpha;
      if (transparency <= 0) {
         transparency = 255;
      }

      int hue = hsb >> 10 & 63;
      int sat = hsb >> 7 & 7;
      int bri = hsb & 127;
      java.awt.Color awtCol = java.awt.Color.getHSBColor(hue / 63.0F, sat / 7.0F, bri / 127.0F);
      double r = awtCol.getRed() / 255.0;
      double g = awtCol.getGreen() / 255.0;
      double b = awtCol.getBlue() / 255.0;
      return Color.color(r, g, b, transparency / 255.0);
   }

   public boolean uvBetween(int face, double uLower, double uUpper, double vLower, double vUpper) {
      float u1 = this.textureUCoordinates[face][0];
      float u2 = this.textureUCoordinates[face][1];
      float u3 = this.textureUCoordinates[face][2];
      float v1 = this.textureVCoordinates[face][0];
      float v2 = this.textureVCoordinates[face][1];
      float v3 = this.textureVCoordinates[face][2];
      return u1 >= uLower
         && u1 <= uUpper
         && u2 >= uLower
         && u2 <= uUpper
         && u3 >= uLower
         && u3 <= uUpper
         && v1 >= vLower
         && v1 <= vUpper
         && v2 >= vLower
         && v2 <= vUpper
         && v3 >= vLower
         && v3 <= vUpper;
   }

   public static Model decode(byte[] data, int id) {
      Model model = new Model();

      try {
         System.out.println("ID = " + id);
         if (data[data.length - 1] == -1 && data[data.length - 2] == -1 && data[data.length - 3] == -1) {
            model.decode317Custom(data, id);
         } else if (data[data.length - 1] == -1 && data[data.length - 2] == -1) {
            model.decodeNew(data, id);
         } else {
            model.decode317(data, id);
         }

         model.applyGroups();
         if (model.particleVertices == null) {
            model.particleVertices = new int[model.vertexCount];
         }
      } catch (Exception e) {
         System.err.println("EXCEPTION!");
         e.printStackTrace();
      }

      return model;
   }

   public void computeNormals() {
      if (this.vertexNormals == null) {
         this.vertexNormals = new VertexNormal[this.vertexCount];

         for (int var1 = 0; var1 < this.vertexCount; var1++) {
            this.vertexNormals[var1] = new VertexNormal();
         }

         for (int var171 = 0; var171 < this.triangleCount; var171++) {
            int vertexA = this.faceIndicesA[var171];
            int vertexB = this.faceIndicesB[var171];
            int vertexC = this.faceIndicesC[var171];
            int xA = this.verticesXCoordinate[vertexB] - this.verticesXCoordinate[vertexA];
            int yA = this.verticesYCoordinate[vertexB] - this.verticesYCoordinate[vertexA];
            int zA = this.verticesZCoordinate[vertexB] - this.verticesZCoordinate[vertexA];
            int xB = this.verticesXCoordinate[vertexC] - this.verticesXCoordinate[vertexA];
            int yB = this.verticesYCoordinate[vertexC] - this.verticesYCoordinate[vertexA];
            int zB = this.verticesZCoordinate[vertexC] - this.verticesZCoordinate[vertexA];
            int var11 = yA * zB - yB * zA;
            int var12 = zA * xB - zB * xA;

            int var13;
            for (var13 = xA * yB - xB * yA; var11 > 8192 || var12 > 8192 || var13 > 8192 || var11 < -8192 || var12 < -8192 || var13 < -8192; var13 >>= 1) {
               var11 >>= 1;
               var12 >>= 1;
            }

            int length = (int)Math.sqrt(var11 * var11 + var12 * var12 + var13 * var13);
            if (length <= 0) {
               length = 1;
            }

            var11 = var11 * 256 / length;
            var12 = var12 * 256 / length;
            var13 = var13 * 256 / length;
            int var15;
            if (this.triangleInfo == null) {
               var15 = 0;
            } else {
               var15 = this.triangleInfo[var171];
            }

            if (var15 == 0) {
               VertexNormal var16 = this.vertexNormals[vertexA];
               var16.x += var11;
               var16.y += var12;
               var16.z += var13;
               var16.magnitude++;
               var16 = this.vertexNormals[vertexB];
               var16.x += var11;
               var16.y += var12;
               var16.z += var13;
               var16.magnitude++;
               var16 = this.vertexNormals[vertexC];
               var16.x += var11;
               var16.y += var12;
               var16.z += var13;
               var16.magnitude++;
            } else if (var15 == 1) {
               if (this.faceNormals == null) {
                  this.faceNormals = new FaceNormal[this.triangleCount];
               }

               FaceNormal var17x = this.faceNormals[var171] = new FaceNormal();
               var17x.x = var11;
               var17x.y = var12;
               var17x.z = var13;
            }
         }
      }
   }

   public void computeTextureUVCoordinates() {
      this.textureUCoordinates = new float[this.triangleCount][];
      this.textureVCoordinates = new float[this.triangleCount][];

      for (int i = 0; i < this.triangleCount; i++) {
         int textureCoordinate;
         if (this.faceTexture == null) {
            textureCoordinate = -1;
         } else {
            textureCoordinate = this.faceTexture[i];
         }

         int textureIdx;
         if (this.faceMaterial == null) {
            textureIdx = -1;
         } else {
            textureIdx = this.faceMaterial[i] & '\uffff';
         }

         if (textureIdx != -1) {
            float[] u = new float[3];
            float[] v = new float[3];
            if (textureCoordinate == -1) {
               u[0] = 0.0F;
               v[0] = 1.0F;
               u[1] = 1.0F;
               v[1] = 1.0F;
               u[2] = 0.0F;
               v[2] = 0.0F;
            } else {
               textureCoordinate &= 255;
               short textureRenderType = 0;
               if (this.textureMap != null) {
                  textureRenderType = this.textureMap[textureCoordinate];
               }

               if (textureRenderType == 0) {
                  int faceVertexIdx1 = this.faceIndicesA[i];
                  int faceVertexIdx2 = this.faceIndicesB[i];
                  int faceVertexIdx3 = this.faceIndicesC[i];
                  short texturedFaceVertexIdx1 = this.textureVertexA[textureCoordinate];
                  short texturedFaceVertexIdx2 = this.textureVertexB[textureCoordinate];
                  short texturedFaceVertexIdx3 = this.textureVertexC[textureCoordinate];
                  float triangleX = this.verticesXCoordinate[texturedFaceVertexIdx1];
                  float triangleY = this.verticesYCoordinate[texturedFaceVertexIdx1];
                  float triangleZ = this.verticesZCoordinate[texturedFaceVertexIdx1];
                  float tx2_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx2] - triangleX;
                  float ty2_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx2] - triangleY;
                  float tz2_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx2] - triangleZ;
                  float tx3_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx3] - triangleX;
                  float ty3_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx3] - triangleY;
                  float tz3_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx3] - triangleZ;
                  float v1_t1 = this.verticesXCoordinate[faceVertexIdx1] - triangleX;
                  float vy_t1 = this.verticesYCoordinate[faceVertexIdx1] - triangleY;
                  float vz_t1 = this.verticesZCoordinate[faceVertexIdx1] - triangleZ;
                  float vx2_tx1 = this.verticesXCoordinate[faceVertexIdx2] - triangleX;
                  float vy2_ty1 = this.verticesYCoordinate[faceVertexIdx2] - triangleY;
                  float vz2_tz1 = this.verticesZCoordinate[faceVertexIdx2] - triangleZ;
                  float vx3_tx1 = this.verticesXCoordinate[faceVertexIdx3] - triangleX;
                  float vy3_ty1 = this.verticesYCoordinate[faceVertexIdx3] - triangleY;
                  float vz3_tz1 = this.verticesZCoordinate[faceVertexIdx3] - triangleZ;
                  float f_897_ = ty2_ty1 * tz3_tz1 - tz2_tz1 * ty3_ty1;
                  float f_898_ = tz2_tz1 * tx3_tx1 - tx2_tx1 * tz3_tz1;
                  float f_899_ = tx2_tx1 * ty3_ty1 - ty2_ty1 * tx3_tx1;
                  float f_900_ = ty3_ty1 * f_899_ - tz3_tz1 * f_898_;
                  float f_901_ = tz3_tz1 * f_897_ - tx3_tx1 * f_899_;
                  float f_902_ = tx3_tx1 * f_898_ - ty3_ty1 * f_897_;
                  float f_903_ = 1.0F / (f_900_ * tx2_tx1 + f_901_ * ty2_ty1 + f_902_ * tz2_tz1);
                  u[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
                  u[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
                  u[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
                  f_900_ = ty2_ty1 * f_899_ - tz2_tz1 * f_898_;
                  f_901_ = tz2_tz1 * f_897_ - tx2_tx1 * f_899_;
                  f_902_ = tx2_tx1 * f_898_ - ty2_ty1 * f_897_;
                  f_903_ = 1.0F / (f_900_ * tx3_tx1 + f_901_ * ty3_ty1 + f_902_ * tz3_tz1);
                  v[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
                  v[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
                  v[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
               }
            }

            this.textureUCoordinates[i] = u;
            this.textureVCoordinates[i] = v;
         }
      }
   }

   public InformativeTriangle computePossibleTriangle(InformativeTriangle lookupTriangle, List<InformativeTriangle> precomputed) {
      List<InformativeTriangle> possibleTriangles = new ArrayList<>();
      double eps = 0.001;

      for (int i = 0; i < 3; i++) {
         Vertex vertex = lookupTriangle.getVertices().get(i);
         Set<InformativeTriangle> possibleTrianglesForVertex = new HashSet<>();

         for (InformativeTriangle triangle : precomputed) {
            if (this.approxEquals(vertex, triangle, 0.001)) {
               if (i == 0) {
                  possibleTriangles.add(triangle);
                  possibleTrianglesForVertex.add(triangle);
               } else if (possibleTriangles.contains(triangle)) {
                  possibleTrianglesForVertex.add(triangle);
               }
            }
         }

         possibleTriangles.retainAll(possibleTrianglesForVertex);
      }

      System.out.println("Possible triangles found = " + possibleTriangles.size() + " out of " + precomputed.size() + " triangles using an epsilon of 0.001");
      System.out.println("Possible triangles: " + possibleTriangles);
      InformativeTriangle possibleTriangle = possibleTriangles.get(0);
      int triangleIndex = lookupTriangle.getTriangleIndex();
      int faceA = this.faceIndicesA[triangleIndex];
      int faceB = this.faceIndicesB[triangleIndex];
      int faceC = this.faceIndicesC[triangleIndex];
      Point3D a = new Point3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
      Point3D b = new Point3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
      Point3D c = new Point3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
      System.out.println("A = " + a);
      System.out.println("B = " + b);
      System.out.println("C = " + c);
      System.out.println("Possible A = " + possibleTriangle.getV1());
      System.out.println("Possible B = " + possibleTriangle.getV2());
      System.out.println("Possible C = " + possibleTriangle.getV3());
      return possibleTriangle;
   }

   public Vector3i getTriangleIndices(InformativeTriangle triangle) {
      for (int i = 0; i < this.triangleCount; i++) {
         int faceA = this.faceIndicesA[i];
         int faceB = this.faceIndicesB[i];
         int faceC = this.faceIndicesC[i];
         Point3D a = new Point3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
         Point3D b = new Point3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
         Point3D c = new Point3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
         if (triangle.getV1().equals(a) && triangle.getV2().equals(b) && triangle.getV3().equals(c)) {
            return new Vector3i(faceA, faceB, faceC);
         }
      }

      return null;
   }

   public List<InformativeTriangle> computePossibleTriangles(List<InformativeTriangle> lookupTriangles, List<InformativeTriangle> precomputed) {
      List<InformativeTriangle> result = new ArrayList<>();
      lookupTriangles.forEach(lookupTriangle -> {
         InformativeTriangle possibleTriangle = this.computePossibleTriangle(lookupTriangle, precomputed);
         result.add(possibleTriangle);
      });
      return result;
   }

   private boolean approxEquals(Vertex vertex, InformativeTriangle triangle, double eps) {
      boolean firstMatches = Math.abs(vertex.u() - triangle.getTriangleUvCoordinates().u1()) < eps
         && Math.abs(vertex.v() - triangle.getTriangleUvCoordinates().v1()) < eps;
      boolean secondMatches = Math.abs(vertex.u() - triangle.getTriangleUvCoordinates().u2()) < eps
         && Math.abs(vertex.v() - triangle.getTriangleUvCoordinates().v2()) < eps;
      boolean thirdMatches = Math.abs(vertex.u() - triangle.getTriangleUvCoordinates().u3()) < eps
         && Math.abs(vertex.v() - triangle.getTriangleUvCoordinates().v3()) < eps;
      return firstMatches || secondMatches || thirdMatches;
   }

   public void computeUVCoordinates() {
      this.textureUCoordinates = new float[this.triangleCount][];
      this.textureVCoordinates = new float[this.triangleCount][];
      float[] defaultU = new float[3];
      float[] defaultV = new float[3];
      defaultU[0] = 0.0F;
      defaultV[0] = 1.0F;
      defaultU[1] = 1.0F;
      defaultV[1] = 1.0F;
      defaultU[2] = 0.0F;
      defaultV[2] = 0.0F;

      for (int i = 0; i < this.triangleCount; i++) {
         this.textureUCoordinates[i] = defaultU;
         this.textureVCoordinates[i] = defaultV;
      }

      if (this.texturedFaces == 0) {
         System.out.println("No textured faces: " + this.texturedFaces);
      } else {
         for (int i = 0; i < this.triangleCount; i++) {
            int coordinate;
            if (this.triangleInfo == null) {
               coordinate = -1;
            } else {
               coordinate = this.triangleInfo[i] >> 2;
            }

            int textureIdx;
            if (this.triangleInfo != null && this.triangleInfo[i] >= 2) {
               textureIdx = this.triangleColors[i] & '\uffff';
            } else {
               textureIdx = -1;
            }

            if (textureIdx != -1) {
               float[] u = new float[3];
               float[] v = new float[3];
               if (coordinate == -1) {
                  u[0] = 0.0F;
                  v[0] = 1.0F;
                  u[1] = 1.0F;
                  v[1] = 1.0F;
                  u[2] = 0.0F;
                  v[2] = 0.0F;
               } else {
                  coordinate &= 255;
                  short textureRenderType = 0;
                  if (this.textureMap != null && this.textureMap.length > coordinate) {
                     textureRenderType = this.textureMap[coordinate];
                  }

                  if (textureRenderType == 0) {
                     int faceA = this.faceIndicesA[i];
                     int faceB = this.faceIndicesB[i];
                     int faceC = this.faceIndicesC[i];
                     Point3D a = new Point3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
                     Point3D b = new Point3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
                     Point3D c = new Point3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
                     Point3D p = new Point3D(
                        this.verticesXCoordinate[this.textureVertexA[coordinate]],
                        this.verticesYCoordinate[this.textureVertexA[coordinate]],
                        this.verticesZCoordinate[this.textureVertexA[coordinate]]
                     );
                     Point3D m = new Point3D(
                        this.verticesXCoordinate[this.textureVertexB[coordinate]],
                        this.verticesYCoordinate[this.textureVertexB[coordinate]],
                        this.verticesZCoordinate[this.textureVertexB[coordinate]]
                     );
                     Point3D n = new Point3D(
                        this.verticesXCoordinate[this.textureVertexC[coordinate]],
                        this.verticesYCoordinate[this.textureVertexC[coordinate]],
                        this.verticesZCoordinate[this.textureVertexC[coordinate]]
                     );
                     Point3D pM = m.subtract(p);
                     Point3D pN = n.subtract(p);
                     Point3D pA = a.subtract(p);
                     Point3D pB = b.subtract(p);
                     Point3D pC = c.subtract(p);
                     Point3D pMxPn = pM.crossProduct(pN);
                     Point3D uCoordinate = pN.crossProduct(pMxPn);
                     double mU = 1.0 / uCoordinate.dotProduct(pM);
                     double uA = uCoordinate.dotProduct(pA) * mU;
                     double uB = uCoordinate.dotProduct(pB) * mU;
                     double uC = uCoordinate.dotProduct(pC) * mU;
                     Point3D vCoordinate = pM.crossProduct(pMxPn);
                     double mV = 1.0 / vCoordinate.dotProduct(pN);
                     double vA = vCoordinate.dotProduct(pA) * mV;
                     double vB = vCoordinate.dotProduct(pB) * mV;
                     double vC = vCoordinate.dotProduct(pC) * mV;
                     u[0] = (float)uA;
                     u[1] = (float)uB;
                     u[2] = (float)uC;
                     v[0] = (float)vA;
                     v[1] = (float)vB;
                     v[2] = (float)vC;
                  }
               }

               this.textureUCoordinates[i] = u;
               this.textureVCoordinates[i] = v;
            }
         }
      }
   }

   public void computeUVCoordinatesAdded(double p1X, double p1Y, double p1Z, double p2X, double p2Y, double p2Z, double p3X, double p3Y, double p3Z) {
      this.textureUCoordinates = new float[this.triangleCount][];
      this.textureVCoordinates = new float[this.triangleCount][];
      if (this.texturedFaces == 0) {
         System.out.println("No textured faces: " + this.texturedFaces);
      } else {
         for (int i = 0; i < this.triangleCount; i++) {
            int coordinate;
            if (this.triangleInfo == null) {
               coordinate = -1;
            } else {
               coordinate = this.triangleInfo[i] >> 2;
            }

            int textureIdx;
            if (this.triangleInfo != null && this.triangleInfo[i] >= 2) {
               textureIdx = this.triangleColors[i] & '\uffff';
            } else {
               textureIdx = -1;
            }

            if (textureIdx != -1) {
               float[] u = new float[3];
               float[] v = new float[3];
               if (coordinate == -1) {
                  u[0] = 0.0F;
                  v[0] = 1.0F;
                  u[1] = 1.0F;
                  v[1] = 1.0F;
                  u[2] = 0.0F;
                  v[2] = 0.0F;
               } else {
                  coordinate &= 255;
                  short textureRenderType = 0;
                  if (this.textureMap != null && this.textureMap.length > coordinate) {
                     textureRenderType = this.textureMap[coordinate];
                  }

                  if (textureRenderType == 0) {
                     int faceA = this.faceIndicesA[i];
                     int faceB = this.faceIndicesB[i];
                     int faceC = this.faceIndicesC[i];
                     Point3D a = new Point3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
                     Point3D b = new Point3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
                     Point3D c = new Point3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
                     Point3D p = new Point3D(
                        this.verticesXCoordinate[this.textureVertexA[coordinate]],
                        this.verticesYCoordinate[this.textureVertexA[coordinate]],
                        this.verticesZCoordinate[this.textureVertexA[coordinate]]
                     );
                     Point3D m = new Point3D(
                        this.verticesXCoordinate[this.textureVertexB[coordinate]],
                        this.verticesYCoordinate[this.textureVertexB[coordinate]],
                        this.verticesZCoordinate[this.textureVertexB[coordinate]]
                     );
                     Point3D n = new Point3D(
                        this.verticesXCoordinate[this.textureVertexC[coordinate]],
                        this.verticesYCoordinate[this.textureVertexC[coordinate]],
                        this.verticesZCoordinate[this.textureVertexC[coordinate]]
                     );
                     p = p.add(p1X, p1Y, p1Z);
                     m = m.add(p2X, p2Y, p2Z);
                     n = n.add(p3X, p3Y, p3Z);
                     Point3D pM = m.subtract(p);
                     Point3D pN = n.subtract(p);
                     Point3D pA = a.subtract(p);
                     Point3D pB = b.subtract(p);
                     Point3D pC = c.subtract(p);
                     Point3D pMxPn = pM.crossProduct(pN);
                     Point3D uCoordinate = pN.crossProduct(pMxPn);
                     double mU = 1.0 / uCoordinate.dotProduct(pM);
                     double uA = uCoordinate.dotProduct(pA) * mU;
                     double uB = uCoordinate.dotProduct(pB) * mU;
                     double uC = uCoordinate.dotProduct(pC) * mU;
                     Point3D vCoordinate = pM.crossProduct(pMxPn);
                     double mV = 1.0 / vCoordinate.dotProduct(pN);
                     double vA = vCoordinate.dotProduct(pA) * mV;
                     double vB = vCoordinate.dotProduct(pB) * mV;
                     double vC = vCoordinate.dotProduct(pC) * mV;
                     u[0] = (float)uA;
                     u[1] = (float)uB;
                     u[2] = (float)uC;
                     v[0] = (float)vA;
                     v[1] = (float)vB;
                     v[2] = (float)vC;
                     u[0]++;
                     u[1]++;
                     u[2]++;
                     v[0]++;
                     v[1]++;
                     v[2]++;
                  }
               }

               this.textureUCoordinates[i] = u;
               this.textureVCoordinates[i] = v;
            }
         }
      }
   }

   public TriangleUV computePMNFromUV(int triangleIndex, float[] u, float[] v) {
      float Ua = u[0];
      float Ub = u[1];
      float Uc = u[2];
      float Va = v[0];
      float Vb = v[1];
      float Vc = v[2];
      int faceA = this.faceIndicesA[triangleIndex];
      int faceB = this.faceIndicesB[triangleIndex];
      int faceC = this.faceIndicesC[triangleIndex];
      Vector3D A = new Vector3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
      Vector3D B = new Vector3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
      Vector3D C = new Vector3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
      float u1 = Ub - Ua;
      float u2 = Uc - Ua;
      float v1 = Vb - Va;
      float v2 = Vc - Va;
      float s1 = (v2 * -Ua + -u2 * -Va) / (u1 * v2 - u2 * v1);
      float t1 = (-v1 * -Ua + u1 * -Va) / (u1 * v2 - u2 * v1);
      Vector3D P = A.scalarMultiply(1.0F - s1 - t1).add(B.scalarMultiply(s1)).add(C.scalarMultiply(t1));
      float s2 = (v2 * (1.0F - Ua) + -u2 * -Va) / (u1 * v2 - u2 * v1);
      float t2 = (-v1 * (1.0F - Ua) + u1 * -Va) / (u1 * v2 - u2 * v1);
      Vector3D M = A.scalarMultiply(1.0F - s2 - t2).add(B.scalarMultiply(s2)).add(C.scalarMultiply(t2));
      float s3 = (v2 * -Ua + -u2 * (1.0F - Va)) / (u1 * v2 - u2 * v1);
      float t3 = (-v1 * -Ua + u1 * (1.0F - Va)) / (u1 * v2 - u2 * v1);
      Vector3D N = A.scalarMultiply(1.0F - s3 - t3).add(B.scalarMultiply(s3)).add(C.scalarMultiply(t3));
      System.out.println("P in computePMN = " + P);
      System.out.println("M in computePMN = " + M);
      System.out.println("N in computePMN = " + N);
      int texFaceA = 32;
      int texFaceB = 33;
      int texFaceC = 34;
      System.out.println("A coordinates: " + this.verticesXCoordinate[faceA] + ", " + this.verticesYCoordinate[faceA] + ", " + this.verticesZCoordinate[faceA]);
      System.out.println("B coordinates: " + this.verticesXCoordinate[faceB] + ", " + this.verticesYCoordinate[faceB] + ", " + this.verticesZCoordinate[faceB]);
      System.out.println("C coordinates: " + this.verticesXCoordinate[faceC] + ", " + this.verticesYCoordinate[faceC] + ", " + this.verticesZCoordinate[faceC]);
      System.out.println("--------------------------------------------------------------------------------------------------------------------------------");
      System.out
         .println(
            "P coordinates = " + this.verticesXCoordinate[texFaceA] + "; " + this.verticesYCoordinate[texFaceA] + "; " + this.verticesZCoordinate[texFaceA]
         );
      System.out
         .println(
            "M coordinates = " + this.verticesXCoordinate[texFaceB] + "; " + this.verticesYCoordinate[texFaceB] + "; " + this.verticesZCoordinate[texFaceB]
         );
      System.out
         .println(
            "N coordinates = " + this.verticesXCoordinate[texFaceC] + "; " + this.verticesYCoordinate[texFaceC] + "; " + this.verticesZCoordinate[texFaceC]
         );
      System.out.println("--------------------------------------------------------------------------------------------------------------------------------");
      new TriangleUV(u[0], u[1], u[2], v[0], v[1], v[2]);
      TriangleUV uvFirst = this.computeUv1(
         triangleIndex,
         new Vector3D(this.verticesXCoordinate[texFaceA], this.verticesYCoordinate[texFaceA], this.verticesZCoordinate[texFaceA]),
         new Vector3D(this.verticesXCoordinate[texFaceB], this.verticesYCoordinate[texFaceB], this.verticesZCoordinate[texFaceB]),
         new Vector3D(this.verticesXCoordinate[texFaceC], this.verticesYCoordinate[texFaceC], this.verticesZCoordinate[texFaceC])
      );
      TriangleUV uvResult = this.computeUv1(triangleIndex, P, M, N);
      System.out
         .println(
            "UV's of result PMN: "
               + uvResult.u1()
               + ", "
               + uvResult.v1()
               + ", "
               + uvResult.u2()
               + ", "
               + uvResult.v2()
               + ", "
               + uvResult.u3()
               + ", "
               + uvResult.v3()
         );
      System.out.println("CORRECT UV's of result PMN: " + uvResult);
      return uvResult;
   }

   public List<Vector3i> computePMNFromUV(int triangleIndex, TriangleUV uv) {
      float uA = uv.u1();
      float uB = uv.u2();
      float uC = uv.u3();
      float vA = uv.v1();
      float vB = uv.v2();
      float vC = uv.v3();
      int faceA = this.faceIndicesA[triangleIndex];
      int faceB = this.faceIndicesB[triangleIndex];
      int faceC = this.faceIndicesC[triangleIndex];
      Vector3D a = new Vector3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
      Vector3D b = new Vector3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
      Vector3D c = new Vector3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
      float u1 = uB - uA;
      float u2 = uC - uA;
      float v1 = vB - vA;
      float v2 = vC - vA;
      float s1 = (v2 * -uA + -u2 * -vA) / (u1 * v2 - u2 * v1);
      float t1 = (-v1 * -uA + u1 * -vA) / (u1 * v2 - u2 * v1);
      Vector3D p = a.scalarMultiply(1.0F - s1 - t1).add(b.scalarMultiply(s1)).add(c.scalarMultiply(t1));
      float s2 = (v2 * (1.0F - uA) + -u2 * -vA) / (u1 * v2 - u2 * v1);
      float t2 = (-v1 * (1.0F - uA) + u1 * -vA) / (u1 * v2 - u2 * v1);
      Vector3D m = a.scalarMultiply(1.0F - s2 - t2).add(b.scalarMultiply(s2)).add(c.scalarMultiply(t2));
      float s3 = (v2 * -uA + -u2 * (1.0F - vA)) / (u1 * v2 - u2 * v1);
      float t3 = (-v1 * -uA + u1 * (1.0F - vA)) / (u1 * v2 - u2 * v1);
      Vector3D n = a.scalarMultiply(1.0F - s3 - t3).add(b.scalarMultiply(s3)).add(c.scalarMultiply(t3));
      Vector3i pInt = new Vector3i((int)Math.round(p.getX()), (int)Math.round(p.getY()), (int)Math.round(p.getZ()));
      Vector3i mInt = new Vector3i((int)Math.round(m.getX()), (int)Math.round(m.getY()), (int)Math.round(m.getZ()));
      Vector3i nInt = new Vector3i((int)Math.round(n.getX()), (int)Math.round(n.getY()), (int)Math.round(n.getZ()));
      return List.of(pInt, mInt, nInt);
   }

   public TriangleUV computeClosestPMNFromUV(int triangleIndex, float[] u, float[] v) {
      float Ua = u[0];
      float Ub = u[1];
      float Uc = u[2];
      float Va = v[0];
      float Vb = v[1];
      float Vc = v[2];
      int faceA = this.faceIndicesA[triangleIndex];
      int faceB = this.faceIndicesB[triangleIndex];
      int faceC = this.faceIndicesC[triangleIndex];
      Vector3D A = new Vector3D(19.5, 19.2, 19.9);
      Vector3D B = new Vector3D(33.4, 37.05, 10.3);
      Vector3D C = new Vector3D(30.1, 60.8, 84.2);
      float u1 = Ub - Ua;
      float u2 = Uc - Ua;
      float v1 = Vb - Va;
      float v2 = Vc - Va;
      float s1 = (v2 * (-Ua + -0.6986017F) + -u2 * (-Va - -0.98983276F)) / (u1 * v2 - u2 * v1);
      float t1 = -v1 * (-Ua + -0.6986017F) + u1 * (-Va - -0.98983276F) / (u1 * v2 - u2 * v1);
      Vector3D P = A.scalarMultiply(s1 - t1).add(B.scalarMultiply(s1)).add(C.scalarMultiply(t1));
      float s2 = (v2 * (Ua + -0.51436603F) + -u2 * (-Va - -0.63262063F)) / (u1 * v2 - u2 * v1);
      float t2 = (-v1 * (Ua + -0.51436603F) + u1 * (-Va - -0.63262063F)) / (u1 * v2 - u2 * v1);
      Vector3D M = A.scalarMultiply(1.0F - s2 - t2).add(B.scalarMultiply(s2)).add(C.scalarMultiply(t2));
      float s3 = (v2 * (-Ua + -0.5090514F) + -u2 * (Va - -0.6220105F)) / (u1 * v2 - u2 * v1);
      float t3 = (-v1 * (-Ua + -0.5090514F) + u1 * (Va - -0.6220105F)) / (u1 * v2 - u2 * v1);
      Vector3D N = A.scalarMultiply(1.0F - s3 - t3).add(B.scalarMultiply(s3)).add(C.scalarMultiply(t3));
      int texFaceA = 32;
      int texFaceB = 33;
      int texFaceC = 34;
      TriangleUV uvInitial = new TriangleUV(u[0], u[1], u[2], v[0], v[1], v[2]);
      TriangleUV uvResult = this.computeUv1(triangleIndex, P, M, N);
      System.out.println("PMN = " + P + " | " + M + " | " + N);
      System.out.println("S1 = " + s1 + " , T1 = " + t1 + " | S1 + T1 = " + (s1 + t1));
      System.out.println("S2 = " + s2 + " , T2 = " + t2 + " | S2 + T2 = " + (s2 + t2));
      System.out.println("S3 = " + s3 + " , T3 = " + t3 + " | S3 + T3 = " + (s3 + t3));
      System.out.println("A = " + A);
      System.out.println("B = " + B);
      System.out.println("C = " + C);
      System.out.println("P = " + P);
      System.out.println("M = " + M);
      System.out.println("N = " + N);
      System.out
         .println(
            "Initial UV's: "
               + uvInitial.u1()
               + ", "
               + uvInitial.v1()
               + ", "
               + uvInitial.u2()
               + ", "
               + uvInitial.v2()
               + ", "
               + uvInitial.u3()
               + ", "
               + uvInitial.v3()
         );
      System.out
         .println(
            "UV's of result PMN: "
               + uvResult.u1()
               + ", "
               + uvResult.v1()
               + ", "
               + uvResult.u2()
               + ", "
               + uvResult.v2()
               + ", "
               + uvResult.u3()
               + ", "
               + uvResult.v3()
         );
      return uvResult;
   }

   public Vector3i computeBruteforce(TriangleUV targetUV, int index) {
      long iterator = 0L;
      long n = this.vertexCount;
      long iterations = 0L;
      long start = System.currentTimeMillis();

      long index1;
      long index2;
      long index3;
      TriangleUV resultUV;
      do {
         index1 = iterator & 65535L;
         int remainder = 0;
         if (index1 >= n) {
            index1 = 0L;
            remainder = 1;
         }

         index2 = ((iterator & 4294901760L) >> 16) + remainder;
         int var22 = 0;
         if (index2 >= n) {
            index2 = 0L;
            var22 = 1;
         }

         index3 = ((iterator & 281470681743360L) >> 32) + var22;
         if (index3 >= n) {
            System.out.println("Took " + (System.currentTimeMillis() - start) + "ms to iterate & compute UV's " + iterations + " times");
            return null;
         }

         iterator = (index3 << 32 | index2 << 16 | index1) + 1L;
         iterations++;
         Vector3D pTriangle = new Vector3D(this.verticesXCoordinate[(int)index1], this.verticesYCoordinate[(int)index1], this.verticesZCoordinate[(int)index1]);
         Vector3D mTriangle = new Vector3D(this.verticesXCoordinate[(int)index2], this.verticesYCoordinate[(int)index2], this.verticesZCoordinate[(int)index2]);
         Vector3D nTriangle = new Vector3D(this.verticesXCoordinate[(int)index3], this.verticesYCoordinate[(int)index3], this.verticesZCoordinate[(int)index3]);
         resultUV = this.computeUv1(index, pTriangle, mTriangle, nTriangle);
      } while (!this.isCloseEnough(targetUV, resultUV, 0.005F));

      System.out.println("Found a close enough triangle | " + targetUV + " vs " + resultUV);
      System.out.printf("Resulting PNM indices = %d, %d, %d\n", index1, index2, index3);
      return new Vector3i((int)index1, (int)index2, (int)index3);
   }

   private boolean isCloseEnough(TriangleUV targetUV, TriangleUV resultUV, float eps) {
      boolean u1 = Math.abs(targetUV.u1() - resultUV.u1()) < eps;
      boolean u2 = Math.abs(targetUV.u2() - resultUV.u2()) < eps;
      boolean u3 = Math.abs(targetUV.u3() - resultUV.u3()) < eps;
      boolean v1 = Math.abs(targetUV.v1() - resultUV.v1()) < eps;
      boolean v2 = Math.abs(targetUV.v2() - resultUV.v2()) < eps;
      boolean v3 = Math.abs(targetUV.v3() - resultUV.v3()) < eps;
      return u1 && u2 && u3 && v1 && v2 && v3;
   }

   public Vector3i computeBruteForce1(TriangleUV targetUV, int index) {
      for (int vertexOne = 0; vertexOne < this.vertexCount; vertexOne++) {
         for (int vertexTwo = 0; vertexTwo < this.vertexCount; vertexTwo++) {
            if (vertexOne != vertexTwo) {
               for (int vertexThree = 0; vertexThree < this.vertexCount; vertexThree++) {
                  if (vertexThree != vertexOne && vertexThree != vertexTwo) {
                     Vector3D pTriangle = new Vector3D(
                        this.verticesXCoordinate[vertexOne], this.verticesYCoordinate[vertexOne], this.verticesZCoordinate[vertexOne]
                     );
                     Vector3D mTriangle = new Vector3D(
                        this.verticesXCoordinate[vertexTwo], this.verticesYCoordinate[vertexTwo], this.verticesZCoordinate[vertexTwo]
                     );
                     Vector3D nTriangle = new Vector3D(
                        this.verticesXCoordinate[vertexThree], this.verticesYCoordinate[vertexThree], this.verticesZCoordinate[vertexThree]
                     );
                     TriangleUV resultUV = this.computeUv1(index, pTriangle, mTriangle, nTriangle);
                     if (this.isCloseEnough(targetUV, resultUV, 0.01F)) {
                        return new Vector3i(vertexOne, vertexTwo, vertexThree);
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public void computeSomething() {
      float[] uv = new float[]{0.05263158F, 0.4348346F, 0.2631579F, 0.7959346F, 0.15789473F, 0.9131128F};
      int index = 58;
      int faceA = this.faceIndicesA[index];
      int faceB = this.faceIndicesB[index];
      int faceC = this.faceIndicesC[index];
      Vector3D a = new Vector3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
      Vector3D b = new Vector3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
      Vector3D c = new Vector3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
      int texFaceA = 32;
      int texFaceB = 33;
      int texFaceC = 34;
      Vector3D p = new Vector3D(this.verticesXCoordinate[texFaceA], this.verticesYCoordinate[texFaceA], this.verticesZCoordinate[texFaceA]);
      Vector3D m = new Vector3D(this.verticesXCoordinate[texFaceB], this.verticesYCoordinate[texFaceB], this.verticesZCoordinate[texFaceB]);
      Vector3D n = new Vector3D(this.verticesXCoordinate[texFaceC], this.verticesYCoordinate[texFaceC], this.verticesZCoordinate[texFaceC]);
      System.out.println("UV ==== " + new TriangleUV(uv[0], uv[2], uv[4], uv[1], uv[3], uv[5]));
      float[] u = new float[]{uv[0], uv[2], uv[4]};
      float[] v = new float[]{uv[1], uv[3], uv[5]};
      TriangleUV convertedUv = this.computePMNFromUV(index, u, v);
      System.out.println("-".repeat(100));
      System.out.println("Compute something");
      System.out.println("initial uv = " + convertedUv);
      System.out.println("-".repeat(100));
      System.out.println("A: " + a);
      System.out.println("B: " + b);
      System.out.println("C: " + c);
      System.out.println("P: " + p);
      System.out.println("M: " + m);
      System.out.println("N: " + n);
   }

   public void convertAndReverseUvs(int iterations) {
      for (int i = 0; i < this.triangleCount; i++) {
         if (this.triangleInfo[i] >= 2) {
            float[] u = new float[]{this.textureUCoordinates[i][0], this.textureUCoordinates[i][1], this.textureUCoordinates[i][2]};
            float[] v = new float[]{this.textureVCoordinates[i][0], this.textureVCoordinates[i][1], this.textureVCoordinates[i][2]};
            Vector3i closestPointToUv = this.findClosestCorrespondingPointToUv(i, u, v, iterations);
            this.computeUv(i, closestPointToUv.getX(), closestPointToUv.getY(), closestPointToUv.getZ());
         }
      }
   }

   public Vector3i findClosestCorrespondingPointToUv(int face, float[] u, float[] v, int iterations) {
      int closestA = -1;
      int closestB = -1;
      int closestC = -1;
      double lastUaDifference = 2.147483647E9;
      double lastUbDifference = 2.147483647E9;
      double lastUcDifference = 2.147483647E9;
      double lastVaDifference = 2.147483647E9;
      double lastVbDifference = 2.147483647E9;
      double lastVcDifference = 2.147483647E9;
      Random random = new Random();
      double threshold = 1.0E-5F;
      Set<Vector3i> occurred = new HashSet<>();
      int finished = 0;

      while (
         iterations-- > 0
            && (
               !(lastUaDifference < 1.0E-5F)
                  || !(lastUbDifference < 1.0E-5F)
                  || !(lastUcDifference < 1.0E-5F)
                  || !(lastVaDifference < 1.0E-5F)
                  || !(lastVbDifference < 1.0E-5F)
                  || !(lastVcDifference < 1.0E-5F)
            )
      ) {
         int a = random.nextInt(this.vertexCount);
         int b = random.nextInt(this.vertexCount);
         int c = random.nextInt(this.vertexCount);
         finished++;
         if (occurred.add(new Vector3i(a, b, c))) {
            this.computeUv(face, a, b, c);
            double uADifference = Math.abs(this.textureUCoordinates[face][0] - u[0]);
            double uBDifference = Math.abs(this.textureUCoordinates[face][1] - u[1]);
            double uCDifference = Math.abs(this.textureUCoordinates[face][2] - u[2]);
            double vADifference = Math.abs(this.textureVCoordinates[face][0] - v[0]);
            double vBDifference = Math.abs(this.textureVCoordinates[face][1] - v[1]);
            double vCDifference = Math.abs(this.textureVCoordinates[face][2] - v[2]);
            if (uADifference < lastUaDifference && vADifference < lastVaDifference) {
               lastUaDifference = uADifference;
               lastVaDifference = vADifference;
               closestA = a;
            }

            if (uBDifference < lastUbDifference && vBDifference < lastVbDifference) {
               lastUbDifference = uBDifference;
               lastVbDifference = vBDifference;
               closestB = b;
            }

            if (uCDifference < lastUcDifference && vCDifference < lastVcDifference) {
               lastUcDifference = uCDifference;
               lastVcDifference = vCDifference;
               closestC = c;
            }
         }
      }

      System.out
         .printf(
            "Differences: %f, %f, %f, %f, %f, %f\n", lastUaDifference, lastUbDifference, lastUcDifference, lastVaDifference, lastVbDifference, lastVcDifference
         );
      System.out.println("Occurred size: " + occurred.size());
      System.out.println("Iterations done = " + finished);
      return new Vector3i(closestA, closestB, closestC);
   }

   public TriangleUV findClosestUv(int face, float[] u, float[] v) {
      this.computeOldTextureUVCoordinates();
      double lastUaDifference = 2.147483647E9;
      double lastUbDifference = 2.147483647E9;
      double lastUcDifference = 2.147483647E9;
      double lastVaDifference = 2.147483647E9;
      double lastVbDifference = 2.147483647E9;
      double lastVcDifference = 2.147483647E9;
      float closestU1 = -1.0F;
      float closestU2 = -1.0F;
      float closestU3 = -1.0F;
      float closestV1 = -1.0F;
      float closestV2 = -1.0F;
      float closestV3 = -1.0F;
      Random random = new Random();
      int iterations = 100000;

      while (iterations-- > 0) {
         int a = random.nextInt(this.vertexCount);
         int b = random.nextInt(this.vertexCount);
         int c = random.nextInt(this.vertexCount);
         this.computeUv(face, a, b, c);
         double uADifference = Math.abs(this.textureUCoordinates[face][0] - u[0]);
         double uBDifference = Math.abs(this.textureUCoordinates[face][1] - u[1]);
         double uCDifference = Math.abs(this.textureUCoordinates[face][2] - u[2]);
         double vADifference = Math.abs(this.textureVCoordinates[face][0] - v[0]);
         double vBDifference = Math.abs(this.textureVCoordinates[face][1] - v[1]);
         double vCDifference = Math.abs(this.textureVCoordinates[face][2] - v[2]);
         if (uADifference < lastUaDifference && vADifference < lastVaDifference) {
            lastUaDifference = uADifference;
            lastVaDifference = vADifference;
            closestU1 = this.textureUCoordinates[face][0];
            closestV1 = this.textureVCoordinates[face][0];
         }

         if (uBDifference < lastUbDifference && vBDifference < lastVbDifference) {
            lastUbDifference = uBDifference;
            lastVbDifference = vBDifference;
            closestU2 = this.textureUCoordinates[face][1];
            closestV2 = this.textureVCoordinates[face][1];
         }

         if (uCDifference < lastUcDifference && vCDifference < lastVcDifference) {
            lastUcDifference = uCDifference;
            lastVcDifference = vCDifference;
            closestU3 = this.textureUCoordinates[face][2];
            closestV3 = this.textureVCoordinates[face][2];
         }
      }

      System.out.println("Previous = " + Arrays.toString(u) + " and " + Arrays.toString(v));
      System.out
         .printf(
            "Differences: %f, %f, %f, %f, %f, %f\n", lastUaDifference, lastUbDifference, lastUcDifference, lastVaDifference, lastVbDifference, lastVcDifference
         );
      return new TriangleUV(closestU1, closestU2, closestU3, closestV1, closestV2, closestV3);
   }

   public void computeOldTextureUVCoordinates() {
      this.textureUCoordinates = new float[this.triangleCount][];
      this.textureVCoordinates = new float[this.triangleCount][];
      if (this.texturedFaces == 0) {
         System.out.println("No textured faces: " + this.texturedFaces);
      } else {
         for (int i = 0; i < this.triangleCount; i++) {
            int textureCoordinate;
            if (this.triangleInfo == null) {
               textureCoordinate = -1;
            } else {
               textureCoordinate = this.triangleInfo[i] >> 2;
            }

            int textureIdx;
            if (this.triangleInfo != null && this.triangleInfo[i] >= 2) {
               textureIdx = this.triangleColors[i] & '\uffff';
            } else {
               textureIdx = -1;
            }

            if (textureIdx != -1) {
               float[] u = new float[3];
               float[] v = new float[3];
               if (textureCoordinate == -1) {
                  u[0] = 0.0F;
                  v[0] = 1.0F;
                  u[1] = 1.0F;
                  v[1] = 1.0F;
                  u[2] = 0.0F;
                  v[2] = 0.0F;
               } else {
                  textureCoordinate &= 255;
                  short textureRenderType = 0;
                  if (this.textureMap != null) {
                     textureRenderType = this.textureMap[textureCoordinate];
                  }

                  if (textureRenderType == 0) {
                     int faceVertexIdx1 = this.faceIndicesA[i];
                     int faceVertexIdx2 = this.faceIndicesB[i];
                     int faceVertexIdx3 = this.faceIndicesC[i];
                     short texturedFaceVertexIdx1 = this.textureVertexA[textureCoordinate];
                     short texturedFaceVertexIdx2 = this.textureVertexB[textureCoordinate];
                     short texturedFaceVertexIdx3 = this.textureVertexC[textureCoordinate];
                     float triangleX = this.verticesXCoordinate[texturedFaceVertexIdx1];
                     float triangleY = this.verticesYCoordinate[texturedFaceVertexIdx1];
                     float triangleZ = this.verticesZCoordinate[texturedFaceVertexIdx1];
                     float tx2_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx2] - triangleX;
                     float ty2_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx2] - triangleY;
                     float tz2_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx2] - triangleZ;
                     float tx3_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx3] - triangleX;
                     float ty3_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx3] - triangleY;
                     float tz3_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx3] - triangleZ;
                     float v1_t1 = this.verticesXCoordinate[faceVertexIdx1] - triangleX;
                     float vy_t1 = this.verticesYCoordinate[faceVertexIdx1] - triangleY;
                     float vz_t1 = this.verticesZCoordinate[faceVertexIdx1] - triangleZ;
                     float vx2_tx1 = this.verticesXCoordinate[faceVertexIdx2] - triangleX;
                     float vy2_ty1 = this.verticesYCoordinate[faceVertexIdx2] - triangleY;
                     float vz2_tz1 = this.verticesZCoordinate[faceVertexIdx2] - triangleZ;
                     float vx3_tx1 = this.verticesXCoordinate[faceVertexIdx3] - triangleX;
                     float vy3_ty1 = this.verticesYCoordinate[faceVertexIdx3] - triangleY;
                     float vz3_tz1 = this.verticesZCoordinate[faceVertexIdx3] - triangleZ;
                     float f_897_ = ty2_ty1 * tz3_tz1 - tz2_tz1 * ty3_ty1;
                     float f_898_ = tz2_tz1 * tx3_tx1 - tx2_tx1 * tz3_tz1;
                     float f_899_ = tx2_tx1 * ty3_ty1 - ty2_ty1 * tx3_tx1;
                     float f_900_ = ty3_ty1 * f_899_ - tz3_tz1 * f_898_;
                     float f_901_ = tz3_tz1 * f_897_ - tx3_tx1 * f_899_;
                     float f_902_ = tx3_tx1 * f_898_ - ty3_ty1 * f_897_;
                     float f_903_ = 1.0F / (f_900_ * tx2_tx1 + f_901_ * ty2_ty1 + f_902_ * tz2_tz1);
                     u[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
                     u[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
                     u[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
                     f_900_ = ty2_ty1 * f_899_ - tz2_tz1 * f_898_;
                     f_901_ = tz2_tz1 * f_897_ - tx2_tx1 * f_899_;
                     f_902_ = tx2_tx1 * f_898_ - ty2_ty1 * f_897_;
                     f_903_ = 1.0F / (f_900_ * tx3_tx1 + f_901_ * ty3_ty1 + f_902_ * tz3_tz1);
                     v[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
                     v[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
                     v[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
                  }
               }

               this.textureUCoordinates[i] = u;
               this.textureVCoordinates[i] = v;
            }
         }
      }
   }

   public void testFunc(List<InformativeTriangle> triangles) {
      for (int i1 = 0; i1 < this.vertexCount; i1++) {
         Map<Integer, InformativeTriangle> weightMap = new HashMap<>();

         for (InformativeTriangle triangle : triangles) {
            for (Vertex i2 : triangle.getVertices()) {
               if (i1 == i2.index()) {
                  weightMap.put(this.vertexWeights[i1], triangle);
               }
            }
         }

         if (weightMap.size() != 1) {
            System.out.println("Found " + weightMap.size());
         }

         if (weightMap.size() > 1) {
            System.out.println("found ->");
         }
      }
   }

   public void convertTSkinsToWeights(int triangleIndex, int tSkin) {
      int faceA = this.faceIndicesA[triangleIndex];
      int faceB = this.faceIndicesB[triangleIndex];
      int faceC = this.faceIndicesC[triangleIndex];
      int weight = weightMap.get(tSkin);
      this.vertexWeights[faceA] = weight;
      this.vertexWeights[faceB] = weight;
      this.vertexWeights[faceC] = weight;
      System.out.println("Set weight " + weight + " for t skin " + tSkin);
   }

   public void computeUvTest(int face, int aTex, int bTex, int cTex, float scale) {
      System.out.println("Computing uvs for " + face + " | " + aTex + " | " + bTex + " | " + cTex + " with scale " + scale);
      float[] u = new float[3];
      float[] v = new float[3];
      int faceVertexIdx1 = this.faceIndicesA[face];
      int faceVertexIdx2 = this.faceIndicesB[face];
      int faceVertexIdx3 = this.faceIndicesC[face];
      short texturedFaceVertexIdx1 = (short)aTex;
      short texturedFaceVertexIdx2 = (short)bTex;
      short texturedFaceVertexIdx3 = (short)cTex;
      System.out
         .println(
            this.verticesXCoordinate[texturedFaceVertexIdx1]
               + ", "
               + this.verticesYCoordinate[texturedFaceVertexIdx1]
               + ", "
               + this.verticesZCoordinate[texturedFaceVertexIdx1]
         );
      System.out
         .println(
            this.verticesXCoordinate[texturedFaceVertexIdx2]
               + ", "
               + this.verticesYCoordinate[texturedFaceVertexIdx2]
               + ", "
               + this.verticesZCoordinate[texturedFaceVertexIdx2]
         );
      System.out
         .println(
            this.verticesXCoordinate[texturedFaceVertexIdx3]
               + ", "
               + this.verticesYCoordinate[texturedFaceVertexIdx3]
               + ", "
               + this.verticesZCoordinate[texturedFaceVertexIdx3]
         );
      float triangleX = this.verticesXCoordinate[texturedFaceVertexIdx1] * scale;
      float triangleY = this.verticesYCoordinate[texturedFaceVertexIdx1] * scale;
      float triangleZ = this.verticesZCoordinate[texturedFaceVertexIdx1] * scale;
      float tx2_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx2] * scale - triangleX;
      float ty2_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx2] * scale - triangleY;
      float tz2_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx2] * scale - triangleZ;
      float tx3_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx3] * scale - triangleX;
      float ty3_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx3] * scale - triangleY;
      float tz3_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx3] * scale - triangleZ;
      float v1_t1 = this.verticesXCoordinate[faceVertexIdx1] - triangleX;
      float vy_t1 = this.verticesYCoordinate[faceVertexIdx1] - triangleY;
      float vz_t1 = this.verticesZCoordinate[faceVertexIdx1] - triangleZ;
      float vx2_tx1 = this.verticesXCoordinate[faceVertexIdx2] - triangleX;
      float vy2_ty1 = this.verticesYCoordinate[faceVertexIdx2] - triangleY;
      float vz2_tz1 = this.verticesZCoordinate[faceVertexIdx2] - triangleZ;
      float vx3_tx1 = this.verticesXCoordinate[faceVertexIdx3] - triangleX;
      float vy3_ty1 = this.verticesYCoordinate[faceVertexIdx3] - triangleY;
      float vz3_tz1 = this.verticesZCoordinate[faceVertexIdx3] - triangleZ;
      float f_897_ = ty2_ty1 * tz3_tz1 - tz2_tz1 * ty3_ty1;
      float f_898_ = tz2_tz1 * tx3_tx1 - tx2_tx1 * tz3_tz1;
      float f_899_ = tx2_tx1 * ty3_ty1 - ty2_ty1 * tx3_tx1;
      float f_900_ = ty3_ty1 * f_899_ - tz3_tz1 * f_898_;
      float f_901_ = tz3_tz1 * f_897_ - tx3_tx1 * f_899_;
      float f_902_ = tx3_tx1 * f_898_ - ty3_ty1 * f_897_;
      float f_903_ = 1.0F / (f_900_ * tx2_tx1 + f_901_ * ty2_ty1 + f_902_ * tz2_tz1);
      u[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
      u[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
      u[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
      f_900_ = ty2_ty1 * f_899_ - tz2_tz1 * f_898_;
      f_901_ = tz2_tz1 * f_897_ - tx2_tx1 * f_899_;
      f_902_ = tx2_tx1 * f_898_ - ty2_ty1 * f_897_;
      f_903_ = 1.0F / (f_900_ * tx3_tx1 + f_901_ * ty3_ty1 + f_902_ * tz3_tz1);
      v[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
      v[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
      v[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
      this.textureUCoordinates[face] = u;
      this.textureVCoordinates[face] = v;
   }

   public void computeUv(int face, int aTex, int bTex, int cTex) {
      System.out.println("Computing uvs for " + face + " | " + aTex + " | " + bTex + " | " + cTex);
      float[] u = new float[3];
      float[] v = new float[3];
      int faceVertexIdx1 = this.faceIndicesA[face];
      int faceVertexIdx2 = this.faceIndicesB[face];
      int faceVertexIdx3 = this.faceIndicesC[face];
      short texturedFaceVertexIdx1 = (short)aTex;
      short texturedFaceVertexIdx2 = (short)bTex;
      short texturedFaceVertexIdx3 = (short)cTex;
      System.out
         .println(
            this.verticesXCoordinate[texturedFaceVertexIdx1]
               + ", "
               + this.verticesYCoordinate[texturedFaceVertexIdx1]
               + ", "
               + this.verticesZCoordinate[texturedFaceVertexIdx1]
         );
      System.out
         .println(
            this.verticesXCoordinate[texturedFaceVertexIdx2]
               + ", "
               + this.verticesYCoordinate[texturedFaceVertexIdx2]
               + ", "
               + this.verticesZCoordinate[texturedFaceVertexIdx2]
         );
      System.out
         .println(
            this.verticesXCoordinate[texturedFaceVertexIdx3]
               + ", "
               + this.verticesYCoordinate[texturedFaceVertexIdx3]
               + ", "
               + this.verticesZCoordinate[texturedFaceVertexIdx3]
         );
      float triangleX = this.verticesXCoordinate[texturedFaceVertexIdx1];
      float triangleY = this.verticesYCoordinate[texturedFaceVertexIdx1];
      float triangleZ = this.verticesZCoordinate[texturedFaceVertexIdx1];
      float tx2_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx2] - triangleX;
      float ty2_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx2] - triangleY;
      float tz2_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx2] - triangleZ;
      float tx3_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx3] - triangleX;
      float ty3_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx3] - triangleY;
      float tz3_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx3] - triangleZ;
      float v1_t1 = this.verticesXCoordinate[faceVertexIdx1] - triangleX;
      float vy_t1 = this.verticesYCoordinate[faceVertexIdx1] - triangleY;
      float vz_t1 = this.verticesZCoordinate[faceVertexIdx1] - triangleZ;
      float vx2_tx1 = this.verticesXCoordinate[faceVertexIdx2] - triangleX;
      float vy2_ty1 = this.verticesYCoordinate[faceVertexIdx2] - triangleY;
      float vz2_tz1 = this.verticesZCoordinate[faceVertexIdx2] - triangleZ;
      float vx3_tx1 = this.verticesXCoordinate[faceVertexIdx3] - triangleX;
      float vy3_ty1 = this.verticesYCoordinate[faceVertexIdx3] - triangleY;
      float vz3_tz1 = this.verticesZCoordinate[faceVertexIdx3] - triangleZ;
      float f_897_ = ty2_ty1 * tz3_tz1 - tz2_tz1 * ty3_ty1;
      float f_898_ = tz2_tz1 * tx3_tx1 - tx2_tx1 * tz3_tz1;
      float f_899_ = tx2_tx1 * ty3_ty1 - ty2_ty1 * tx3_tx1;
      float f_900_ = ty3_ty1 * f_899_ - tz3_tz1 * f_898_;
      float f_901_ = tz3_tz1 * f_897_ - tx3_tx1 * f_899_;
      float f_902_ = tx3_tx1 * f_898_ - ty3_ty1 * f_897_;
      float f_903_ = 1.0F / (f_900_ * tx2_tx1 + f_901_ * ty2_ty1 + f_902_ * tz2_tz1);
      u[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
      u[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
      u[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
      f_900_ = ty2_ty1 * f_899_ - tz2_tz1 * f_898_;
      f_901_ = tz2_tz1 * f_897_ - tx2_tx1 * f_899_;
      f_902_ = tx2_tx1 * f_898_ - ty2_ty1 * f_897_;
      f_903_ = 1.0F / (f_900_ * tx3_tx1 + f_901_ * ty3_ty1 + f_902_ * tz3_tz1);
      v[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
      v[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
      v[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
      this.textureUCoordinates[face] = u;
      this.textureVCoordinates[face] = v;
   }

   public TriangleUV computeUv1(int face, Vector3D aTex, Vector3D bTex, Vector3D cTex) {
      float[] u = new float[3];
      float[] v = new float[3];
      int faceA = this.faceIndicesA[face];
      int faceB = this.faceIndicesB[face];
      int faceC = this.faceIndicesC[face];
      Vector3D a = new Vector3D(this.verticesXCoordinate[faceA], this.verticesYCoordinate[faceA], this.verticesZCoordinate[faceA]);
      Vector3D b = new Vector3D(this.verticesXCoordinate[faceB], this.verticesYCoordinate[faceB], this.verticesZCoordinate[faceB]);
      Vector3D c = new Vector3D(this.verticesXCoordinate[faceC], this.verticesYCoordinate[faceC], this.verticesZCoordinate[faceC]);
      Vector3D PM = bTex.subtract(aTex);
      Vector3D PN = cTex.subtract(aTex);
      Vector3D PA = a.subtract(aTex);
      Vector3D PB = b.subtract(aTex);
      Vector3D PC = c.subtract(aTex);
      Vector3D PMxPN = PM.crossProduct(PN);
      Vector3D U = PN.crossProduct(PMxPN);
      double Mu = 1.0 / U.dotProduct(PM);
      double uA = U.dotProduct(PA) * Mu;
      double uB = U.dotProduct(PB) * Mu;
      double uC = U.dotProduct(PC) * Mu;
      Vector3D V = PM.crossProduct(PMxPN);
      double Mv = 1.0 / V.dotProduct(PN);
      double vA = V.dotProduct(PA) * Mv;
      double vB = V.dotProduct(PB) * Mv;
      double vC = V.dotProduct(PC) * Mv;
      u[0] = (float)uA;
      u[1] = (float)uB;
      u[2] = (float)uC;
      v[0] = (float)vA;
      v[1] = (float)vB;
      v[2] = (float)vC;
      return new TriangleUV(u[0], u[1], u[2], v[0], v[1], v[2]);
   }

   public void computeUvTest(int i) {
      int face = 22;
      int aTex = 0;
      int bTex = 31;
      int cTex = 27;
      float[] u = new float[3];
      float[] v = new float[3];
      int faceVertexIdx1 = this.faceIndicesA[face];
      int faceVertexIdx2 = this.faceIndicesB[face];
      int faceVertexIdx3 = this.faceIndicesC[face];
      short texturedFaceVertexIdx1 = (short)aTex;
      short texturedFaceVertexIdx2 = (short)bTex;
      short texturedFaceVertexIdx3 = (short)cTex;
      float triangleX = this.verticesXCoordinate[texturedFaceVertexIdx1];
      float triangleY = this.verticesYCoordinate[texturedFaceVertexIdx1];
      float triangleZ = this.verticesZCoordinate[texturedFaceVertexIdx1];
      float tx2_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx2] - triangleX;
      float ty2_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx2] - triangleY;
      float tz2_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx2] - triangleZ;
      float tx3_tx1 = this.verticesXCoordinate[texturedFaceVertexIdx3] - triangleX;
      float ty3_ty1 = this.verticesYCoordinate[texturedFaceVertexIdx3] - triangleY;
      float tz3_tz1 = this.verticesZCoordinate[texturedFaceVertexIdx3] - triangleZ;
      float v1_t1 = this.verticesXCoordinate[faceVertexIdx1] - triangleX;
      float vy_t1 = this.verticesYCoordinate[faceVertexIdx1] - triangleY;
      float vz_t1 = this.verticesZCoordinate[faceVertexIdx1] - triangleZ;
      float vx2_tx1 = this.verticesXCoordinate[faceVertexIdx2] - triangleX;
      float vy2_ty1 = this.verticesYCoordinate[faceVertexIdx2] - triangleY;
      float vz2_tz1 = this.verticesZCoordinate[faceVertexIdx2] - triangleZ;
      float vx3_tx1 = this.verticesXCoordinate[faceVertexIdx3] - triangleX;
      float vy3_ty1 = this.verticesYCoordinate[faceVertexIdx3] - triangleY;
      float vz3_tz1 = this.verticesZCoordinate[faceVertexIdx3] - triangleZ;
      float f_897_ = ty2_ty1 * tz3_tz1 - tz2_tz1 * ty3_ty1;
      float f_898_ = tz2_tz1 * tx3_tx1 - tx2_tx1 * tz3_tz1;
      float f_899_ = tx2_tx1 * ty3_ty1 - ty2_ty1 * tx3_tx1;
      float f_900_ = ty3_ty1 * f_899_ - tz3_tz1 * f_898_;
      float f_901_ = tz3_tz1 * f_897_ - tx3_tx1 * f_899_;
      float f_902_ = tx3_tx1 * f_898_ - ty3_ty1 * f_897_;
      float f_903_ = 1.0F / (f_900_ * tx2_tx1 + f_901_ * ty2_ty1 + f_902_ * tz2_tz1);
      u[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
      u[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
      u[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
      f_900_ = ty2_ty1 * f_899_ - tz2_tz1 * f_898_;
      f_901_ = tz2_tz1 * f_897_ - tx2_tx1 * f_899_;
      f_902_ = tx2_tx1 * f_898_ - ty2_ty1 * f_897_;
      f_903_ = 1.0F / (f_900_ * tx3_tx1 + f_901_ * ty3_ty1 + f_902_ * tz3_tz1);
      v[0] = (f_900_ * v1_t1 + f_901_ * vy_t1 + f_902_ * vz_t1) * f_903_;
      v[1] = (f_900_ * vx2_tx1 + f_901_ * vy2_ty1 + f_902_ * vz2_tz1) * f_903_;
      v[2] = (f_900_ * vx3_tx1 + f_901_ * vy3_ty1 + f_902_ * vz3_tz1) * f_903_;
      this.textureUCoordinates[face] = u;
      this.textureVCoordinates[face] = v;
   }

   public boolean isTextured(int face) {
      return this.triangleInfo[face] >= 2;
   }

   public void convertTexturesToOldFormat() {
      if (this.faceMaterial != null && this.faceTexture != null) {
         if (!IntStreamEx.of(this.faceMaterial).anyMatch(x -> x > 117)) {
            if (this.triangleInfo == null) {
               this.triangleInfo = new int[this.triangleCount];
            }

            for (int i = 0; i < this.triangleCount; i++) {
               if (this.faceMaterial[i] != -1 && this.faceTexture[i] >= 0) {
                  int mask = 2 + this.faceTexture[i] * 4;
                  this.triangleInfo[i] = mask;
                  this.triangleColors[i] = this.faceMaterial[i];
               } else {
                  this.triangleInfo[i] = 0;
               }
            }
         }
      }
   }

   public byte[] encodeNew() {
      ByteBuf master = Unpooled.buffer(16384);
      ByteBuf face_mappings_buffer = Unpooled.buffer(0);
      ByteBuf vertex_flags_buffer = Unpooled.buffer(0);
      ByteBuf face_types_buffer = Unpooled.buffer(0);
      ByteBuf face_index_types_buffer = Unpooled.buffer(0);
      ByteBuf face_priorities_buffer = Unpooled.buffer(0);
      ByteBuf face_skins_buffer = Unpooled.buffer(0);
      ByteBuf vertex_skins_buffer = Unpooled.buffer(0);
      ByteBuf face_alphas_buffer = Unpooled.buffer(0);
      ByteBuf face_indices_buffer = Unpooled.buffer(0);
      ByteBuf face_materials_buffer = Unpooled.buffer(0);
      ByteBuf face_textures_buffer = Unpooled.buffer(0);
      ByteBuf face_colors_buffer = Unpooled.buffer(0);
      ByteBuf vertex_x_buffer = Unpooled.buffer(0);
      ByteBuf vertex_y_buffer = Unpooled.buffer(0);
      ByteBuf vertex_z_buffer = Unpooled.buffer(0);
      ByteBuf simple_textures_buffer = Unpooled.buffer(0);
      ByteBuf footer_buffer = Unpooled.buffer(0);
      ByteBuf[] buffers = new ByteBuf[]{
         face_mappings_buffer,
         vertex_flags_buffer,
         face_types_buffer,
         face_index_types_buffer,
         face_priorities_buffer,
         face_skins_buffer,
         vertex_skins_buffer,
         face_alphas_buffer,
         face_indices_buffer,
         face_materials_buffer,
         face_textures_buffer,
         face_colors_buffer,
         vertex_x_buffer,
         vertex_y_buffer,
         vertex_z_buffer,
         simple_textures_buffer,
         footer_buffer
      };
      if (this.texturedFaces > 0) {
         for (int face = 0; face < this.texturedFaces; face++) {
            face_mappings_buffer.writeByte(this.textureMap == null ? 0 : this.textureMap[face]);
         }
      }

      boolean hasVertexSkins = this.vertexWeights != null;
      int baseX = 0;
      int baseY = 0;
      int baseZ = 0;

      for (int vertex = 0; vertex < this.vertexCount; vertex++) {
         int x = this.verticesXCoordinate[vertex];
         int y = this.verticesYCoordinate[vertex];
         int z = this.verticesZCoordinate[vertex];
         int xoff = x - baseX;
         int yoff = y - baseY;
         int zoff = z - baseZ;
         int flag = 0;
         if (xoff != 0) {
            ByteBufUtils.writeUnsignedSmart(xoff, vertex_x_buffer);
            flag |= 1;
         }

         if (yoff != 0) {
            ByteBufUtils.writeUnsignedSmart(yoff, vertex_y_buffer);
            flag |= 2;
         }

         if (zoff != 0) {
            ByteBufUtils.writeUnsignedSmart(zoff, vertex_z_buffer);
            flag |= 4;
         }

         vertex_flags_buffer.writeByte(flag);
         this.verticesXCoordinate[vertex] = baseX + xoff;
         this.verticesYCoordinate[vertex] = baseY + yoff;
         this.verticesZCoordinate[vertex] = baseZ + zoff;
         baseX = this.verticesXCoordinate[vertex];
         baseY = this.verticesYCoordinate[vertex];
         baseZ = this.verticesZCoordinate[vertex];
         if (hasVertexSkins) {
            int weight = this.vertexWeights[vertex];
            vertex_skins_buffer.writeByte(weight);
         }
      }

      boolean hasFaceTypes = this.triangleInfo != null;
      boolean hasFacePriorities = this.trianglePriorities != null;
      boolean hasFaceAlpha = this.triangleAlpha != null;
      boolean hasFaceSkins = this.triangleSkin != null;
      boolean hasFaceTextures = this.faceMaterial != null;

      for (int face = 0; face < this.triangleCount; face++) {
         face_colors_buffer.writeShort(this.triangleColors[face]);
         if (hasFaceTypes) {
            face_types_buffer.writeByte(this.triangleInfo[face]);
         }

         if (hasFacePriorities) {
            face_priorities_buffer.writeByte(this.trianglePriorities[face]);
         }

         if (hasFaceAlpha) {
            face_alphas_buffer.writeByte(this.triangleAlpha[face]);
         }

         if (hasFaceSkins) {
            int weight = this.triangleSkin[face];
            face_skins_buffer.writeByte(weight);
         }

         if (hasFaceTextures) {
            face_materials_buffer.writeShort(this.faceMaterial[face] + 1);
         }

         if (this.faceTexture != null && this.faceMaterial[face] != -1) {
            face_textures_buffer.writeByte(this.faceTexture[face] + 1);
         }
      }

      this.encodeIndices(face_indices_buffer, face_index_types_buffer);
      this.encodeMapping(simple_textures_buffer);
      footer_buffer.writeShort(this.vertexCount);
      footer_buffer.writeShort(this.triangleCount);
      footer_buffer.writeByte(this.texturedFaces);
      int flags = 0;
      if (hasFaceTypes) {
         flags |= 1;
      }

      footer_buffer.writeByte(flags);
      footer_buffer.writeByte(hasFacePriorities ? -1 : this.modelPriority);
      footer_buffer.writeBoolean(hasFaceAlpha);
      footer_buffer.writeBoolean(hasFaceSkins);
      footer_buffer.writeBoolean(hasFaceTextures);
      footer_buffer.writeBoolean(hasVertexSkins);
      footer_buffer.writeShort(vertex_x_buffer.writerIndex());
      footer_buffer.writeShort(vertex_y_buffer.writerIndex());
      footer_buffer.writeShort(vertex_z_buffer.writerIndex());
      footer_buffer.writeShort(face_indices_buffer.writerIndex());
      footer_buffer.writeShort(face_textures_buffer.writerIndex());
      Arrays.stream(buffers).forEach(master::writeBytes);
      master.writeByte(255);
      master.writeByte(255);
      byte[] data = new byte[master.writerIndex()];
      master.readBytes(data);
      return data;
   }

   private void encodeMapping(ByteBuf simple) {
      for (int face = 0; face < this.texturedFaces; face++) {
         int type = this.textureMap[face] & 255;
         if (type == 0) {
            simple.writeShort(this.textureVertexA[face]);
            simple.writeShort(this.textureVertexB[face]);
            simple.writeShort(this.textureVertexC[face]);
         }
      }
   }

   private void encodeIndices(ByteBuf ibuffer, ByteBuf tbuffer) {
      short lasta = 0;
      short lastb = 0;
      short lastc = 0;
      int pacc = 0;

      for (int fndex = 0; fndex < this.triangleCount; fndex++) {
         short cura = (short)this.faceIndicesA[fndex];
         short curb = (short)this.faceIndicesB[fndex];
         short curc = (short)this.faceIndicesC[fndex];
         if (cura == lastb && curb == lasta && curc != lastc) {
            tbuffer.writeByte(4);
            ByteBufUtils.writeUnsignedSmart(curc - pacc, ibuffer);
            short back = lasta;
            lasta = lastb;
            lastb = back;
            lastc = curc;
            pacc = curc;
         } else if (cura == lastc && curb == lastb && curc != lastc) {
            tbuffer.writeByte(3);
            ByteBufUtils.writeUnsignedSmart(curc - pacc, ibuffer);
            lasta = lastc;
            lastc = curc;
            pacc = curc;
         } else if (cura == lasta && curb == lastc && curc != lastc) {
            tbuffer.writeByte(2);
            ByteBufUtils.writeUnsignedSmart(curc - pacc, ibuffer);
            lastb = lastc;
            lastc = curc;
            pacc = curc;
         } else {
            tbuffer.writeByte(1);
            ByteBufUtils.writeUnsignedSmart(cura - pacc, ibuffer);
            ByteBufUtils.writeUnsignedSmart(curb - cura, ibuffer);
            ByteBufUtils.writeUnsignedSmart(curc - curb, ibuffer);
            lasta = cura;
            lastb = curb;
            lastc = curc;
            pacc = curc;
         }
      }
   }

   public byte[] encode() {
      return this.encodeOld();
   }

   public byte[] encodeOldWithParticles() {
      boolean removeTextures = this.texturedFaces > 0
         && (
            IntStreamEx.of(this.textureVertexA).anyMatch(x -> x < 0)
               || IntStreamEx.of(this.textureVertexB).anyMatch(x -> x < 0)
               || IntStreamEx.of(this.textureVertexC).anyMatch(x -> x < 0)
         );
      if (removeTextures) {
         this.texturedFaces = 0;
         this.textureVertexA = null;
         this.textureVertexB = null;
         this.textureVertexC = null;

         for (int i = 0; i < this.triangleCount; i++) {
            if (this.triangleInfo[i] >= 2) {
               this.triangleInfo[i] = 0;
            }
         }
      }

      ByteBuf masterBuffer = Unpooled.buffer(10000);
      ByteBuf vertexFlagsBuffer = Unpooled.buffer();
      ByteBuf faceTypesBuffer = Unpooled.buffer();
      ByteBuf faceIndexTypesBuffer = Unpooled.buffer();
      ByteBuf trianglePrioritiesBuffer = Unpooled.buffer();
      ByteBuf faceSkinsBuffer = Unpooled.buffer();
      ByteBuf vertexSkinsBuffer = Unpooled.buffer();
      ByteBuf faceAlphasBuffer = Unpooled.buffer();
      ByteBuf triangleIndicesBuffer = Unpooled.buffer();
      ByteBuf faceColorsBuffer = Unpooled.buffer();
      ByteBuf verticesXBuffer = Unpooled.buffer();
      ByteBuf verticesYBuffer = Unpooled.buffer();
      ByteBuf verticesZBuffer = Unpooled.buffer();
      ByteBuf texturesBuffer = Unpooled.buffer();
      ByteBuf particlesBuffer = Unpooled.buffer();
      ByteBuf footerBuffer = Unpooled.buffer();
      ByteBuf[] buffers = new ByteBuf[]{
         vertexFlagsBuffer,
         faceIndexTypesBuffer,
         trianglePrioritiesBuffer,
         faceSkinsBuffer,
         faceTypesBuffer,
         vertexSkinsBuffer,
         faceAlphasBuffer,
         triangleIndicesBuffer,
         faceColorsBuffer,
         texturesBuffer,
         verticesXBuffer,
         verticesYBuffer,
         verticesZBuffer,
         particlesBuffer,
         footerBuffer
      };
      boolean hasVertexLabels = this.vertexWeights != null;
      int baseX = 0;
      int baseY = 0;
      int baseZ = 0;

      for (int vertex = 0; vertex < this.vertexCount; vertex++) {
         int x = this.verticesXCoordinate[vertex];
         int y = this.verticesYCoordinate[vertex];
         int z = this.verticesZCoordinate[vertex];
         int xOffset = x - baseX;
         int yOffset = y - baseY;
         int zOffset = z - baseZ;
         int flag = 0;
         if (xOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(xOffset, verticesXBuffer);
            flag |= 1;
         }

         if (yOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(yOffset, verticesYBuffer);
            flag |= 2;
         }

         if (zOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(zOffset, verticesZBuffer);
            flag |= 4;
         }

         vertexFlagsBuffer.writeByte(flag);
         this.verticesXCoordinate[vertex] = baseX + xOffset;
         this.verticesYCoordinate[vertex] = baseY + yOffset;
         this.verticesZCoordinate[vertex] = baseZ + zOffset;
         baseX = this.verticesXCoordinate[vertex];
         baseY = this.verticesYCoordinate[vertex];
         baseZ = this.verticesZCoordinate[vertex];
         if (hasVertexLabels) {
            int weight = this.vertexWeights[vertex];
            vertexSkinsBuffer.writeByte(weight);
         }
      }

      boolean hasTriangleInfo = this.triangleInfo != null;
      boolean hasTrianglePriorities = this.trianglePriorities != null;
      boolean hasTriangleAlpha = this.triangleAlpha != null;
      boolean hasTriangleSkins = this.triangleSkin != null;

      for (int face = 0; face < this.triangleCount; face++) {
         faceColorsBuffer.writeShort(this.triangleColors[face]);
         if (hasTriangleInfo) {
            faceTypesBuffer.writeByte(this.triangleInfo[face]);
         }

         if (hasTrianglePriorities) {
            trianglePrioritiesBuffer.writeByte(this.trianglePriorities[face]);
         }

         if (hasTriangleAlpha) {
            faceAlphasBuffer.writeByte(this.triangleAlpha[face]);
         }

         if (hasTriangleSkins) {
            int weight = this.triangleSkin[face];
            faceSkinsBuffer.writeByte(weight);
         }
      }

      int lastA = 0;
      int lastB = 0;
      int lastC = 0;
      int pAcc = 0;

      for (int face = 0; face < this.triangleCount; face++) {
         int currentA = this.faceIndicesA[face];
         int currentB = this.faceIndicesB[face];
         int currentC = this.faceIndicesC[face];
         if (currentA == lastB && currentB == lastA && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(4);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, triangleIndicesBuffer);
            int back = lastA;
            lastA = lastB;
            lastB = back;
            lastC = currentC;
            pAcc = currentC;
         } else if (currentA == lastC && currentB == lastB && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(3);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, triangleIndicesBuffer);
            lastA = lastC;
            lastC = currentC;
            pAcc = currentC;
         } else if (currentA == lastA && currentB == lastC && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(2);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, triangleIndicesBuffer);
            lastB = lastC;
            lastC = currentC;
            pAcc = currentC;
         } else {
            faceIndexTypesBuffer.writeByte(1);
            ByteBufUtils.writeUnsignedSmart(currentA - pAcc, triangleIndicesBuffer);
            ByteBufUtils.writeUnsignedSmart(currentB - currentA, triangleIndicesBuffer);
            ByteBufUtils.writeUnsignedSmart(currentC - currentB, triangleIndicesBuffer);
            lastA = currentA;
            lastB = currentB;
            lastC = currentC;
            pAcc = currentC;
         }
      }

      for (int face = 0; face < this.texturedFaces; face++) {
         texturesBuffer.writeShort(this.textureVertexA[face]);
         texturesBuffer.writeShort(this.textureVertexB[face]);
         texturesBuffer.writeShort(this.textureVertexC[face]);
      }

      boolean hasParticles = Arrays.stream(this.particleVertices).anyMatch(ix -> ix > 0);
      int particleCount = 0;
      System.out.println("Has particles: " + hasParticles);
      if (hasParticles) {
         for (int i = 0; i < this.particleVertices.length; i++) {
            int id = this.particleVertices[i];
            if (id > 0) {
               particlesBuffer.writeShort(i);
               particlesBuffer.writeShort(id);
               particleCount++;
            }
         }
      }

      System.out.println("PARTICLE COUNT = " + particleCount);
      footerBuffer.writeShort(this.vertexCount);
      footerBuffer.writeShort(this.triangleCount);
      footerBuffer.writeByte(this.texturedFaces);
      footerBuffer.writeByte(hasTriangleInfo ? 1 : 0);
      footerBuffer.writeByte(hasTrianglePriorities ? -1 : this.modelPriority);
      footerBuffer.writeBoolean(hasTriangleAlpha);
      footerBuffer.writeBoolean(hasTriangleSkins);
      footerBuffer.writeBoolean(hasVertexLabels);
      footerBuffer.writeShort(verticesXBuffer.writerIndex());
      footerBuffer.writeShort(verticesYBuffer.writerIndex());
      footerBuffer.writeShort(verticesZBuffer.writerIndex());
      footerBuffer.writeShort(triangleIndicesBuffer.writerIndex());
      footerBuffer.writeShort(hasParticles ? particleCount : 0);
      int i = 0;

      for (ByteBuf buf : buffers) {
         masterBuffer.writeBytes(buf);
         i++;
      }

      masterBuffer.writeByte(255);
      masterBuffer.writeByte(255);
      masterBuffer.writeByte(255);
      byte[] data = new byte[masterBuffer.writerIndex()];
      masterBuffer.readBytes(data);
      return data;
   }

   public byte[] encodeOld() {
      ByteBuf masterBuffer = Unpooled.buffer(10000);
      ByteBuf vertexFlagsBuffer = Unpooled.buffer();
      ByteBuf faceTypesBuffer = Unpooled.buffer();
      ByteBuf faceIndexTypesBuffer = Unpooled.buffer();
      ByteBuf trianglePrioritiesBuffer = Unpooled.buffer();
      ByteBuf faceSkinsBuffer = Unpooled.buffer();
      ByteBuf vertexSkinsBuffer = Unpooled.buffer();
      ByteBuf faceAlphasBuffer = Unpooled.buffer();
      ByteBuf triangleIndicesBuffer = Unpooled.buffer();
      ByteBuf faceColorsBuffer = Unpooled.buffer();
      ByteBuf verticesXBuffer = Unpooled.buffer();
      ByteBuf verticesYBuffer = Unpooled.buffer();
      ByteBuf verticesZBuffer = Unpooled.buffer();
      ByteBuf texturesBuffer = Unpooled.buffer();
      ByteBuf footerBuffer = Unpooled.buffer();
      ByteBuf[] buffers = new ByteBuf[]{
         vertexFlagsBuffer,
         faceIndexTypesBuffer,
         trianglePrioritiesBuffer,
         faceSkinsBuffer,
         faceTypesBuffer,
         vertexSkinsBuffer,
         faceAlphasBuffer,
         triangleIndicesBuffer,
         faceColorsBuffer,
         texturesBuffer,
         verticesXBuffer,
         verticesYBuffer,
         verticesZBuffer,
         footerBuffer
      };
      boolean hasVertexLabels = this.vertexWeights != null;
      int baseX = 0;
      int baseY = 0;
      int baseZ = 0;

      for (int vertex = 0; vertex < this.vertexCount; vertex++) {
         int x = this.verticesXCoordinate[vertex];
         int y = this.verticesYCoordinate[vertex];
         int z = this.verticesZCoordinate[vertex];
         int xOffset = x - baseX;
         int yOffset = y - baseY;
         int zOffset = z - baseZ;
         int flag = 0;
         if (xOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(xOffset, verticesXBuffer);
            flag |= 1;
         }

         if (yOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(yOffset, verticesYBuffer);
            flag |= 2;
         }

         if (zOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(zOffset, verticesZBuffer);
            flag |= 4;
         }

         vertexFlagsBuffer.writeByte(flag);
         this.verticesXCoordinate[vertex] = baseX + xOffset;
         this.verticesYCoordinate[vertex] = baseY + yOffset;
         this.verticesZCoordinate[vertex] = baseZ + zOffset;
         baseX = this.verticesXCoordinate[vertex];
         baseY = this.verticesYCoordinate[vertex];
         baseZ = this.verticesZCoordinate[vertex];
         if (hasVertexLabels) {
            int weight = this.vertexWeights[vertex];
            vertexSkinsBuffer.writeByte(weight);
         }
      }

      boolean hasTriangleInfo = this.triangleInfo != null;
      boolean hasTrianglePriorities = this.trianglePriorities != null;
      boolean hasTriangleAlpha = this.triangleAlpha != null;
      boolean hasTriangleSkins = this.triangleSkin != null;

      for (int face = 0; face < this.triangleCount; face++) {
         faceColorsBuffer.writeShort(this.triangleColors[face]);
         if (hasTriangleInfo) {
            faceTypesBuffer.writeByte(this.triangleInfo[face]);
         }

         if (hasTrianglePriorities) {
            trianglePrioritiesBuffer.writeByte(this.trianglePriorities[face]);
         }

         if (hasTriangleAlpha) {
            faceAlphasBuffer.writeByte(this.triangleAlpha[face]);
         }

         if (hasTriangleSkins) {
            int weight = this.triangleSkin[face];
            faceSkinsBuffer.writeByte(weight);
         }
      }

      int lastA = 0;
      int lastB = 0;
      int lastC = 0;
      int pAcc = 0;

      for (int face = 0; face < this.triangleCount; face++) {
         int currentA = this.faceIndicesA[face];
         int currentB = this.faceIndicesB[face];
         int currentC = this.faceIndicesC[face];
         if (currentA == lastB && currentB == lastA && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(4);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, triangleIndicesBuffer);
            int back = lastA;
            lastA = lastB;
            lastB = back;
            lastC = currentC;
            pAcc = currentC;
         } else if (currentA == lastC && currentB == lastB && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(3);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, triangleIndicesBuffer);
            lastA = lastC;
            lastC = currentC;
            pAcc = currentC;
         } else if (currentA == lastA && currentB == lastC && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(2);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, triangleIndicesBuffer);
            lastB = lastC;
            lastC = currentC;
            pAcc = currentC;
         } else {
            faceIndexTypesBuffer.writeByte(1);
            ByteBufUtils.writeUnsignedSmart(currentA - pAcc, triangleIndicesBuffer);
            ByteBufUtils.writeUnsignedSmart(currentB - currentA, triangleIndicesBuffer);
            ByteBufUtils.writeUnsignedSmart(currentC - currentB, triangleIndicesBuffer);
            lastA = currentA;
            lastB = currentB;
            lastC = currentC;
            pAcc = currentC;
         }
      }

      for (int face = 0; face < this.texturedFaces; face++) {
         texturesBuffer.writeShort(this.textureVertexA[face]);
         texturesBuffer.writeShort(this.textureVertexB[face]);
         texturesBuffer.writeShort(this.textureVertexC[face]);
      }

      footerBuffer.writeShort(this.vertexCount);
      footerBuffer.writeShort(this.triangleCount);
      footerBuffer.writeByte(this.texturedFaces);
      footerBuffer.writeByte(hasTriangleInfo ? 1 : 0);
      footerBuffer.writeByte(hasTrianglePriorities ? -1 : this.modelPriority);
      footerBuffer.writeBoolean(hasTriangleAlpha);
      footerBuffer.writeBoolean(hasTriangleSkins);
      footerBuffer.writeBoolean(hasVertexLabels);
      footerBuffer.writeShort(verticesXBuffer.writerIndex());
      footerBuffer.writeShort(verticesYBuffer.writerIndex());
      footerBuffer.writeShort(verticesZBuffer.writerIndex());
      footerBuffer.writeShort(triangleIndicesBuffer.writerIndex());
      Arrays.stream(buffers).forEach(masterBuffer::writeBytes);
      byte[] data = new byte[masterBuffer.writerIndex()];
      masterBuffer.readBytes(data);
      return data;
   }

   public byte[] convertNewToOld() {
      ByteBuf masterBuffer = Unpooled.buffer(8192);
      ByteBuf vertexFlagsBuffer = Unpooled.buffer();
      ByteBuf faceTypesBuffer = Unpooled.buffer();
      ByteBuf faceIndexTypesBuffer = Unpooled.buffer();
      ByteBuf trianglePrioritiesBuffer = Unpooled.buffer();
      ByteBuf faceSkinsBuffer = Unpooled.buffer();
      ByteBuf vertexSkinsBuffer = Unpooled.buffer();
      ByteBuf faceAlphasBuffer = Unpooled.buffer();
      ByteBuf faceIndicesBuffer = Unpooled.buffer();
      ByteBuf faceColorsBuffer = Unpooled.buffer();
      ByteBuf verticesXBuffer = Unpooled.buffer();
      ByteBuf verticesYBuffer = Unpooled.buffer();
      ByteBuf verticesZBuffer = Unpooled.buffer();
      ByteBuf texturesBuffer = Unpooled.buffer();
      ByteBuf footerBuffer = Unpooled.buffer();
      ByteBuf[] buffers = new ByteBuf[]{
         vertexFlagsBuffer,
         faceIndexTypesBuffer,
         trianglePrioritiesBuffer,
         faceSkinsBuffer,
         faceTypesBuffer,
         vertexSkinsBuffer,
         faceIndicesBuffer,
         faceAlphasBuffer,
         faceColorsBuffer,
         texturesBuffer,
         verticesXBuffer,
         verticesYBuffer,
         verticesZBuffer,
         footerBuffer
      };
      boolean hasVertexLabels = this.vertexWeights != null;
      int baseX = 0;
      int baseY = 0;
      int baseZ = 0;

      for (int vertex = 0; vertex < this.vertexCount; vertex++) {
         int x = this.verticesXCoordinate[vertex];
         int y = this.verticesYCoordinate[vertex];
         int z = this.verticesZCoordinate[vertex];
         int xOffset = x - baseX;
         int yOffset = y - baseY;
         int zOffset = z - baseZ;
         int flag = 0;
         if (xOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(xOffset, verticesXBuffer);
            flag |= 1;
         }

         if (yOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(yOffset, verticesYBuffer);
            flag |= 2;
         }

         if (zOffset != 0) {
            ByteBufUtils.writeUnsignedSmart(zOffset, verticesZBuffer);
            flag |= 4;
         }

         vertexFlagsBuffer.writeByte(flag);
         this.verticesXCoordinate[vertex] = baseX + xOffset;
         this.verticesYCoordinate[vertex] = baseY + yOffset;
         this.verticesZCoordinate[vertex] = baseZ + zOffset;
         baseX = this.verticesXCoordinate[vertex];
         baseY = this.verticesYCoordinate[vertex];
         baseZ = this.verticesZCoordinate[vertex];
         if (hasVertexLabels) {
            int weight = this.vertexWeights[vertex];
            if (weight >= -1 && weight <= 254) {
               vertexSkinsBuffer.writeByte(weight);
            }
         }
      }

      boolean hasTriangleInfo = this.triangleInfo != null;
      boolean hasTrianglePriorities = this.trianglePriorities != null;
      boolean hasFaceAlpha = this.triangleAlpha != null;
      boolean hasTriangleSkins = this.triangleSkin != null;

      for (int face = 0; face < this.triangleCount; face++) {
         if (this.triangleColors[face] == 127) {
            System.out.println("Found it");
            faceColorsBuffer.writeShort(this.faceMaterial[face] + 1);
         } else {
            faceColorsBuffer.writeShort(this.triangleColors[face]);
         }

         if (hasTriangleInfo) {
            if (this.faceTexture[face] == 2) {
               faceTypesBuffer.writeByte(10);
            } else if (this.faceTexture[face] == 1) {
               faceTypesBuffer.writeByte(6);
            } else if (this.faceTexture[face] == 0) {
               faceTypesBuffer.writeByte(0);
            }
         }

         if (hasTrianglePriorities) {
            trianglePrioritiesBuffer.writeByte(this.trianglePriorities[face]);
         }

         if (hasFaceAlpha) {
            faceAlphasBuffer.writeByte(this.triangleAlpha[face]);
         }

         if (hasTriangleSkins) {
            int weight = this.triangleSkin[face];
            if (weight >= -1 && weight <= 254) {
               faceSkinsBuffer.writeByte(weight);
            }
         }
      }

      int lastA = 0;
      int lastB = 0;
      int lastC = 0;
      int pAcc = 0;

      for (int face = 0; face < this.triangleCount; face++) {
         int currentA = this.faceIndicesA[face];
         int currentB = this.faceIndicesB[face];
         int currentC = this.faceIndicesC[face];
         if (currentA == lastB && currentB == lastA && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(4);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, faceIndicesBuffer);
            int back = lastA;
            lastA = lastB;
            lastB = back;
            lastC = currentC;
            pAcc = currentC;
         } else if (currentA == lastC && currentB == lastB && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(3);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, faceIndicesBuffer);
            lastA = lastC;
            lastC = currentC;
            pAcc = currentC;
         } else if (currentA == lastA && currentB == lastC && currentC != lastC) {
            faceIndexTypesBuffer.writeByte(2);
            ByteBufUtils.writeUnsignedSmart(currentC - pAcc, faceIndicesBuffer);
            lastB = lastC;
            lastC = currentC;
            pAcc = currentC;
         } else {
            faceIndexTypesBuffer.writeByte(1);
            ByteBufUtils.writeUnsignedSmart(currentA - pAcc, faceIndicesBuffer);
            ByteBufUtils.writeUnsignedSmart(currentB - currentA, faceIndicesBuffer);
            ByteBufUtils.writeUnsignedSmart(currentC - currentB, faceIndicesBuffer);
            lastA = currentA;
            lastB = currentB;
            lastC = currentC;
            pAcc = currentC;
         }
      }

      for (int face = 0; face < this.texturedFaces; face++) {
         texturesBuffer.writeShort(this.textureVertexA[face]);
         texturesBuffer.writeShort(this.textureVertexB[face]);
         texturesBuffer.writeShort(this.textureVertexC[face]);
      }

      footerBuffer.writeShort(this.vertexCount);
      footerBuffer.writeShort(this.triangleCount);
      footerBuffer.writeByte(this.texturedFaces);
      int flags = 0;
      if (hasTriangleInfo) {
         flags |= 1;
      }

      footerBuffer.writeByte(flags);
      footerBuffer.writeByte(hasTrianglePriorities ? -1 : this.modelPriority);
      footerBuffer.writeBoolean(hasFaceAlpha);
      footerBuffer.writeBoolean(hasTriangleSkins);
      footerBuffer.writeBoolean(hasVertexLabels);
      footerBuffer.writeShort(verticesXBuffer.writerIndex());
      footerBuffer.writeShort(verticesYBuffer.writerIndex());
      footerBuffer.writeShort(verticesZBuffer.writerIndex());
      footerBuffer.writeShort(faceIndicesBuffer.writerIndex());
      Arrays.stream(buffers).forEach(masterBuffer::writeBytes);
      byte[] data = new byte[masterBuffer.writerIndex()];
      masterBuffer.readBytes(data);
      return data;
   }

   public void decode317(byte[] data, int id) {
      try {
         System.out.println("Decoded old model " + id + " | " + data.length);
         this.oldModel = true;
         this.modelId = id;
         Buffer first = new Buffer(data);
         Buffer second = new Buffer(data);
         Buffer third = new Buffer(data);
         Buffer fourth = new Buffer(data);
         Buffer fifth = new Buffer(data);
         first.pos = data.length - 18;
         this.vertexCount = first.getUnsignedShort();
         this.triangleCount = first.getUnsignedShort();
         this.texturedFaces = first.getUnsignedByte();
         int renderTypeOpcode = first.getUnsignedByte();
         int renderPriorityOpcode = first.getUnsignedByte();
         int triangleAlphaOpcode = first.getUnsignedByte();
         int triangleSkinOpcode = first.getUnsignedByte();
         int vertexLabelOpcode = first.getUnsignedByte();
         int verticesXCoordinateOffset = first.getUnsignedShort();
         int verticesYCoordinateOffset = first.getUnsignedShort();
         int verticesZCoordinateOffset = first.getUnsignedShort();
         int triangleIndicesOffset = first.getUnsignedShort();
         int pos = 0;
         int vertexFlagOffset = pos;
         pos += this.vertexCount;
         int triangleCompressTypeOffset = pos;
         pos += this.triangleCount;
         int facePriorityOffset = pos;
         if (renderPriorityOpcode == 255) {
            pos += this.triangleCount;
         }

         int triangleSkinOffset = pos;
         if (triangleSkinOpcode == 1) {
            pos += this.triangleCount;
         }

         int renderTypeOffset = pos;
         if (renderTypeOpcode == 1) {
            pos += this.triangleCount;
         }

         int vertexLabelsOffset = pos;
         if (vertexLabelOpcode == 1) {
            pos += this.vertexCount;
         }

         int triangleAlphaOffset = pos;
         if (triangleAlphaOpcode == 1) {
            pos += this.triangleCount;
         }

         int indicesOffset = pos;
         pos += triangleIndicesOffset;
         int triangleColorOffset = pos;
         pos += this.triangleCount * 2;
         int textureOffset = pos;
         pos += this.texturedFaces * 6;
         int xOffset = pos;
         pos += verticesXCoordinateOffset;
         int yOffset = pos;
         pos += verticesYCoordinateOffset;
         int zOffset = pos;
         this.particle_vertices = new int[this.vertexCount];
         this.verticesXCoordinate = new int[this.vertexCount];
         this.verticesYCoordinate = new int[this.vertexCount];
         this.verticesZCoordinate = new int[this.vertexCount];
         this.faceIndicesA = new int[this.triangleCount];
         this.faceIndicesB = new int[this.triangleCount];
         this.faceIndicesC = new int[this.triangleCount];
         if (this.texturedFaces > 0) {
            this.textureMap = new short[this.texturedFaces];
            this.textureVertexA = new short[this.texturedFaces];
            this.textureVertexB = new short[this.texturedFaces];
            this.textureVertexC = new short[this.texturedFaces];
         }

         if (vertexLabelOpcode == 1) {
            this.vertexWeights = new int[this.vertexCount];
         }

         if (renderTypeOpcode == 1) {
            this.triangleInfo = new int[this.triangleCount];
            this.faceTexture = new short[this.triangleCount];
            this.faceMaterial = new short[this.triangleCount];
            this.faceTextureMasks = new byte[this.triangleCount];
         }

         if (renderPriorityOpcode == 255) {
            this.trianglePriorities = new byte[this.triangleCount];
         } else {
            this.modelPriority = (byte)renderPriorityOpcode;
         }

         if (triangleAlphaOpcode == 1) {
            this.triangleAlpha = new int[this.triangleCount];
         }

         if (triangleSkinOpcode == 1) {
            this.triangleSkin = new int[this.triangleCount];
         }

         this.triangleColors = new short[this.triangleCount];
         first.pos = vertexFlagOffset;
         second.pos = xOffset;
         third.pos = yOffset;
         fourth.pos = zOffset;
         fifth.pos = vertexLabelsOffset;
         int baseX = 0;
         int baseY = 0;
         int baseZ = 0;

         for (int point = 0; point < this.vertexCount; point++) {
            int flag = first.getUnsignedByte();
            int x = 0;
            if ((flag & 1) != 0) {
               x = second.getSignedSmart();
            }

            int y = 0;
            if ((flag & 2) != 0) {
               y = third.getSignedSmart();
            }

            int z = 0;
            if ((flag & 4) != 0) {
               z = fourth.getSignedSmart();
            }

            this.verticesXCoordinate[point] = baseX + x;
            this.verticesYCoordinate[point] = baseY + y;
            this.verticesZCoordinate[point] = baseZ + z;
            baseX = this.verticesXCoordinate[point];
            baseY = this.verticesYCoordinate[point];
            baseZ = this.verticesZCoordinate[point];
            if (vertexLabelOpcode == 1) {
               this.vertexWeights[point] = fifth.getUnsignedByte();
            }
         }

         first.pos = triangleColorOffset;
         second.pos = renderTypeOffset;
         third.pos = facePriorityOffset;
         fourth.pos = triangleAlphaOffset;
         System.out.println("Fourth pos = " + fourth.pos);
         fifth.pos = triangleSkinOffset;

         for (int face = 0; face < this.triangleCount; face++) {
            int color = first.getUnsignedShort();
            this.triangleColors[face] = (short)color;
            if (renderTypeOpcode == 1) {
               this.triangleInfo[face] = second.getUnsignedByte();
            }

            if (renderPriorityOpcode == 255) {
               this.trianglePriorities[face] = third.getSignedByte();
            }

            if (triangleAlphaOpcode == 1) {
               this.triangleAlpha[face] = fourth.getSignedByte();
               if (this.triangleAlpha[face] < 0) {
                  this.triangleAlpha[face] = 256 + this.triangleAlpha[face];
               }
            }

            if (triangleSkinOpcode == 1) {
               this.triangleSkin[face] = fifth.getUnsignedByte();
            }
         }

         first.pos = indicesOffset;
         second.pos = triangleCompressTypeOffset;
         int a = 0;
         int b = 0;
         int c = 0;
         int offset = 0;

         for (int face = 0; face < this.triangleCount; face++) {
            int opcode = second.getUnsignedByte();
            if (opcode == 1) {
               a = first.getSignedSmart() + offset;
               offset = a;
               b = first.getSignedSmart() + offset;
               offset = b;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }

            if (opcode == 2) {
               b = c;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }

            if (opcode == 3) {
               a = c;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }

            if (opcode == 4) {
               int coordinate = a;
               a = b;
               b = coordinate;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }
         }

         first.pos = textureOffset;

         for (int face = 0; face < this.texturedFaces; face++) {
            this.textureMap[face] = 0;
            this.textureVertexA[face] = (short)first.getUnsignedShort();
            this.textureVertexB[face] = (short)first.getUnsignedShort();
            this.textureVertexC[face] = (short)first.getUnsignedShort();
         }

         if (this.triangleInfo == null) {
            this.triangleInfo = new int[this.triangleCount];
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void decode317Custom(byte[] data, int id) {
      try {
         this.oldModel = true;
         this.modelId = id;
         Buffer first = new Buffer(data);
         Buffer second = new Buffer(data);
         Buffer third = new Buffer(data);
         Buffer fourth = new Buffer(data);
         Buffer fifth = new Buffer(data);
         first.pos = data.length - 23;
         this.vertexCount = first.getUnsignedShort();
         this.triangleCount = first.getUnsignedShort();
         this.texturedFaces = first.getUnsignedByte();
         int renderTypeOpcode = first.getUnsignedByte();
         int renderPriorityOpcode = first.getUnsignedByte();
         int triangleAlphaOpcode = first.getUnsignedByte();
         int triangleSkinOpcode = first.getUnsignedByte();
         int vertexLabelOpcode = first.getUnsignedByte();
         int verticesXCoordinateOffset = first.getUnsignedShort();
         int verticesYCoordinateOffset = first.getUnsignedShort();
         int verticesZCoordinateOffset = first.getUnsignedShort();
         int triangleIndicesOffset = first.getUnsignedShort();
         int particleCount = first.getUnsignedShort();
         boolean hasParticles = particleCount > 0;
         System.out.println("Has particles when decoding = " + hasParticles);
         int pos = 0;
         int vertexFlagOffset = pos;
         pos += this.vertexCount;
         int triangleCompressTypeOffset = pos;
         pos += this.triangleCount;
         int facePriorityOffset = pos;
         if (renderPriorityOpcode == 255) {
            pos += this.triangleCount;
         }

         int triangleSkinOffset = pos;
         if (triangleSkinOpcode == 1) {
            pos += this.triangleCount;
         }

         int renderTypeOffset = pos;
         if (renderTypeOpcode == 1) {
            pos += this.triangleCount;
         }

         int vertexLabelsOffset = pos;
         if (vertexLabelOpcode == 1) {
            pos += this.vertexCount;
         }

         int triangleAlphaOffset = pos;
         if (triangleAlphaOpcode == 1) {
            pos += this.triangleCount;
         }

         int indicesOffset = pos;
         pos += triangleIndicesOffset;
         int triangleColorOffset = pos;
         pos += this.triangleCount * 2;
         int textureOffset = pos;
         pos += this.texturedFaces * 6;
         int xOffset = pos;
         pos += verticesXCoordinateOffset;
         int yOffset = pos;
         pos += verticesYCoordinateOffset;
         int zOffset = pos;
         this.particle_vertices = new int[this.vertexCount];
         this.verticesXCoordinate = new int[this.vertexCount];
         this.verticesYCoordinate = new int[this.vertexCount];
         this.verticesZCoordinate = new int[this.vertexCount];
         this.faceIndicesA = new int[this.triangleCount];
         this.faceIndicesB = new int[this.triangleCount];
         this.faceIndicesC = new int[this.triangleCount];
         if (this.texturedFaces > 0) {
            this.textureMap = new short[this.texturedFaces];
            this.textureVertexA = new short[this.texturedFaces];
            this.textureVertexB = new short[this.texturedFaces];
            this.textureVertexC = new short[this.texturedFaces];
         }

         if (vertexLabelOpcode == 1) {
            this.vertexWeights = new int[this.vertexCount];
         }

         if (renderTypeOpcode == 1) {
            this.triangleInfo = new int[this.triangleCount];
            this.faceTexture = new short[this.triangleCount];
            this.faceMaterial = new short[this.triangleCount];
            this.faceTextureMasks = new byte[this.triangleCount];
         }

         if (renderPriorityOpcode == 255) {
            this.trianglePriorities = new byte[this.triangleCount];
         } else {
            this.modelPriority = (byte)renderPriorityOpcode;
         }

         if (triangleAlphaOpcode == 1) {
            this.triangleAlpha = new int[this.triangleCount];
         }

         if (triangleSkinOpcode == 1) {
            this.triangleSkin = new int[this.triangleCount];
         }

         this.triangleColors = new short[this.triangleCount];
         first.pos = vertexFlagOffset;
         second.pos = xOffset;
         third.pos = yOffset;
         fourth.pos = zOffset;
         fifth.pos = vertexLabelsOffset;
         int baseX = 0;
         int baseY = 0;
         int baseZ = 0;

         for (int point = 0; point < this.vertexCount; point++) {
            int flag = first.getUnsignedByte();
            int x = 0;
            if ((flag & 1) != 0) {
               x = second.getSignedSmart();
            }

            int y = 0;
            if ((flag & 2) != 0) {
               y = third.getSignedSmart();
            }

            int z = 0;
            if ((flag & 4) != 0) {
               z = fourth.getSignedSmart();
            }

            this.verticesXCoordinate[point] = baseX + x;
            this.verticesYCoordinate[point] = baseY + y;
            this.verticesZCoordinate[point] = baseZ + z;
            baseX = this.verticesXCoordinate[point];
            baseY = this.verticesYCoordinate[point];
            baseZ = this.verticesZCoordinate[point];
            if (vertexLabelOpcode == 1) {
               this.vertexWeights[point] = fifth.getUnsignedByte();
            }
         }

         first.pos = triangleColorOffset;
         second.pos = renderTypeOffset;
         third.pos = facePriorityOffset;
         fourth.pos = triangleAlphaOffset;
         fifth.pos = triangleSkinOffset;

         for (int face = 0; face < this.triangleCount; face++) {
            int color = first.getUnsignedShort();
            this.triangleColors[face] = (short)color;
            if (renderTypeOpcode == 1) {
               this.triangleInfo[face] = second.getUnsignedByte();
            }

            if (renderPriorityOpcode == 255) {
               this.trianglePriorities[face] = third.getSignedByte();
            }

            if (triangleAlphaOpcode == 1) {
               this.triangleAlpha[face] = fourth.getSignedByte();
               if (this.triangleAlpha[face] < 0) {
                  this.triangleAlpha[face] = 256 + this.triangleAlpha[face];
               }
            }

            if (triangleSkinOpcode == 1) {
               this.triangleSkin[face] = fifth.getUnsignedByte();
            }
         }

         first.pos = indicesOffset;
         second.pos = triangleCompressTypeOffset;
         int a = 0;
         int b = 0;
         int c = 0;
         int offset = 0;

         for (int face = 0; face < this.triangleCount; face++) {
            int opcode = second.getUnsignedByte();
            if (opcode == 1) {
               a = first.getSignedSmart() + offset;
               offset = a;
               b = first.getSignedSmart() + offset;
               offset = b;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }

            if (opcode == 2) {
               b = c;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }

            if (opcode == 3) {
               a = c;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }

            if (opcode == 4) {
               int coordinate = a;
               a = b;
               b = coordinate;
               c = first.getSignedSmart() + offset;
               offset = c;
               this.faceIndicesA[face] = a;
               this.faceIndicesB[face] = b;
               this.faceIndicesC[face] = c;
            }
         }

         first.pos = textureOffset;

         for (int face = 0; face < this.texturedFaces; face++) {
            this.textureMap[face] = 0;
            this.textureVertexA[face] = (short)first.getUnsignedShort();
            this.textureVertexB[face] = (short)first.getUnsignedShort();
            this.textureVertexC[face] = (short)first.getUnsignedShort();
         }

         this.particleVertices = new int[this.vertexCount];
         if (hasParticles) {
            first.pos = data.length - 23 - particleCount * 4;

            for (int vertex = 0; vertex < particleCount; vertex++) {
               int index = first.getUnsignedShort();
               int definitionIndex = first.getUnsignedShort();
               this.particleVertices[index] = definitionIndex;
               System.out.println("Read particle: " + this.particleVertices[index] + " at " + index);
            }
         }

         System.out.println("Particles len = " + particleCount);
         if (this.triangleInfo == null) {
            this.triangleInfo = new int[this.triangleCount];
         }
      } catch (Exception $ex) {
         throw $ex;
      }
   }

   public void decodeOSRS(byte[] data) {
      System.out.println("Decoded length: " + data.length);
      Buffer first = new Buffer(data);
      Buffer second = new Buffer(data);
      Buffer third = new Buffer(data);
      Buffer fourth = new Buffer(data);
      Buffer fifth = new Buffer(data);
      first.pos = data.length - 18;
      this.vertexCount = first.getUnsignedShort();
      this.triangleCount = first.getUnsignedShort();
      this.texturedFaces = first.getUnsignedByte();
      int model_render_type_opcode = first.getUnsignedByte();
      int model_render_priority_opcode = first.getUnsignedByte();
      int model_alpha_opcode = first.getUnsignedByte();
      int model_muscle_opcode = first.getUnsignedByte();
      int model_bones_opcode = first.getUnsignedByte();
      int model_vertex_x = first.getUnsignedShort();
      int model_vertex_y = first.getUnsignedShort();
      int model_vertex_z = first.getUnsignedShort();
      int model_vertex_points = first.getUnsignedShort();
      int pos = 0;
      int vertex_flag_offset = pos;
      pos += this.vertexCount;
      int model_face_compress_type_offset = pos;
      pos += this.triangleCount;
      int model_face_pri_offset = pos;
      if (model_render_priority_opcode == 255) {
         pos += this.triangleCount;
      }

      int model_muscle_offset = pos;
      if (model_muscle_opcode == 1) {
         pos += this.triangleCount;
      }

      int model_render_type_offset = pos;
      if (model_render_type_opcode == 1) {
         pos += this.triangleCount;
      }

      int model_bones_offset = pos;
      if (model_bones_opcode == 1) {
         pos += this.vertexCount;
      }

      int model_alpha_offset = pos;
      if (model_alpha_opcode == 1) {
         pos += this.triangleCount;
      }

      int model_points_offset = pos;
      pos += model_vertex_points;
      int model_color_offset = pos;
      pos += this.triangleCount * 2;
      int model_simple_texture_offset = pos;
      pos += this.texturedFaces * 6;
      int model_vertex_x_offset = pos;
      pos += model_vertex_x;
      int model_vertex_y_offset = pos;
      pos += model_vertex_y;
      int model_vertex_z_offset = pos;
      pos += model_vertex_z;
      this.particle_vertices = new int[this.vertexCount];
      this.verticesXCoordinate = new int[this.vertexCount];
      this.verticesYCoordinate = new int[this.vertexCount];
      this.verticesZCoordinate = new int[this.vertexCount];
      this.faceIndicesA = new int[this.triangleCount];
      this.faceIndicesB = new int[this.triangleCount];
      this.faceIndicesC = new int[this.triangleCount];
      if (this.texturedFaces > 0) {
         this.textureMap = new short[this.texturedFaces];
         this.textureVertexA = new short[this.texturedFaces];
         this.textureVertexB = new short[this.texturedFaces];
         this.textureVertexC = new short[this.texturedFaces];
      }

      if (model_bones_opcode == 1) {
         this.vertexWeights = new int[this.vertexCount];
      }

      if (model_render_type_opcode == 1) {
         this.triangleInfo = new int[this.triangleCount];
         this.faceTexture = new short[this.triangleCount];
         this.faceMaterial = new short[this.triangleCount];
         this.faceTextureMasks = new byte[this.triangleCount];
      }

      if (model_render_priority_opcode == 255) {
         this.trianglePriorities = new byte[this.triangleCount];
      } else {
         this.modelPriority = (byte)model_render_priority_opcode;
      }

      if (model_alpha_opcode == 1) {
         this.triangleAlpha = new int[this.triangleCount];
      }

      if (model_muscle_opcode == 1) {
         this.triangleSkin = new int[this.triangleCount];
      }

      this.triangleColors = new short[this.triangleCount];
      first.pos = vertex_flag_offset;
      second.pos = model_vertex_x_offset;
      third.pos = model_vertex_y_offset;
      fourth.pos = model_vertex_z_offset;
      fifth.pos = model_bones_offset;
      int baseX = 0;
      int baseY = 0;
      int baseZ = 0;
      System.out.println("X buffer pos: " + second.pos);
      System.out.println("Y buffer pos: " + third.pos);
      System.out.println("Z buffer pos: " + fourth.pos);

      for (int point = 0; point < this.vertexCount; point++) {
         int position_mask = first.getUnsignedByte();
         int x = 0;
         if ((position_mask & 1) != 0) {
            x = second.getSignedSmart();
         }

         int y = 0;
         if ((position_mask & 2) != 0) {
            y = third.getSignedSmart();
         }

         int z = 0;
         if ((position_mask & 4) != 0) {
            z = fourth.getSignedSmart();
         }

         this.verticesXCoordinate[point] = baseX + x;
         this.verticesYCoordinate[point] = baseY + y;
         this.verticesZCoordinate[point] = baseZ + z;
         baseX = this.verticesXCoordinate[point];
         baseY = this.verticesYCoordinate[point];
         baseZ = this.verticesZCoordinate[point];
         if (model_bones_opcode == 1) {
            this.vertexWeights[point] = fifth.getUnsignedByte();
         }
      }

      first.pos = model_color_offset;
      second.pos = model_render_type_offset;
      third.pos = model_face_pri_offset;
      fourth.pos = model_alpha_offset;
      fifth.pos = model_muscle_offset;

      for (int face = 0; face < this.triangleCount; face++) {
         this.triangleColors[face] = (short)first.getUnsignedShort();
         if (model_render_type_opcode == 1) {
            int renderMask = second.getUnsignedByte();
            this.faceTextureMasks[face] = (byte)renderMask;
            if ((renderMask & 1) == 1) {
               this.triangleInfo[face] = 1;
            } else {
               this.triangleInfo[face] = 0;
            }

            if ((renderMask & 2) != 0) {
               this.faceTexture[face] = (byte)(renderMask >> 2);
               this.faceMaterial[face] = this.triangleColors[face];
               this.triangleColors[face] = 127;
            } else {
               this.faceTexture[face] = -1;
               this.faceMaterial[face] = -1;
            }
         }

         if (model_render_priority_opcode == 255) {
            this.trianglePriorities[face] = third.getSignedByte();
         }

         if (model_alpha_opcode == 1) {
            this.triangleAlpha[face] = fourth.getSignedByte();
            if (this.triangleAlpha[face] < 0) {
               this.triangleAlpha[face] = 256 + this.triangleAlpha[face];
            }
         }

         if (model_muscle_opcode == 1) {
            this.triangleSkin[face] = fifth.getUnsignedByte();
         }
      }

      first.pos = model_points_offset;
      second.pos = model_face_compress_type_offset;
      int a = 0;
      int b = 0;
      int c = 0;
      int offset = 0;

      for (int face = 0; face < this.triangleCount; face++) {
         int opcode = second.getUnsignedByte();
         if (opcode == 1) {
            a = first.getSignedSmart() + offset;
            offset = a;
            b = first.getSignedSmart() + offset;
            offset = b;
            c = first.getSignedSmart() + offset;
            offset = c;
            this.faceIndicesA[face] = a;
            this.faceIndicesB[face] = b;
            this.faceIndicesC[face] = c;
         }

         if (opcode == 2) {
            b = c;
            c = first.getSignedSmart() + offset;
            offset = c;
            this.faceIndicesA[face] = a;
            this.faceIndicesB[face] = b;
            this.faceIndicesC[face] = c;
         }

         if (opcode == 3) {
            a = c;
            c = first.getSignedSmart() + offset;
            offset = c;
            this.faceIndicesA[face] = a;
            this.faceIndicesB[face] = b;
            this.faceIndicesC[face] = c;
         }

         if (opcode == 4) {
            int coordinate = a;
            a = b;
            b = coordinate;
            c = first.getSignedSmart() + offset;
            offset = c;
            this.faceIndicesA[face] = a;
            this.faceIndicesB[face] = b;
            this.faceIndicesC[face] = c;
         }
      }

      first.pos = model_simple_texture_offset;

      for (int face = 0; face < this.texturedFaces; face++) {
         this.textureMap[face] = 0;
         this.textureVertexA[face] = (short)first.getUnsignedShort();
         this.textureVertexB[face] = (short)first.getUnsignedShort();
         this.textureVertexC[face] = (short)first.getUnsignedShort();
      }

      if (this.faceTexture != null) {
         for (int face = 0; face < this.triangleCount; face++) {
            int coordinate = this.faceTexture[face] & 255;
            if (coordinate != 255
               && (this.textureVertexA[coordinate] & '\uffff') == this.faceIndicesA[face]
               && (this.textureVertexB[coordinate] & '\uffff') == this.faceIndicesB[face]
               && (this.textureVertexC[coordinate] & '\uffff') == this.faceIndicesC[face]) {
               this.faceTexture[face] = -1;
            }
         }
      }
   }

   public static Model decode800(byte[] data, int id) {
      Model model = new Model();
      model.decode800Model(data, id);
      return model;
   }

   public void decode800Model(byte[] is, int id) {
      this.triangleCount = 0;
      this.modelPriority = 0;
      this.texturedFaces = 0;
      WrappedByteBuffer[] buffers = new WrappedByteBuffer[7];

      for (int i = 0; i < buffers.length; i++) {
         buffers[i] = new WrappedByteBuffer(is);
      }

      int identifier = buffers[0].getUnsignedByte();
      if (identifier != -1) {
         System.out.println("Invalid model identifier: " + identifier);
      } else {
         this.version = buffers[0].getUnsignedByte();
         this.scaling = this.version > 13;
         buffers[0].setPosition(is.length - 26);
         this.vertexCount = buffers[0].getUnsignedShort();
         this.triangleCount = buffers[0].getUnsignedShort();
         this.texturedFaces = buffers[0].getUnsignedShort();
         int footerFlags = buffers[0].getUnsignedByte();
         boolean hasFillAttributes = (footerFlags & 1) == 1;
         boolean hasParticleEffects = (footerFlags & 2) == 2;
         boolean hasBillboards = (footerFlags & 4) == 4;
         boolean hasLargeanIntArray1655 = (footerFlags & 16) == 16;
         boolean hasLargeTriangleSkins = (footerFlags & 32) == 32;
         boolean hasLargeBillboardGroups = (footerFlags & 64) == 64;
         boolean hasUVCoordinates = (footerFlags & 128) == 128;
         int priority = buffers[0].getUnsignedByte();
         int hasAlpha = buffers[0].getUnsignedByte();
         int hasTriangleSkins = buffers[0].getUnsignedByte();
         int hasFaceTextures = buffers[0].getUnsignedByte();
         int hasanIntArray1655 = buffers[0].getUnsignedByte();
         int modelverticesXCoordinate = buffers[0].getUnsignedShort();
         int modelverticesYCoordinate = buffers[0].getUnsignedShort();
         int modelverticesZCoordinate = buffers[0].getUnsignedShort();
         int modelVertexPoint = buffers[0].getUnsignedShort();
         int modelTextureCoords = buffers[0].getUnsignedShort();
         int vertices = buffers[0].getUnsignedShort();
         int triangles = buffers[0].getUnsignedShort();
         if (!hasLargeanIntArray1655) {
            if (hasanIntArray1655 == 1) {
               vertices = this.vertexCount;
            } else {
               vertices = 0;
            }
         }

         if (!hasLargeTriangleSkins) {
            if (hasTriangleSkins == 1) {
               triangles = this.triangleCount;
            } else {
               triangles = 0;
            }
         }

         int simpleTextureFaceCount = 0;
         int complexTextureFaceCount = 0;
         int cubeTextureFaceCount = 0;
         if (this.texturedFaces > 0) {
            this.texture_render_type = new byte[this.texturedFaces];
            buffers[0].setPosition(3);

            for (int tri = 0; tri < this.texturedFaces; tri++) {
               byte texFaceType = this.texture_render_type[tri] = buffers[0].getByte();
               if (texFaceType == 0) {
                  simpleTextureFaceCount++;
               }

               if (texFaceType >= 1 && texFaceType <= 3) {
                  complexTextureFaceCount++;
               }

               if (texFaceType == 2) {
                  cubeTextureFaceCount++;
               }
            }
         }

         int vertexFlagsPos;
         int pos = vertexFlagsPos = 3 + this.texturedFaces;
         int renderTypePos;
         pos = renderTypePos = pos + this.vertexCount;
         if (hasFillAttributes) {
            pos += this.triangleCount;
         }

         int depthTriTypeOffset = pos;
         int priorityPos;
         pos = priorityPos = pos + this.triangleCount;
         if (priority == 255) {
            pos += this.triangleCount;
         }

         int triangleSkinPos = pos;
         int anIntArray1655Pos;
         pos = anIntArray1655Pos = pos + triangles;
         int alphaPos;
         pos = alphaPos = pos + vertices;
         if (hasAlpha == 1) {
            pos += this.triangleCount;
         }

         int depthTriViewspaceOffset = pos;
         int texturePos;
         pos = texturePos = pos + modelVertexPoint;
         if (hasFaceTextures == 1) {
            pos += this.triangleCount * 2;
         }

         int textureCoordPos = pos;
         int colorPos;
         pos = colorPos = pos + modelTextureCoords;
         int vertexXOffsetPos;
         pos = vertexXOffsetPos = pos + this.triangleCount * 2;
         int vertexYOffsetPos;
         pos = vertexYOffsetPos = pos + modelverticesXCoordinate;
         int vertexZOffsetPos;
         pos = vertexZOffsetPos = pos + modelverticesYCoordinate;
         int texturedTriangleType0Offset;
         pos = texturedTriangleType0Offset = pos + modelverticesZCoordinate;
         int texturedTriangleOffset;
         pos = texturedTriangleOffset = pos + simpleTextureFaceCount * 6;
         pos += complexTextureFaceCount * 6;
         int particleVersion = 6;
         if (this.version == 14) {
            particleVersion = 7;
         } else if (this.version >= 15) {
            particleVersion = 9;
         }

         int particleDirectionOffset = pos;
         int particleXLifespanOffset;
         pos = particleXLifespanOffset = pos + complexTextureFaceCount * particleVersion;
         int particleYLifespanOffset;
         pos = particleYLifespanOffset = pos + complexTextureFaceCount;
         int particleZLifespanAndTextureColorOffset;
         pos = particleZLifespanAndTextureColorOffset = pos + complexTextureFaceCount;
         int particlesOffset = pos + complexTextureFaceCount + cubeTextureFaceCount * 2;
         int uvFaceIndexOffset = is.length;
         int vertexUVOffset = is.length;
         int texCoordUPos = is.length;
         int texCoordVPos = is.length;
         if (hasUVCoordinates) {
            WrappedByteBuffer uvBuffer = new WrappedByteBuffer(is);
            uvBuffer.setPosition(is.length - 26);
            uvBuffer.setPosition(uvBuffer.getPosition() - is[uvBuffer.getPosition() - 1]);
            this.numUVCoords = uvBuffer.getUnsignedShort();
            int extrasDataSize = uvBuffer.getUnsignedShort();
            int uvIndexDataSize = uvBuffer.getUnsignedShort();
            uvFaceIndexOffset = particlesOffset + extrasDataSize;
            vertexUVOffset = uvFaceIndexOffset + uvIndexDataSize;
            texCoordUPos = vertexUVOffset + this.vertexCount;
            texCoordVPos = texCoordUPos + this.numUVCoords * 2;
         }

         this.verticesXCoordinate = new int[this.vertexCount];
         this.verticesYCoordinate = new int[this.vertexCount];
         this.verticesZCoordinate = new int[this.vertexCount];
         this.faceIndicesA = new int[this.triangleCount];
         this.faceIndicesB = new int[this.triangleCount];
         this.faceIndicesC = new int[this.triangleCount];
         if (hasanIntArray1655 == 1) {
            this.vertexWeights = new int[this.vertexCount];
         }

         if (hasFillAttributes) {
            this.triangleInfo = new int[this.triangleCount];
         }

         if (priority == 255) {
            this.trianglePriorities = new byte[this.triangleCount];
         } else {
            this.modelPriority = (byte)priority;
         }

         if (hasAlpha == 1) {
            this.triangleAlpha = new int[this.triangleCount];
         }

         if (hasTriangleSkins == 1) {
            this.triangleSkin = new int[this.triangleCount];
         }

         if (hasFaceTextures == 1) {
            this.faceTexture = new short[this.triangleCount];
         }

         if (hasFaceTextures == 1 && (this.texturedFaces > 0 || this.numUVCoords > 0)) {
            this.textureMap = new short[this.triangleCount];
         }

         this.triangleColors = new short[this.triangleCount];
         if (this.texturedFaces > 0) {
            this.textureVertexA = new short[this.texturedFaces];
            this.textureVertexB = new short[this.texturedFaces];
            this.textureVertexC = new short[this.texturedFaces];
            if (complexTextureFaceCount > 0) {
            }

            if (cubeTextureFaceCount > 0) {
            }
         }

         buffers[0].setPosition(vertexFlagsPos);
         buffers[1].setPosition(vertexXOffsetPos);
         buffers[2].setPosition(vertexYOffsetPos);
         buffers[3].setPosition(vertexZOffsetPos);
         buffers[4].setPosition(anIntArray1655Pos);
         int vX = 0;
         int vY = 0;
         int vZ = 0;

         for (int point = 0; point < this.vertexCount; point++) {
            int vertexFlags = buffers[0].getUnsignedByte();
            int vertexXOffset = 0;
            if ((vertexFlags & 1) != 0) {
               vertexXOffset = buffers[1].getSmart1();
            }

            int vertexYOffset = 0;
            if ((vertexFlags & 2) != 0) {
               vertexYOffset = buffers[2].getSmart1();
            }

            int vertexZOffset = 0;
            if ((vertexFlags & 4) != 0) {
               vertexZOffset = buffers[3].getSmart1();
            }

            this.verticesXCoordinate[point] = vX + vertexXOffset;
            this.verticesYCoordinate[point] = vY + vertexYOffset;
            this.verticesZCoordinate[point] = vZ + vertexZOffset;
            vX = this.verticesXCoordinate[point];
            vY = this.verticesYCoordinate[point];
            vZ = this.verticesZCoordinate[point];
            if (hasanIntArray1655 == 1) {
               if (hasLargeanIntArray1655) {
                  this.vertexWeights[point] = buffers[4].getSmartShortMinusOne();
               } else {
                  this.vertexWeights[point] = buffers[4].getUnsignedByte();
                  if (this.vertexWeights[point] == 255) {
                     this.vertexWeights[point] = -1;
                  }
               }
            }
         }

         if (this.numUVCoords > 0) {
            buffers[0].setPosition(vertexUVOffset);
            buffers[1].setPosition(texCoordUPos);
            buffers[2].setPosition(texCoordVPos);
            int coord = 0;
            int size = 0;

            while (coord < this.vertexCount) {
               size += buffers[0].getUnsignedByte();
               coord++;
            }

            for (int var87 = 0; var87 < this.numUVCoords; var87++) {
               buffers[1].getShort();
               buffers[2].getShort();
            }
         }

         buffers[0].setPosition(colorPos);
         buffers[1].setPosition(renderTypePos);
         buffers[2].setPosition(priorityPos);
         buffers[3].setPosition(alphaPos);
         buffers[4].setPosition(triangleSkinPos);
         buffers[5].setPosition(texturePos);
         buffers[6].setPosition(textureCoordPos);

         for (int tri2 = 0; tri2 < this.triangleCount; tri2++) {
            this.triangleColors[tri2] = (short)buffers[0].getUnsignedShort();
            if (hasFillAttributes) {
               this.triangleInfo[tri2] = buffers[1].getUnsignedByte();
            }

            if (priority == 255) {
               this.trianglePriorities[tri2] = buffers[2].getByte();
            }

            if (hasAlpha == 1) {
               this.triangleAlpha[tri2] = buffers[3].getUnsignedByte();
            }

            if (hasTriangleSkins == 1) {
               if (hasLargeTriangleSkins) {
                  this.triangleSkin[tri2] = buffers[4].getSmartShortMinusOne();
               } else {
                  this.triangleSkin[tri2] = buffers[4].getUnsignedByte();
                  if (this.triangleSkin[tri2] == 255) {
                     this.triangleSkin[tri2] = -1;
                  }
               }
            }

            if (hasFaceTextures == 1) {
               this.faceTexture[tri2] = (short)buffers[5].getShort();
            }

            if (this.textureMap != null) {
               if (this.faceTexture[tri2] != -1) {
                  if (this.version >= 16) {
                     this.textureMap[tri2] = (byte)(buffers[6].getSmartShort() - 1);
                  } else {
                     this.textureMap[tri2] = (byte)(buffers[6].getUnsignedByte() - 1);
                  }
               } else {
                  this.textureMap[tri2] = -1;
               }
            }
         }

         this.maxDepth = -1;
         buffers[0].setPosition(depthTriViewspaceOffset);
         buffers[1].setPosition(depthTriTypeOffset);
         buffers[2].setPosition(uvFaceIndexOffset);
         this.calculateMaxDepth(buffers[0], buffers[1], buffers[2]);
         buffers[0].setPosition(texturedTriangleType0Offset);
         buffers[1].setPosition(texturedTriangleOffset);
         buffers[2].setPosition(particleDirectionOffset);
         buffers[3].setPosition(particleXLifespanOffset);
         buffers[4].setPosition(particleYLifespanOffset);
         buffers[5].setPosition(particleZLifespanAndTextureColorOffset);
         this.decodeTexturedTriangles(buffers[0], buffers[1], buffers[2], buffers[3], buffers[4], buffers[5]);
         buffers[0].setPosition(particlesOffset);
         if (hasParticleEffects) {
            int emitterCount = buffers[0].getUnsignedByte();
            if (emitterCount > 0) {
               this.emitters = new EmissiveTriangle[emitterCount];

               for (int index = 0; index < emitterCount; index++) {
                  int type = buffers[0].getUnsignedShort();
                  int face = buffers[0].getUnsignedShort();
                  byte particlePriority;
                  if (priority == 255) {
                     particlePriority = this.trianglePriorities[10];
                  } else {
                     particlePriority = (byte)priority;
                  }

                  this.emitters[index] = new EmissiveTriangle(type, this.faceIndicesA[face], this.faceIndicesB[face], this.faceIndicesC[face], particlePriority);
               }
            }

            int effectorCount = buffers[0].getUnsignedByte();
            if (effectorCount > 0) {
               for (int k = 0; k < effectorCount; k++) {
                  int type1 = buffers[0].getUnsignedShort();
                  int var102 = buffers[0].getUnsignedShort();
               }
            }
         }

         if (hasBillboards) {
            int billboardCount = buffers[0].getUnsignedByte();
            if (billboardCount > 0) {
               for (int j = 0; j < billboardCount; j++) {
                  int type = buffers[0].getUnsignedShort();
                  int face = buffers[0].getUnsignedShort();
                  if (hasLargeBillboardGroups) {
                     int group = buffers[0].getSmartShortMinusOne();
                  } else {
                     int group = buffers[0].getUnsignedByte();
                     if (group == 255) {
                        int var105 = -1;
                     }
                  }

                  byte var63 = buffers[0].getByte();
               }
            }
         }
      }

      if (this.modelPriority != 255) {
         if (this.trianglePriorities == null) {
            this.trianglePriorities = new byte[this.triangleCount];
         }

         for (int index = 0; index < this.triangleCount; index++) {
            this.trianglePriorities[index] = this.modelPriority;
         }
      }
   }

   void calculateMaxDepth(WrappedByteBuffer class475_sub17, WrappedByteBuffer class475_sub17_288_, WrappedByteBuffer class475_sub17_289_) {
      int i = 0;
      int i_290_ = 0;
      int i_291_ = 0;
      int i_292_ = 0;

      for (int i_293_ = 0; i_293_ < this.triangleCount; i_293_++) {
         int i_294_ = class475_sub17_288_.getUnsignedByte();
         int i_295_ = i_294_ & 7;
         if (i_295_ == 1) {
            int var12;
            i = var12 = this.faceIndicesA[i_293_] = class475_sub17.getSmart1() + i_292_;
            int var13;
            i_290_ = var13 = this.faceIndicesB[i_293_] = class475_sub17.getSmart1() + var12;
            i_291_ = i_292_ = this.faceIndicesC[i_293_] = class475_sub17.getSmart1() + var13;
            if (i > this.maxDepth) {
               this.maxDepth = i;
            }

            if (i_290_ > this.maxDepth) {
               this.maxDepth = i_290_;
            }

            if (i_291_ > this.maxDepth) {
               this.maxDepth = i_291_;
            }
         }

         if (i_295_ == 2) {
            i_290_ = i_291_;
            i_291_ = i_292_ += class475_sub17.getSmart1();
            this.faceIndicesA[i_293_] = i;
            this.faceIndicesB[i_293_] = i_290_;
            if ((this.faceIndicesC[i_293_] = i_291_) > this.maxDepth) {
               this.maxDepth = i_291_;
            }
         }

         if (i_295_ == 3) {
            i = i_291_;
            i_291_ = i_292_ += class475_sub17.getSmart1();
            this.faceIndicesA[i_293_] = i;
            this.faceIndicesB[i_293_] = i_290_;
            if ((this.faceIndicesC[i_293_] = i_291_) > this.maxDepth) {
               this.maxDepth = i_291_;
            }
         }

         if (i_295_ == 4) {
            int i_296_ = i;
            i = i_290_;
            i_290_ = i_296_;
            i_291_ = i_292_ += class475_sub17.getSmart1();
            this.faceIndicesA[i_293_] = i;
            this.faceIndicesB[i_293_] = i_290_;
            this.faceIndicesC[i_293_] = i_291_;
         }

         if (this.numUVCoords > 0 && (i_294_ & 8) != 0) {
            class475_sub17_289_.getUnsignedByte();
            class475_sub17_289_.getUnsignedByte();
            class475_sub17_289_.getUnsignedByte();
         }
      }
   }

   void decodeTexturedTriangles(
      WrappedByteBuffer class475_sub17,
      WrappedByteBuffer class475_sub17_142_,
      WrappedByteBuffer class475_sub17_143_,
      WrappedByteBuffer class475_sub17_144_,
      WrappedByteBuffer class475_sub17_145_,
      WrappedByteBuffer class475_sub17_146_
   ) {
      for (int i = 0; i < this.texturedFaces; i++) {
         int i_147_ = this.texture_render_type[i] & 255;
         if (i_147_ == 0) {
            class475_sub17.getUnsignedShort();
            class475_sub17.getUnsignedShort();
            class475_sub17.getUnsignedShort();
         }

         if (i_147_ == 1) {
            class475_sub17_142_.getUnsignedShort();
            class475_sub17_142_.getUnsignedShort();
            class475_sub17_142_.getUnsignedShort();
            if (this.version < 15) {
               class475_sub17_143_.getUnsignedShort();
               if (this.version < 14) {
                  class475_sub17_143_.getUnsignedShort();
               } else {
                  class475_sub17_143_.getMedium();
               }

               class475_sub17_143_.getUnsignedShort();
            } else {
               class475_sub17_143_.getMedium();
               class475_sub17_143_.getMedium();
               class475_sub17_143_.getMedium();
            }

            class475_sub17_144_.getByte();
            class475_sub17_145_.getByte();
            class475_sub17_146_.getByte();
         }

         if (i_147_ == 2) {
            class475_sub17_142_.getUnsignedShort();
            class475_sub17_142_.getUnsignedShort();
            class475_sub17_142_.getUnsignedShort();
            if (this.version < 15) {
               class475_sub17_143_.getUnsignedShort();
               if (this.version < 14) {
                  class475_sub17_143_.getUnsignedShort();
               } else {
                  class475_sub17_143_.getMedium();
               }

               class475_sub17_143_.getUnsignedShort();
            } else {
               class475_sub17_143_.getMedium();
               class475_sub17_143_.getMedium();
               class475_sub17_143_.getMedium();
            }

            class475_sub17_144_.getByte();
            class475_sub17_145_.getByte();
            class475_sub17_146_.getByte();
            class475_sub17_146_.getByte();
            class475_sub17_146_.getByte();
         }

         if (i_147_ == 3) {
            class475_sub17_142_.getUnsignedShort();
            class475_sub17_142_.getUnsignedShort();
            class475_sub17_142_.getUnsignedShort();
            if (this.version < 15) {
               class475_sub17_143_.getUnsignedShort();
               if (this.version < 14) {
                  class475_sub17_143_.getUnsignedShort();
               } else {
                  class475_sub17_143_.getMedium();
               }

               class475_sub17_143_.getUnsignedShort();
            } else {
               class475_sub17_143_.getMedium();
               class475_sub17_143_.getMedium();
               class475_sub17_143_.getMedium();
            }

            class475_sub17_144_.getByte();
            class475_sub17_145_.getByte();
            class475_sub17_146_.getByte();
         }
      }
   }

   public int getModelId() {
      return this.modelId;
   }

   public void decodeNew(byte[] data, int id) {
      System.out.println("Decoded new " + id + " | " + data.length);
      this.oldModel = false;
      this.modelId = id;
      Buffer first = new Buffer(data);
      Buffer second = new Buffer(data);
      Buffer third = new Buffer(data);
      Buffer fourth = new Buffer(data);
      Buffer fifth = new Buffer(data);
      Buffer sixth = new Buffer(data);
      Buffer seventh = new Buffer(data);
      first.pos = data.length - 23;
      this.vertexCount = first.getUnsignedShort();
      this.triangleCount = first.getUnsignedShort();
      this.texturedFaces = first.getUnsignedByte();
      System.out.println("Vertices: " + this.vertexCount);
      System.out.println("Triangle count: " + this.triangleCount);
      System.out.println("Textured faces: " + this.texturedFaces);
      this.header_data = data;
      this.header_vertices = this.vertexCount;
      this.header_faces = this.triangleCount;
      this.header_texture_faces = this.texturedFaces;
      int flag = first.getUnsignedByte();
      boolean hasFaceTypes = (flag & 1) == 1;
      boolean hasParticleEffects = (flag & 2) == 2;
      boolean hasBillboards = (flag & 4) == 4;
      boolean hasVersion = (flag & 8) == 8;
      if (hasVersion) {
         first.pos -= 7;
         this.version = first.getUnsignedByte();
         first.pos += 6;
         System.out.println("Version = " + this.version);
      }

      int model_priority_opcode = first.getUnsignedByte();
      int model_alpha_opcode = first.getUnsignedByte();
      int model_muscle_opcode = first.getUnsignedByte();
      int model_texture_opcode = first.getUnsignedByte();
      int model_bones_opcode = first.getUnsignedByte();
      System.out.println("---------------> data here");
      System.out
         .printf(
            "%d, %d, %d, %b, %b, %b, %b, %b\n",
            this.vertexCount,
            this.triangleCount,
            this.texturedFaces,
            flag == 1,
            model_priority_opcode == 1,
            model_alpha_opcode == 1,
            model_muscle_opcode == 1,
            model_bones_opcode == 1
         );
      int model_vertex_x = first.getUnsignedShort();
      int model_vertex_y = first.getUnsignedShort();
      int model_vertex_z = first.getUnsignedShort();
      int model_vertex_points = first.getUnsignedShort();
      System.out
         .println(
            "new model = "
               + this.vertexCount
               + ", "
               + this.triangleCount
               + ", "
               + this.texturedFaces
               + ", "
               + flag
               + ", "
               + model_priority_opcode
               + ", "
               + model_alpha_opcode
               + ", "
               + model_muscle_opcode
               + ", "
               + model_bones_opcode
               + ", "
               + model_vertex_x
               + ", "
               + model_vertex_y
               + ", "
               + model_vertex_z
               + ", "
               + model_vertex_points
         );
      int model_texture_indices = first.getUnsignedShort();
      int texture_id_simple = 0;
      int texture_id_complex = 0;
      int texture_id_cube = 0;
      System.out.println("Tex faces: " + this.texturedFaces);
      if (this.texturedFaces > 0) {
         this.textureMap = new short[this.texturedFaces];
         first.pos = 0;

         for (int face = 0; face < this.texturedFaces; face++) {
            short opcode = this.textureMap[face] = first.getSignedByte();
            if (opcode == 0) {
               texture_id_simple++;
            }

            if (opcode >= 1 && opcode <= 3) {
               texture_id_complex++;
            }

            if (opcode == 2) {
               texture_id_cube++;
            }
         }
      }

      int pos = this.texturedFaces;
      int model_vertex_offset = pos;
      pos += this.vertexCount;
      int model_render_type_offset = pos;
      if (flag == 1) {
         pos += this.triangleCount;
      }

      int model_face_offset = pos;
      pos += this.triangleCount;
      int model_face_priorities_offset = pos;
      if (model_priority_opcode == 255) {
         pos += this.triangleCount;
      }

      int model_muscle_offset = pos;
      if (model_muscle_opcode == 1) {
         pos += this.triangleCount;
      }

      int model_bones_offset = pos;
      if (model_bones_opcode == 1) {
         pos += this.vertexCount;
      }

      int model_alpha_offset = pos;
      if (model_alpha_opcode == 1) {
         pos += this.triangleCount;
      }

      int model_points_offset = pos;
      pos += model_vertex_points;
      int model_texture_id = pos;
      if (model_texture_opcode == 1) {
         pos += this.triangleCount * 2;
      }

      int model_texture_coordinate_offset = pos;
      pos += model_texture_indices;
      int model_color_offset = pos;
      pos += this.triangleCount * 2;
      int model_vertex_x_offset = pos;
      pos += model_vertex_x;
      int model_vertex_y_offset = pos;
      pos += model_vertex_y;
      int model_vertex_z_offset = pos;
      pos += model_vertex_z;
      int model_simple_texture_offset = pos;
      pos += texture_id_simple * 6;
      int model_complex_texture_offset = pos;
      pos += texture_id_complex * 6;
      int model_texture_scale_offset = pos;
      pos += texture_id_complex * 6;
      int model_texture_rotation_offset = pos;
      pos += texture_id_complex * 2;
      int model_texture_direction_offset = pos;
      pos += texture_id_complex;
      int model_texture_translate_offset = pos;
      pos += texture_id_complex * 2 + texture_id_cube * 2;
      this.particle_vertices = new int[this.vertexCount];
      this.verticesXCoordinate = new int[this.vertexCount];
      this.verticesYCoordinate = new int[this.vertexCount];
      this.verticesZCoordinate = new int[this.vertexCount];
      this.faceIndicesA = new int[this.triangleCount];
      this.faceIndicesB = new int[this.triangleCount];
      this.faceIndicesC = new int[this.triangleCount];
      if (model_bones_opcode == 1) {
         this.vertexWeights = new int[this.vertexCount];
      }

      if (flag == 1) {
         this.triangleInfo = new int[this.triangleCount];
      }

      if (model_priority_opcode == 255) {
         this.trianglePriorities = new byte[this.triangleCount];
      } else {
         this.modelPriority = (byte)model_priority_opcode;
      }

      if (model_alpha_opcode == 1) {
         this.triangleAlpha = new int[this.triangleCount];
      }

      if (model_muscle_opcode == 1) {
         this.triangleSkin = new int[this.triangleCount];
      }

      if (model_texture_opcode == 1) {
         this.faceMaterial = new short[this.triangleCount];
      }

      if (model_texture_opcode == 1 && this.texturedFaces > 0) {
         this.faceTexture = new short[this.triangleCount];
      }

      this.triangleColors = new short[this.triangleCount];
      if (this.texturedFaces > 0) {
         this.textureVertexA = new short[this.texturedFaces];
         this.textureVertexB = new short[this.texturedFaces];
         this.textureVertexC = new short[this.texturedFaces];
      }

      first.pos = model_vertex_offset;
      second.pos = model_vertex_x_offset;
      third.pos = model_vertex_y_offset;
      fourth.pos = model_vertex_z_offset;
      fifth.pos = model_bones_offset;
      int start_x = 0;
      int start_y = 0;
      int start_z = 0;

      for (int point = 0; point < this.vertexCount; point++) {
         int position_mask = first.getUnsignedByte();
         int x = 0;
         if ((position_mask & 1) != 0) {
            x = second.getSignedSmart();
         }

         int y = 0;
         if ((position_mask & 2) != 0) {
            y = third.getSignedSmart();
         }

         int z = 0;
         if ((position_mask & 4) != 0) {
            z = fourth.getSignedSmart();
         }

         this.verticesXCoordinate[point] = start_x + x;
         this.verticesYCoordinate[point] = start_y + y;
         this.verticesZCoordinate[point] = start_z + z;
         start_x = this.verticesXCoordinate[point];
         start_y = this.verticesYCoordinate[point];
         start_z = this.verticesZCoordinate[point];
         if (this.vertexWeights != null) {
            this.vertexWeights[point] = fifth.getUnsignedByte();
         }
      }

      first.pos = model_color_offset;
      second.pos = model_render_type_offset;
      third.pos = model_face_priorities_offset;
      fourth.pos = model_alpha_offset;
      fifth.pos = model_muscle_offset;
      sixth.pos = model_texture_id;
      seventh.pos = model_texture_coordinate_offset;

      for (int face = 0; face < this.triangleCount; face++) {
         this.triangleColors[face] = (short)(first.getUnsignedShort() & 65535);
         if (flag == 1) {
            this.triangleInfo[face] = second.getSignedByte();
         }

         if (model_priority_opcode == 255) {
            this.trianglePriorities[face] = third.getSignedByte();
         }

         if (model_alpha_opcode == 1) {
            this.triangleAlpha[face] = fourth.getSignedByte();
            if (this.triangleAlpha[face] < 0) {
               this.triangleAlpha[face] = 256 + this.triangleAlpha[face];
            }
         }

         if (model_muscle_opcode == 1) {
            this.triangleSkin[face] = fifth.getUnsignedByte();
         }

         if (model_texture_opcode == 1) {
            this.faceMaterial[face] = (short)(sixth.getUnsignedShort() - 1);
            if (this.faceMaterial[face] >= 0
               && this.triangleInfo != null
               && this.triangleInfo[face] < 2
               && this.triangleColors[face] != 127
               && this.triangleColors[face] != -27075
               && this.triangleColors[face] != 8128
               && this.triangleColors[face] != 7510) {
               this.faceMaterial[face] = -1;
            }

            if (this.faceMaterial[face] != -1 && this.faceMaterial[face] >= 0 && this.faceMaterial[face] <= 85) {
               this.triangleColors[face] = 127;
            }
         }

         if (this.faceTexture != null && this.faceMaterial[face] != -1) {
            this.faceTexture[face] = (byte)(seventh.getUnsignedByte() - 1);
         }
      }

      first.pos = model_points_offset;
      second.pos = model_face_offset;
      int a = 0;
      int b = 0;
      int c = 0;
      int last_coordinate = 0;

      for (int var60 = 0; var60 < this.triangleCount; var60++) {
         int opcode = second.getUnsignedByte();
         if (opcode == 1) {
            a = first.getSignedSmart() + last_coordinate;
            last_coordinate = a;
            b = first.getSignedSmart() + last_coordinate;
            last_coordinate = b;
            c = first.getSignedSmart() + last_coordinate;
            last_coordinate = c;
            this.faceIndicesA[var60] = a;
            this.faceIndicesB[var60] = b;
            this.faceIndicesC[var60] = c;
         }

         if (opcode == 2) {
            b = c;
            c = first.getSignedSmart() + last_coordinate;
            last_coordinate = c;
            this.faceIndicesA[var60] = a;
            this.faceIndicesB[var60] = b;
            this.faceIndicesC[var60] = c;
         }

         if (opcode == 3) {
            a = c;
            c = first.getSignedSmart() + last_coordinate;
            last_coordinate = c;
            this.faceIndicesA[var60] = a;
            this.faceIndicesB[var60] = b;
            this.faceIndicesC[var60] = c;
         }

         if (opcode == 4) {
            int l14 = a;
            a = b;
            b = l14;
            c = first.getSignedSmart() + last_coordinate;
            last_coordinate = c;
            this.faceIndicesA[var60] = a;
            this.faceIndicesB[var60] = b;
            this.faceIndicesC[var60] = c;
         }
      }

      first.pos = model_simple_texture_offset;
      second.pos = model_complex_texture_offset;
      third.pos = model_texture_scale_offset;
      fourth.pos = model_texture_rotation_offset;
      fifth.pos = model_texture_direction_offset;
      sixth.pos = model_texture_translate_offset;

      for (int var61 = 0; var61 < this.texturedFaces; var61++) {
         int opcode = this.textureMap[var61] & 255;
         if (opcode == 0) {
            this.textureVertexA[var61] = (short)first.getUnsignedShort();
            this.textureVertexB[var61] = (short)first.getUnsignedShort();
            this.textureVertexC[var61] = (short)first.getUnsignedShort();
         }

         if (opcode == 1) {
            this.textureVertexA[var61] = (short)second.getUnsignedShort();
            this.textureVertexB[var61] = (short)second.getUnsignedShort();
            this.textureVertexC[var61] = (short)second.getUnsignedShort();
         }

         if (opcode == 2) {
            this.textureVertexA[var61] = (short)second.getUnsignedShort();
            this.textureVertexB[var61] = (short)second.getUnsignedShort();
            this.textureVertexC[var61] = (short)second.getUnsignedShort();
         }

         if (opcode == 3) {
            this.textureVertexA[var61] = (short)second.getUnsignedShort();
            this.textureVertexB[var61] = (short)second.getUnsignedShort();
            this.textureVertexC[var61] = (short)second.getUnsignedShort();
         }
      }

      System.out.println(Arrays.toString(this.verticesXCoordinate));
      System.out.println(Arrays.toString(this.verticesYCoordinate));
      System.out.println(Arrays.toString(this.verticesZCoordinate));
      System.out.println(Arrays.toString(this.faceIndicesA));
      System.out.println(Arrays.toString(this.faceIndicesB));
      System.out.println(Arrays.toString(this.faceIndicesC));
      this.convertTexturesToOldFormat();
   }

   public MeshView[] generateMeshArray() {
      int numFaces = this.triangleCount;
      int[] faceTypes = this.triangleInfo;
      int[] faceIndicesA = this.faceIndicesA;
      int[] faceIndicesB = this.faceIndicesB;
      int[] faceIndicesC = this.faceIndicesC;
      int[] verticesX = this.verticesXCoordinate;
      int[] verticesY = this.verticesYCoordinate;
      int[] verticesZ = this.verticesZCoordinate;
      boolean hasFaceTypes = faceTypes != null;
      MeshView[] generatedMeshView = new MeshView[numFaces];
      int i = 0;

      while (i < numFaces) {
         int faceType = hasFaceTypes ? faceTypes[i] & 3 : 0;
         switch (faceType) {
            case 0:
            case 1:
               int faceA = faceIndicesA[i];
               int faceB = faceIndicesB[i];
               int faceC = faceIndicesC[i];
               TriangleMesh mesh = new TriangleMesh();
               float[] vertices = new float[]{
                  verticesX[faceA],
                  verticesY[faceA],
                  verticesZ[faceB],
                  verticesX[faceB],
                  verticesY[faceB],
                  verticesZ[faceC],
                  verticesX[faceC],
                  verticesY[faceC],
                  verticesZ[faceC]
               };
               mesh.getPoints().addAll(vertices);
               mesh.getFaces().addAll(new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8});
               System.out.println(mesh.getFaces().size() + " | " + mesh.getFaceElementSize());
               int color = this.hsbToRGB(this.triangleColors[i]);
               MeshView view = new MeshView(mesh);
               System.out.println("Tex faces: " + this.texturedFaces + " | " + Arrays.toString(this.textureMap) + " | " + Arrays.toString(this.faceTexture));
               generatedMeshView[i] = view;
               i++;
               break;
            default:
               throw new IllegalStateException("Unknown face type=" + faceType);
         }
      }

      return generatedMeshView;
   }

   public int hsbToRGB(int hsb) {
      float h = hsb >> 10 & 63;
      float s = hsb >> 7 & 7;
      float b = hsb & 127;
      return java.awt.Color.HSBtoRGB(h / 63.0F, s / 7.0F, b / 127.0F);
   }

   public void applyGroups() {
      if (this.vertexWeights != null) {
         int[] weightCount = new int[256];
         int topWeight = 0;

         for (int v = 0; v < this.vertexCount; v++) {
            int weight = this.vertexWeights[v];
            weightCount[weight]++;
            if (weight > topWeight) {
               topWeight = weight;
            }
         }

         this.labelVertices = new int[topWeight + 1][];

         for (int l = 0; l <= topWeight; l++) {
            this.labelVertices[l] = new int[weightCount[l]];
            weightCount[l] = 0;
         }

         int v = 0;

         while (v < this.vertexCount) {
            int weight = this.vertexWeights[v];
            this.labelVertices[weight][weightCount[weight]++] = v++;
         }
      }
   }

   static {
      weightMap.put(0, 10);
      weightMap.put(2, 20);
      weightMap.put(3, 30);
      weightMap.put(4, 40);
      weightMap.put(5, 50);
      weightMap.put(6, 60);
      weightMap.put(7, 70);
      weightMap.put(8, 80);
      weightMap.put(9, 90);
      weightMap.put(10, 95);
      weightMap.put(11, 100);
      weightMap.put(12, 105);
   }
}
