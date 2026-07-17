package editor;

import javafx.animation.RotateTransition;
import javafx.application.Application;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TriangleMeshTest extends Application {
   public void start(Stage primaryStage) throws Exception {
      Group sceneRoot = new Group();
      Scene scene = new Scene(sceneRoot, 600.0, 600.0, true, SceneAntialiasing.BALANCED);
      scene.setFill(Color.BLACK);
      PerspectiveCamera camera = new PerspectiveCamera(true);
      camera.setNearClip(0.1);
      camera.setFarClip(10000.0);
      camera.setTranslateZ(-4.0);
      scene.setCamera(camera);
      editor.TriangleMeshTest.TestMesh mesh = new editor.TriangleMeshTest.TestMesh();
      mesh.setCullFace(CullFace.NONE);
      PhongMaterial mat = new PhongMaterial();
      mat.setDiffuseMap(new Image(this.getClass().getResourceAsStream("/textures/53.png")));
      mesh.setMaterial(mat);
      RotateTransition xRotation = new RotateTransition();
      xRotation.setAxis(Rotate.X_AXIS);
      xRotation.setByAngle(360.0);
      xRotation.setCycleCount(-1);
      xRotation.setDuration(Duration.millis(3000.0));
      xRotation.setAutoReverse(true);
      xRotation.setNode(mesh);
      xRotation.play();
      RotateTransition zRotation = new RotateTransition();
      zRotation.setAxis(Rotate.Y_AXIS);
      zRotation.setByAngle(360.0);
      zRotation.setCycleCount(-1);
      zRotation.setDuration(Duration.millis(3000.0));
      zRotation.setAutoReverse(true);
      zRotation.setNode(mesh);
      zRotation.play();
      sceneRoot.getChildren().addAll(new Node[]{mesh, new AmbientLight(Color.WHITE)});
      primaryStage.setTitle("JavaFX test");
      primaryStage.setScene(scene);
      primaryStage.show();
   }

   private static class TestMesh extends MeshView {
      public TestMesh() {
         this.setMesh(createMesh(1.0F, 1.0F, 1.0F));
      }

      static TriangleMesh createMesh(float w, float h, float d) {
         if (w * h * d == 0.0F) {
            return null;
         }

         float hw = w / 2.0F;
         float hh = h / 2.0F;
         float hd = d / 2.0F;
         float x0 = 0.0F;
         float x1 = 0.25F;
         float x2 = 0.5F;
         float x3 = 0.75F;
         float x4 = 1.0F;
         float y0 = 0.0F;
         float y1 = 0.33333334F;
         float y2 = 0.6666667F;
         float y3 = 1.0F;
         TriangleMesh mesh = new TriangleMesh();
         mesh.getPoints().addAll(new float[]{hw, hh, hd, hw, hh, -hd, hw, -hh, hd, hw, -hh, -hd, -hw, hh, hd, -hw, hh, -hd, -hw, -hh, hd, -hw, -hh, -hd});
         mesh.getTexCoords()
            .addAll(new float[]{x1, y0, x2, y0, x0, y1, x1, y1, x2, y1, x3, y1, x4, y1, x0, y2, x1, y2, x2, y2, x3, y2, x4, y2, x1, y3, x2, y3});
         mesh.getFaces()
            .addAll(
               new int[]{
                  0,
                  10,
                  2,
                  5,
                  1,
                  9,
                  2,
                  5,
                  3,
                  4,
                  1,
                  9,
                  4,
                  7,
                  5,
                  8,
                  6,
                  2,
                  6,
                  2,
                  5,
                  8,
                  7,
                  3,
                  0,
                  13,
                  1,
                  9,
                  4,
                  12,
                  4,
                  12,
                  1,
                  9,
                  5,
                  8,
                  2,
                  1,
                  6,
                  0,
                  3,
                  4,
                  3,
                  4,
                  6,
                  0,
                  7,
                  3,
                  0,
                  10,
                  4,
                  11,
                  2,
                  5,
                  2,
                  5,
                  4,
                  11,
                  6,
                  6,
                  1,
                  9,
                  3,
                  4,
                  5,
                  8,
                  5,
                  8,
                  3,
                  4,
                  7,
                  3
               }
            );
         mesh.getFaceSmoothingGroups().addAll(new int[]{0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5});
         return mesh;
      }
   }
}
