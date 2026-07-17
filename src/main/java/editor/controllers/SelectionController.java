package editor.controllers;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.jfoenix.controls.JFXColorPicker;
import editor.model.MaterialEditMode;
import editor.model.TriangleMaterial;
import editor.model.TriangleMaterialCoordinate;
import editor.model.definition.TextureDefs;
import editor.model.listcell.TexturePointCell;
import editor.model.mesh.RSMeshGroup;
import editor.model.mesh.RSTriangleMesh;
import editor.model.mesh.RSTriangleMeshView;
import editor.model.texture.TexturePoint;
import editor.model.texture.TextureWrapper;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import javafx.util.StringConverter;

public class SelectionController implements Initializable {
   @FXML
   private ListView<TextureWrapper> textureView;
   @FXML
   private Slider aTexSlider;
   @FXML
   private Slider bTexSlider;
   @FXML
   private Slider cTexSlider;
   @FXML
   private Slider uLowerBoundSlider;
   @FXML
   private Slider uUpperBoundSlider;
   @FXML
   private Slider vLowerBoundSlider;
   @FXML
   private Slider vUpperBoundSlider;
   @FXML
   private Slider iterationsSlider;
   @FXML
   private Slider alphaSlider;
   @FXML
   private ListView<TexturePoint> texPointView;
   @FXML
   private JFXColorPicker colorPicker;
   @FXML
   private VBox samplingVBox;
   @FXML
   private VBox texturePointsVBox;
   @FXML
   private TextField priorityField;
   private final editor.SharedProperties sharedProperties;
   private final TextureDefs textureDefs;
   private final Callback<ListView<TextureWrapper>, ListCell<TextureWrapper>> textureFactory;
   private final DecimalFormat df = new DecimalFormat("#0.00");

   @Inject
   public SelectionController(
      TextureDefs textureDefs,
      @Named("textureCellFactory") Callback<ListView<TextureWrapper>, ListCell<TextureWrapper>> textureFactory,
      editor.SharedProperties sharedProperties
   ) {
      this.textureDefs = textureDefs;
      this.textureFactory = textureFactory;
      this.sharedProperties = sharedProperties;
   }

