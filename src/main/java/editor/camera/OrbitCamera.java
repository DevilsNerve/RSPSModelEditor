package editor.camera;

import javafx.scene.Camera;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SubScene;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Transform;
import javafx.scene.transform.Translate;

public class OrbitCamera {
   private final SubScene subScene;
   private final Group root3D;
   private final double MAX_ZOOM = 300.0;
   private final PerspectiveCamera camera = new PerspectiveCamera(true);
   private final Rotate cameraXRotate = new Rotate(-20.0, 0.0, 0.0, 0.0, Rotate.X_AXIS);
   private final Rotate cameraYRotate = new Rotate(-20.0, 0.0, 0.0, 0.0, Rotate.Y_AXIS);
   private final Rotate cameraLookXRotate = new Rotate(0.0, 0.0, 0.0, 0.0, Rotate.X_AXIS);
   private final Rotate cameraLookZRotate = new Rotate(0.0, 0.0, 0.0, 0.0, Rotate.Z_AXIS);
   private final Translate cameraPosition = new Translate(0.0, 0.0, 0.0);
   private Xform cameraXform = new Xform();
   private Xform cameraXform2 = new Xform();
   private Xform cameraXform3 = new Xform();
   private double cameraDistance = 25.0;
   private double dragStartX = 0.0;
   private double dragStartY = 0.0;
   private double dragStartRotateX = 0.0;
   private double dragStartRotateY = 0.0;
   private double mousePosX = 0.0;
   private double mousePosY = 0.0;
   private double mouseOldX = 0.0;
   private double mouseOldY = 0.0;
   private double mouseDeltaX = 0.0;
   private double mouseDeltaY = 0.0;
   private Rotate yUpRotate = new Rotate(0.0, 0.0, 0.0, 0.0, Rotate.X_AXIS);

   public OrbitCamera(SubScene subScene, Group root) {
      this.subScene = subScene;
      this.root3D = root;
      this.init();
   }

   private void init() {
      this.camera.setNearClip(0.1);
      this.camera.setFarClip(345.0);
      this.camera.getTransforms().addAll(new Transform[]{this.yUpRotate, this.cameraPosition, this.cameraLookXRotate, this.cameraLookZRotate});
      Group rotateGroup = new Group();

      try {
         rotateGroup.getChildren().addAll(new Node[]{this.cameraXform});
      } catch (Exception e) {
         e.printStackTrace();
      }

      this.cameraXform.ry.setAngle(180.0);
      this.cameraXform.rx.setAngle(-18.0);
      this.cameraXform.getChildren().add(this.cameraXform2);
      this.cameraXform2.getChildren().add(this.cameraXform3);
      this.cameraXform3.getChildren().add(this.camera);
      this.cameraPosition.setZ(-this.cameraDistance);
      this.root3D.getChildren().addAll(new Node[]{rotateGroup});
      this.subScene.setCamera(this.camera);
      this.subScene.setOnScroll(event -> {
         double zoomFactor = 1.05;
         double deltaY = event.getDeltaY();
         if (deltaY < 0.0) {
            zoomFactor = 2.0 - zoomFactor;
         }

         double z = this.cameraPosition.getZ() / zoomFactor;
         z = Math.max(z, -300.0);
         z = Math.min(z, 10.0);
         this.cameraPosition.setZ(z);
      });
      this.subScene.setOnMousePressed(event -> {
         if (!event.isAltDown()) {
            this.dragStartX = event.getSceneX();
            this.dragStartY = event.getSceneY();
            this.dragStartRotateX = this.cameraXRotate.getAngle();
            this.dragStartRotateY = this.cameraYRotate.getAngle();
            this.mousePosX = event.getSceneX();
            this.mousePosY = event.getSceneY();
            this.mouseOldX = event.getSceneX();
            this.mouseOldY = event.getSceneY();
         }
      });
      this.subScene.setOnMouseDragged(event -> {
         if (!event.isAltDown()) {
            double modifier = 1.0;
            double modifierFactor = 0.3;
            if (event.isControlDown()) {
               modifier = 0.1;
            }

            if (event.isSecondaryButtonDown()) {
               modifier = 0.035;
            }

            this.mouseOldX = this.mousePosX;
            this.mouseOldY = this.mousePosY;
            this.mousePosX = event.getSceneX();
            this.mousePosY = event.getSceneY();
            this.mouseDeltaX = this.mousePosX - this.mouseOldX;
            this.mouseDeltaY = this.mousePosY - this.mouseOldY;
            double flip = -1.0;
            if (event.isSecondaryButtonDown()) {
               double newX = this.cameraXform2.t.getX() + flip * this.mouseDeltaX * modifierFactor * modifier * 2.0;
               double newY = this.cameraXform2.t.getY() + 1.0 * -this.mouseDeltaY * modifierFactor * modifier * 2.0;
               this.cameraXform2.t.setX(newX);
               this.cameraXform2.t.setY(newY);
            } else if (event.isPrimaryButtonDown()) {
               double yAngle = this.cameraXform.ry.getAngle() - 1.0 * -this.mouseDeltaX * modifierFactor * modifier * 2.0;
               double xAngle = this.cameraXform.rx.getAngle() + flip * this.mouseDeltaY * modifierFactor * modifier * 2.0;
               this.cameraXform.ry.setAngle(yAngle);
               this.cameraXform.rx.setAngle(xAngle);
            }
         }
      });
   }

   public Camera getCamera() {
      return this.camera;
   }

   public Xform getCameraXform() {
      return this.cameraXform;
   }
}
