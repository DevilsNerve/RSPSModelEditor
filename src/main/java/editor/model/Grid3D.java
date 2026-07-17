package editor.model;

import editor.polygonalmesh.PolygonMesh;
import editor.polygonalmesh.PolygonMeshView;
import editor.user.UserPreferences;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.DrawMode;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

public class Grid3D {
   public Group create(float size, float delta) {
      if (delta < 0.01F) {
         delta = 0.01F;
      }

      PolygonMesh plane2 = this.createQuadrilateralMesh(size, size, (int)(size / delta), (int)(size / delta));
      PolygonMeshView meshViewXZ2 = new PolygonMeshView(plane2);
      meshViewXZ2.setDrawMode(DrawMode.LINE);
      meshViewXZ2.setCullFace(CullFace.NONE);
      PhongMaterial mat = new PhongMaterial();
      mat.diffuseColorProperty().bind(UserPreferences.gridColor);
      meshViewXZ2.setMaterial(mat);
      meshViewXZ2.getTransforms().add(new Translate(size / 1000.0F, size / 1000.0F, 0.0));
      meshViewXZ2.getTransforms().add(new Rotate(90.0, Rotate.X_AXIS));
      return new Group(new Node[]{meshViewXZ2});
   }

   private PolygonMesh createQuadrilateralMesh(float width, float height, int subDivX, int subDivY) {
      float minX = -width / 2.0F;
      float minY = -height / 2.0F;
      float maxX = width / 2.0F;
      float maxY = height / 2.0F;
      int pointSize = 3;
      int texCoordSize = 2;
      int faceSize = 8;
      int numDivX = subDivX + 1;
      int numVerts = (subDivY + 1) * numDivX;
      float[] points = new float[numVerts * 3];
      float[] texCoords = new float[numVerts * 2];
      int faceCount = subDivX * subDivY;
      int[][] faces = new int[faceCount][8];

      for (int y = 0; y <= subDivY; y++) {
         float dy = (float)y / subDivY;
         double fy = (1.0F - dy) * minY + dy * maxY;

         for (int x = 0; x <= subDivX; x++) {
            float dx = (float)x / subDivX;
            double fx = (1.0F - dx) * minX + dx * maxX;
            int index = y * numDivX * 3 + x * 3;
            points[index] = (float)fx;
            points[index + 1] = (float)fy;
            points[index + 2] = 0.0F;
            index = y * numDivX * 2 + x * 2;
            texCoords[index] = dx;
            texCoords[index + 1] = dy;
         }
      }

      int index = 0;

      for (int y = 0; y < subDivY; y++) {
         for (int x = 0; x < subDivX; x++) {
            int p00 = y * numDivX + x;
            int p01 = p00 + 1;
            int p10 = p00 + numDivX;
            int p11 = p10 + 1;
            int tc00 = y * numDivX + x;
            int tc01 = tc00 + 1;
            int tc10 = tc00 + numDivX;
            int tc11 = tc10 + 1;
            faces[index][0] = p00;
            faces[index][1] = tc00;
            faces[index][2] = p10;
            faces[index][3] = tc10;
            faces[index][4] = p11;
            faces[index][5] = tc11;
            faces[index][6] = p01;
            faces[index++][7] = tc01;
         }
      }

      int[] smooth = new int[faceCount];
      PolygonMesh mesh = new PolygonMesh(points, texCoords, faces);
      mesh.getFaceSmoothingGroups().addAll(smooth);
      return mesh;
   }
}
