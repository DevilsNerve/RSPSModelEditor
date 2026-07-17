package editor.controllers;

import com.google.inject.Inject;
import com.jfoenix.controls.JFXSlider;
import editor.camera.OrbitCamera;
import editor.math.Vector3i;
import editor.model.Grid3D;
import editor.model.mesh.RSMeshGroup;
import editor.rs.Model;
import editor.user.UserPreferences;
import java.net.URL;
import java.util.Arrays;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point3D;
import javafx.scene.AmbientLight;
import javafx.scene.DepthTest;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Transform;
import javafx.util.StringConverter;

public class MappingController implements Initializable {
   @FXML
   private JFXSlider p1XSlider;
   @FXML
   private JFXSlider p1YSlider;
   @FXML
   private JFXSlider p1ZSlider;
   @FXML
   private JFXSlider p2XSlider;
   @FXML
   private JFXSlider p2YSlider;
   @FXML
   private JFXSlider p2ZSlider;
   @FXML
   private JFXSlider p3XSlider;
   @FXML
   private JFXSlider p3YSlider;
   @FXML
   private JFXSlider p3ZSlider;
   @FXML
   private Label p1Values;
   @FXML
   private Label p2Values;
   @FXML
   private Label p3Values;
   @FXML
   private Button addTriangleButton;
   private ListView<Vector3i> addedTrianglesView;
   @FXML
   private AnchorPane modelPane;
   private Group scene;
   private SubScene subScene;
   private final MeshView triangleView = new MeshView();
   private final editor.SharedProperties sharedProperties;
   private OrbitCamera orbitCamera;
   private final float MODEL_SCALE = 0.1F;

   @Inject
   public MappingController(editor.SharedProperties sharedProperties) {
      this.sharedProperties = sharedProperties;
   }

   public void initialize(URL location, ResourceBundle resources) {
      this.initBindings();
      this.initScene();
      this.addTriangleButton.setOnMouseClicked(x -> this.addTriangle());
   }