   public void initialize(URL location, ResourceBundle resources) {
      System.out.println("init -> " + this.textureDefs + " | " + this.sharedProperties + " | " + this.textureFactory);
      this.textureView.getItems().setAll(this.textureDefs.getDefinitions());
      this.initCelLFactories();
      this.initBindings();
      this.initListeners();
      this.initFormatters();
      this.samplingVBox
         .setBorder(new Border(new BorderStroke[]{new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)}));
      this.texturePointsVBox
         .setBorder(new Border(new BorderStroke[]{new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)}));
   }

   private void initListeners() {
      this.aTexSlider
         .valueProperty()
         .addListener(
            (observable, oldValue, newValue) -> {
               TexturePoint selectedPoint = (TexturePoint)this.texPointView.getSelectionModel().getSelectedItem();
               selectedPoint.setTexPoint1(newValue.intValue());
               if (this.sharedProperties.getEditingCoordsProperty().get()) {
                  TriangleMaterial triangleMaterial = this.sharedProperties.getSelectedMaterial().get() == null
                     ? (TriangleMaterial)this.sharedProperties.getSelectedMaterialCoordinate().get()
                     : (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
                  ((RSMeshGroup)this.sharedProperties.getMeshGroup().get())
                     .modifyTexture(triangleMaterial, (TextureWrapper)this.textureView.getSelectionModel().getSelectedItem(), true, false);
               }
            }
         );
      this.bTexSlider
         .valueProperty()
         .addListener(
            (observable, oldValue, newValue) -> {
               TexturePoint selectedPoint = (TexturePoint)this.texPointView.getSelectionModel().getSelectedItem();
               selectedPoint.setTexPoint2(newValue.intValue());
               if (this.sharedProperties.getEditingCoordsProperty().get()) {
                  TriangleMaterial triangleMaterial = this.sharedProperties.getSelectedMaterial().get() == null
                     ? (TriangleMaterial)this.sharedProperties.getSelectedMaterialCoordinate().get()
                     : (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
                  ((RSMeshGroup)this.sharedProperties.getMeshGroup().get())
                     .modifyTexture(triangleMaterial, (TextureWrapper)this.textureView.getSelectionModel().getSelectedItem(), true, false);
               }
            }
         );
      this.cTexSlider
         .valueProperty()
         .addListener(
            (observable, oldValue, newValue) -> {
               TexturePoint selectedPoint = (TexturePoint)this.texPointView.getSelectionModel().getSelectedItem();
               selectedPoint.setTexPoint3(newValue.intValue());
               if (this.sharedProperties.getEditingCoordsProperty().get()) {
                  TriangleMaterial triangleMaterial = this.sharedProperties.getSelectedMaterial().get() == null
                     ? (TriangleMaterial)this.sharedProperties.getSelectedMaterialCoordinate().get()
                     : (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
                  ((RSMeshGroup)this.sharedProperties.getMeshGroup().get())
                     .modifyTexture(triangleMaterial, (TextureWrapper)this.textureView.getSelectionModel().getSelectedItem(), true, false);
               }
            }
         );
      this.texPointView
         .setOnMouseClicked(
            x -> {
               TexturePoint selectedPoint = (TexturePoint)this.texPointView.getSelectionModel().getSelectedItem();
               if (selectedPoint != null) {
                  this.aTexSlider.setValue(selectedPoint.getTexPoint1());
                  this.bTexSlider.setValue(selectedPoint.getTexPoint2());
                  this.cTexSlider.setValue(selectedPoint.getTexPoint3());
                  ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).renderSelectedTriangle();
                  if (this.sharedProperties.getEditingCoordsProperty().get()) {
                     TriangleMaterial triangleMaterial = this.sharedProperties.getSelectedMaterial().get() == null
                        ? (TriangleMaterial)this.sharedProperties.getSelectedMaterialCoordinate().get()
                        : (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
                     ((RSMeshGroup)this.sharedProperties.getMeshGroup().get())
                        .modifyTexture(triangleMaterial, (TextureWrapper)this.textureView.getSelectionModel().getSelectedItem(), true, false);
                  }
               }
            }
         );
      this.sharedProperties
         .getSelectedTexture()
         .addListener((observable, oldValue, textureWrapper) -> this.textureView.getSelectionModel().select(textureWrapper));
      this.textureView
         .setOnMouseClicked(
            x -> {
               this.sharedProperties.getSelectedTexture().set((TextureWrapper)this.textureView.getSelectionModel().getSelectedItem());
               this.sharedProperties.getMaterialEditModeProperty().set(MaterialEditMode.PAINTING_TEXTURES);
               if (this.sharedProperties.getEditingCoordsProperty().get()) {
                  TriangleMaterial triangleMaterial = this.sharedProperties.getSelectedMaterial().get() == null
                     ? (TriangleMaterial)this.sharedProperties.getSelectedMaterialCoordinate().get()
                     : (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
                  TriangleMaterialCoordinate selectedCoordinate = (TriangleMaterialCoordinate)this.sharedProperties.getSelectedMaterialCoordinate().get();
                  if (selectedCoordinate != null) {
                     this.sharedProperties.getATexProperty().set(selectedCoordinate.getTexturePoint().getTexPoint1());
                     this.sharedProperties.getBTexProperty().set(selectedCoordinate.getTexturePoint().getTexPoint2());
                     this.sharedProperties.getCTexProperty().set(selectedCoordinate.getTexturePoint().getTexPoint3());
                  }

                  ((RSMeshGroup)this.sharedProperties.getMeshGroup().get())
                     .modifyTexture(triangleMaterial, (TextureWrapper)this.textureView.getSelectionModel().getSelectedItem(), true, false);
               }
            }
         );
      this.colorPicker.setOnMouseClicked(x -> this.sharedProperties.getMaterialEditModeProperty().set(MaterialEditMode.PAINTING_COLORS));
      this.priorityField.textProperty().addListener((observable, oldValue, newValue) -> {
         if (!newValue.matches("\\d*")) {
            this.priorityField.setText(newValue.replaceAll("[^\\d]", ""));
         }
      });
      this.sharedProperties.getSelectedMesh().addListener((observable, oldValue, view) -> {
         RSTriangleMesh mesh = view.toRSTriangleMesh();
         this.sharedProperties.getSelectedPriority().set(mesh.getPriority());
         this.sharedProperties.getSelectedAlpha().set(mesh.getAlpha());
      });
      this.priorityField.textProperty().bindBidirectional(this.sharedProperties.getSelectedPriority(), new StringConverter<Number>() {
         public String toString(Number object) {
            return String.valueOf(object);
         }

         public Number fromString(String string) {
            return string.isEmpty() ? 0 : Integer.parseInt(string);
         }
      });
      this.alphaSlider.valueProperty().bindBidirectional(this.sharedProperties.getSelectedAlpha());
      this.priorityField.setOnKeyPressed(event -> {
         if (event.getCode() == KeyCode.ENTER) {
            RSTriangleMeshView view = (RSTriangleMeshView)this.sharedProperties.getSelectedMesh().get();
            if (this.priorityField.getText().isEmpty() || view == null) {
               return;
            }

            int priority = Integer.parseInt(this.priorityField.getText());
            if (priority != view.toRSTriangleMesh().getPriority()) {
               ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).onEdit();
            }

            ((RSTriangleMeshView)this.sharedProperties.getSelectedMesh().get()).toRSTriangleMesh().setPriority(priority);
         }
      });
      this.alphaSlider.valueChangingProperty().addListener((observable, oldValue, newValue) -> {
         if (!newValue) {
            int alpha = (int)this.alphaSlider.getValue();
            if (alpha != ((RSTriangleMeshView)this.sharedProperties.getSelectedMesh().get()).toRSTriangleMesh().getAlpha()) {
               ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).onEdit();
            }

            RSTriangleMeshView view = (RSTriangleMeshView)this.sharedProperties.getSelectedMesh().get();
            RSTriangleMesh mesh = view.toRSTriangleMesh();
            mesh.setAlpha(alpha);
         }
      });
   }

   private void initFormatters() {
      this.uLowerBoundSlider.labelFormatterProperty().set(new StringConverter<Double>() {
         public String toString(Double object) {
            return SelectionController.this.df.format(object);
         }

         public Double fromString(String string) {
            return null;
         }
      });
      this.uUpperBoundSlider.labelFormatterProperty().set(new StringConverter<Double>() {
         public String toString(Double object) {
            return SelectionController.this.df.format(object);
         }

         public Double fromString(String string) {
            return null;
         }
      });
      this.vLowerBoundSlider.labelFormatterProperty().set(new StringConverter<Double>() {
         public String toString(Double object) {
            return SelectionController.this.df.format(object);
         }

         public Double fromString(String string) {
            return null;
         }
      });
      this.vUpperBoundSlider.labelFormatterProperty().set(new StringConverter<Double>() {
         public String toString(Double object) {
            return SelectionController.this.df.format(object);
         }

         public Double fromString(String string) {
            return null;
         }
      });
   }

   private void initBindings() {
      this.sharedProperties.getATexProperty().bindBidirectional(this.aTexSlider.valueProperty());
      this.sharedProperties.getBTexProperty().bindBidirectional(this.bTexSlider.valueProperty());
      this.sharedProperties.getCTexProperty().bindBidirectional(this.cTexSlider.valueProperty());
      this.texPointView.itemsProperty().bind(this.sharedProperties.getGeneratedTexPoints());
      this.aTexSlider.maxProperty().bind(this.sharedProperties.getTexturedFaces());
      this.bTexSlider.maxProperty().bind(this.sharedProperties.getTexturedFaces());
      this.cTexSlider.maxProperty().bind(this.sharedProperties.getTexturedFaces());
      this.sharedProperties.getSelectedColor().bind(this.colorPicker.valueProperty());
      this.sharedProperties.getULowerBoundProperty().bind(this.uLowerBoundSlider.valueProperty());
      this.sharedProperties.getUUpperBoundProperty().bind(this.uUpperBoundSlider.valueProperty());
      this.sharedProperties.getVLowerBoundProperty().bind(this.vLowerBoundSlider.valueProperty());
      this.sharedProperties.getVUpperBoundProperty().bind(this.vUpperBoundSlider.valueProperty());
      this.sharedProperties.getIterationsProperty().bind(this.iterationsSlider.valueProperty());
   }

   private void initCelLFactories() {
      this.textureView.setCellFactory(this.textureFactory);
      this.texPointView.setCellFactory(param -> new TexturePointCell());
   }
}