   private void addTriangle() {
      int p1X = this.sharedProperties.getP1XValue().getValue().intValue();
      int p1Y = this.sharedProperties.getP1YValue().getValue().intValue();
      int p1Z = this.sharedProperties.getP1ZValue().getValue().intValue();
      int p2X = this.sharedProperties.getP2XValue().getValue().intValue();
      int p2Y = this.sharedProperties.getP2YValue().getValue().intValue();
      int p2Z = this.sharedProperties.getP2ZValue().getValue().intValue();
      int p3X = this.sharedProperties.getP3XValue().getValue().intValue();
      int p3Y = this.sharedProperties.getP3YValue().getValue().intValue();
      int p3Z = this.sharedProperties.getP3ZValue().getValue().intValue();
      Model model = ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).getModel();
      model.vertexCount += 3;
      System.out.println(Arrays.toString(model.verticesXCoordinate));
      System.out.println(Arrays.toString(model.verticesYCoordinate));
      System.out.println(Arrays.toString(model.verticesZCoordinate));
      System.out.println("-".repeat(150));
      int[] newVerticesX = new int[model.vertexCount];
      int[] newVerticesY = new int[model.vertexCount];
      int[] newVerticesZ = new int[model.vertexCount];
      System.arraycopy(model.verticesXCoordinate, 0, newVerticesX, 0, model.verticesXCoordinate.length);
      System.arraycopy(model.verticesYCoordinate, 0, newVerticesX, 0, model.verticesXCoordinate.length);
      System.arraycopy(model.verticesZCoordinate, 0, newVerticesX, 0, model.verticesXCoordinate.length);
      newVerticesX[model.vertexCount - 3] = p1X;
      newVerticesX[model.vertexCount - 2] = p2X;
      newVerticesX[model.vertexCount - 1] = p3X;
      newVerticesY[model.vertexCount - 3] = p1Y;
      newVerticesY[model.vertexCount - 2] = p2Y;
      newVerticesY[model.vertexCount - 1] = p3Y;
      newVerticesZ[model.vertexCount - 3] = p1Z;
      newVerticesZ[model.vertexCount - 2] = p2Z;
      newVerticesZ[model.vertexCount - 1] = p3Z;
      model.verticesXCoordinate = newVerticesX;
      model.verticesYCoordinate = newVerticesY;
      model.verticesZCoordinate = newVerticesZ;
      this.sharedProperties.getATexProperty().set(model.vertexCount - 3);
      this.sharedProperties.getBTexProperty().set(model.vertexCount - 2);
      this.sharedProperties.getCTexProperty().set(model.vertexCount - 1);
      System.out.println("Set to " + (model.vertexCount - 3) + ", " + (model.vertexCount - 2) + ", " + (model.vertexCount - 1));
   }

   private void initBindings() {
      this.sharedProperties.getP1XValue().bindBidirectional(this.p1XSlider.valueProperty());
      this.sharedProperties.getP1YValue().bindBidirectional(this.p1YSlider.valueProperty());
      this.sharedProperties.getP1ZValue().bindBidirectional(this.p1ZSlider.valueProperty());
      this.sharedProperties.getP2XValue().bindBidirectional(this.p2XSlider.valueProperty());
      this.sharedProperties.getP2YValue().bindBidirectional(this.p2YSlider.valueProperty());
      this.sharedProperties.getP2ZValue().bindBidirectional(this.p2ZSlider.valueProperty());
      this.sharedProperties.getP3XValue().bindBidirectional(this.p3XSlider.valueProperty());
      this.sharedProperties.getP3YValue().bindBidirectional(this.p3YSlider.valueProperty());
      this.sharedProperties.getP3ZValue().bindBidirectional(this.p3ZSlider.valueProperty());
      this.p1Values.textProperty().bindBidirectional(this.sharedProperties.getP1Values(), new StringConverter<Point3D>() {
         public String toString(Point3D object) {
            return (int)object.getX() + ", " + (int)object.getY() + ", " + (int)object.getZ();
         }

         public Point3D fromString(String string) {
            return null;
         }
      });
      this.p2Values.textProperty().bindBidirectional(this.sharedProperties.getP2Values(), new StringConverter<Point3D>() {
         public String toString(Point3D object) {
            return (int)object.getX() + ", " + (int)object.getY() + ", " + (int)object.getZ();
         }

         public Point3D fromString(String string) {
            return null;
         }
      });
      this.p3Values.textProperty().bindBidirectional(this.sharedProperties.getP3Values(), new StringConverter<Point3D>() {
         public String toString(Point3D object) {
            return (int)object.getX() + ", " + (int)object.getY() + ", " + (int)object.getZ();
         }

         public Point3D fromString(String string) {
            return null;
         }
      });
      this.p1XSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p1YSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p1ZSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p2XSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p2YSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p2ZSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p3XSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p3YSlider.valueProperty().addListener(observable -> this.renderTriangle());
      this.p3ZSlider.valueProperty().addListener(observable -> this.renderTriangle());
   }

   private void initScene() {
      this.modelPane.getChildren().clear();
      this.scene = new Group();
      Group grid = new Grid3D().create(48.0F, 1.25F);
      this.scene.getChildren().add(grid);
      this.subScene = this.createScene3D();
      this.scene.getChildren().add(new AmbientLight(Color.WHITE));
      this.modelPane.getChildren().addAll(new Node[]{this.subScene});
      this.scene.getChildren().add(this.triangleView);
   }

   private SubScene createScene3D() {
      SubScene scene3d = new SubScene(this.scene, this.modelPane.getPrefWidth(), this.modelPane.getPrefHeight(), true, SceneAntialiasing.BALANCED);
      scene3d.fillProperty().bind(UserPreferences.backgroundColor);
      this.orbitCamera = new OrbitCamera(scene3d, this.scene);
      return scene3d;
   }

   private void renderTriangle() {
      TriangleMesh mesh = new TriangleMesh();
      int p1X = this.sharedProperties.getP1XValue().getValue().intValue();
      int p1Y = this.sharedProperties.getP1YValue().getValue().intValue();
      int p1Z = this.sharedProperties.getP1ZValue().getValue().intValue();
      int p2X = this.sharedProperties.getP2XValue().getValue().intValue();
      int p2Y = this.sharedProperties.getP2YValue().getValue().intValue();
      int p2Z = this.sharedProperties.getP2ZValue().getValue().intValue();
      int p3X = this.sharedProperties.getP3XValue().getValue().intValue();
      int p3Y = this.sharedProperties.getP3YValue().getValue().intValue();
      int p3Z = this.sharedProperties.getP3ZValue().getValue().intValue();
      mesh.getPoints().addAll(new float[]{p1X * 0.1F, p1Y * 0.1F, p1Z * 0.1F, p2X * 0.1F, p2Y * 0.1F, p2Z * 0.1F, p3X * 0.1F, p3Y * 0.1F, p3Z * 0.1F});
      mesh.getFaces().addAll(new int[]{0, 0, 1, 1, 2, 2});
      mesh.getTexCoords().addAll(new float[]{0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F});
      this.sharedProperties.getP1Values().set(new Point3D(p1X, p1Y, p1Z));
      this.sharedProperties.getP2Values().set(new Point3D(p2X, p2Y, p2Z));
      this.sharedProperties.getP3Values().set(new Point3D(p3X, p3Y, p3Z));
      this.triangleView.setMesh(mesh);
      this.triangleView.setDepthTest(DepthTest.DISABLE);
      this.triangleView.setCullFace(CullFace.NONE);
      this.triangleView.setMaterial(new PhongMaterial(Color.BLUE));
   }

   private void doMath() {
      int p1X = this.sharedProperties.getP1XValue().getValue().intValue();
      int p1Y = this.sharedProperties.getP1YValue().getValue().intValue();
      int p1Z = this.sharedProperties.getP1ZValue().getValue().intValue();
      int p2X = this.sharedProperties.getP2XValue().getValue().intValue();
      int p2Y = this.sharedProperties.getP2YValue().getValue().intValue();
      int p2Z = this.sharedProperties.getP2ZValue().getValue().intValue();
      int p3X = this.sharedProperties.getP3XValue().getValue().intValue();
      int p3Y = this.sharedProperties.getP3YValue().getValue().intValue();
      int p3Z = this.sharedProperties.getP3ZValue().getValue().intValue();
      Point3D p0 = new Point3D(p1X, p1Y, p1Z);
      Point3D p1 = new Point3D(p2X, p2Y, p2Z);
      Point3D p2 = new Point3D(p3X, p3Y, p3Z);
      Point3D v0 = p0.subtract(p2);
      Point3D v1 = p1.subtract(p2);
      Point3D tangent = v0.normalize();
      Point3D normal = v0.crossProduct(v1).normalize();
      Point3D binormal = tangent.crossProduct(normal);
      Transform transform = Transform.affine(
         tangent.getX(),
         normal.getX(),
         binormal.getX(),
         0.0,
         tangent.getY(),
         normal.getY(),
         binormal.getY(),
         0.0,
         tangent.getZ(),
         normal.getZ(),
         binormal.getZ(),
         0.0
      );
      this.orbitCamera.getCamera().getTransforms().remove(this.orbitCamera.getCamera().getTransforms().size() - 1);
      this.orbitCamera.getCamera().getTransforms().addAll(new Transform[]{transform});
      System.out.println("Count = " + this.orbitCamera.getCamera().getTransforms().size());
   }
}
