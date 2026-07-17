package editor.controllers;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.jfoenix.controls.JFXColorPicker;
import editor.model.TriangleMaterial;
import editor.model.TriangleMaterialCoordinate;
import editor.model.definition.TextureDefs;
import editor.model.mesh.RSMeshGroup;
import editor.model.texture.TextureWrapper;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.util.Callback;

public class MaterialController implements Initializable {
   @FXML
   private TreeView<TriangleMaterial> materialView;
   @FXML
   private ListView<TextureWrapper> textureView;
   @FXML
   private CheckBox facesCheckBox;
   @FXML
   private CheckBox verticesCheckBox;
   @FXML
   private CheckBox infoCheckBox;
   @FXML
   private JFXColorPicker colorPicker;
   private final editor.SharedProperties sharedProperties;
   private final Callback<ListView<TextureWrapper>, ListCell<TextureWrapper>> textureFactory;
   private final Callback<TreeView<TriangleMaterial>, TreeCell<TriangleMaterial>> materialFactory;
   private final TextureDefs textureDefs;

   @Inject
   public MaterialController(
      editor.SharedProperties sharedProperties,
      @Named("textureCellFactory") Callback<ListView<TextureWrapper>, ListCell<TextureWrapper>> textureFactory,
      @Named("materialTreeCellFactory") Callback<TreeView<TriangleMaterial>, TreeCell<TriangleMaterial>> materialFactory,
      TextureDefs textureDefs
   ) {
      this.sharedProperties = sharedProperties;
      this.textureFactory = textureFactory;
      this.materialFactory = materialFactory;
      this.textureDefs = textureDefs;
   }

   public void initialize(URL location, ResourceBundle resources) {
      this.textureView.getItems().addAll(this.textureDefs.getDefinitions());
      this.initBindings();
      this.initCellFactories();
      this.initListeners();
      this.initMaterialView();
   }

   private void initBindings() {
      this.sharedProperties.getHighlightFacesProperty().bind(this.facesCheckBox.selectedProperty());
      this.sharedProperties.getHighlightVerticesProperty().bind(this.verticesCheckBox.selectedProperty());
      this.sharedProperties.getDisplayInfoProperty().bind(this.infoCheckBox.selectedProperty());
   }

   private void initCellFactories() {
      this.textureView.setCellFactory(this.textureFactory);
      this.materialView.setCellFactory(this.materialFactory);
   }

   public int getIndex(TriangleMaterial material) {
      int index = 0;

      for (TreeItem<TriangleMaterial> child : this.materialView.getRoot().getChildren()) {
         if (((TriangleMaterial)child.getValue()).equals(material)) {
            return index;
         }

         index++;
      }

      return -1;
   }

   public void select(TriangleMaterial material) {
      this.materialView.getSelectionModel().clearSelection();
      this.materialView.getSelectionModel().select(this.getIndex(material));
   }

   private void initMaterialView() {
      if (this.materialView.getRoot() != null) {
         this.materialView.getRoot().getChildren().clear();
      }

      ObservableList<TriangleMaterial> triangleMaterials = (ObservableList<TriangleMaterial>)this.sharedProperties.getSortedMaterialsProperty().get();
      TreeItem<TriangleMaterial> root = new TreeItem();
      triangleMaterials.forEach(triangleMaterial -> {
         TreeItem<TriangleMaterial> item = new TreeItem(triangleMaterial);
         triangleMaterial.toTriangleMaterialCoordinates().forEach(coordinate -> item.getChildren().add(new TreeItem(coordinate)));
         root.getChildren().add(item);
      });
      this.materialView.setRoot(root);
      this.materialView.setShowRoot(false);
      this.select((TriangleMaterial)this.sharedProperties.getSelectedMaterial().get());
   }

   private void initListeners() {
      this.sharedProperties.getSortedMaterialsProperty().addListener(observable -> this.initMaterialView());
      this.sharedProperties
         .getSelectedTexture()
         .addListener((observable, oldValue, textureWrapper) -> this.textureView.getSelectionModel().select(textureWrapper));
      this.sharedProperties.getSelectedMaterial().addListener((observable, oldValue, newValue) -> {
         this.materialView.getSelectionModel().clearSelection();
         this.materialView.getSelectionModel().select(this.getIndex(newValue));
      });
      this.colorPicker.valueProperty().addListener((observable, oldValue, newValue) -> {
         RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
         TriangleMaterial material = (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
         meshGroup.modifyColor(material, newValue);
         this.select(material);
      });
      this.textureView
         .setOnMouseClicked(
            x -> {
               this.sharedProperties.getSelectedTexture().set((TextureWrapper)this.textureView.getSelectionModel().getSelectedItem());
               RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
               TriangleMaterial material = (TriangleMaterial)this.sharedProperties.getSelectedMaterial().get();
               meshGroup.modifyTexture(material, (TextureWrapper)this.textureView.getSelectionModel().getSelectedItem(), false, false);
               this.select(material);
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
      this.materialView.setOnMouseClicked(x -> {
         if (this.materialView.getSelectionModel().getSelectedItem() != null) {
            TriangleMaterial selected = (TriangleMaterial)((TreeItem)this.materialView.getSelectionModel().getSelectedItem()).getValue();
            TriangleMaterial coordinate$temp = selected;
            if (coordinate$temp instanceof TriangleMaterialCoordinate) {
               TriangleMaterialCoordinate coordinate = (TriangleMaterialCoordinate)coordinate$temp;
               this.sharedProperties.getSelectedMaterialCoordinate().set(coordinate);
               this.sharedProperties.getSelectedMaterial().set(null);
               System.out.println("Setting to " + coordinate);
            } else {
               this.sharedProperties.getSelectedMaterial().set(selected);
               this.sharedProperties.getSelectedMaterialCoordinate().set(null);
            }

            if (this.verticesCheckBox.isSelected()) {
               RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
               meshGroup.removeNodes("selectedpoint");
               coordinate$temp = (TriangleMaterial)((TreeItem)this.materialView.getSelectionModel().getSelectedItem()).getValue();
               meshGroup.drawSelectedTriangleVertices(coordinate$temp, "selectedpoint");
            }

            if (this.facesCheckBox.isSelected()) {
               RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
               meshGroup.resetColor("selectedface");
               coordinate$temp = (TriangleMaterial)((TreeItem)this.materialView.getSelectionModel().getSelectedItem()).getValue();
               meshGroup.highlightTriangles(coordinate$temp, "selectedface");
            }
         }
      });
      this.verticesCheckBox
         .selectedProperty()
         .addListener(
            (observable, oldValue, toggled) -> {
               RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
               if (toggled) {
                  TreeItem<TriangleMaterial> selectedMaterial = (TreeItem<TriangleMaterial>)this.materialView.getSelectionModel().getSelectedItem();
                  if (selectedMaterial == null) {
                     this.materialView
                        .getRoot()
                        .getChildren()
                        .forEach(child -> meshGroup.drawSelectedTriangleVertices((TriangleMaterial)child.getValue(), "selectedpoint"));
                  } else {
                     meshGroup.drawSelectedTriangleVertices((TriangleMaterial)selectedMaterial.getValue(), "selectedpoint");
                  }
               } else {
                  meshGroup.removeNodes("selectedpoint");
               }
            }
         );
      this.facesCheckBox.selectedProperty().addListener((observable, oldValue, toggled) -> {
         RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
         if (toggled) {
            TriangleMaterial selectedMaterial = (TriangleMaterial)((TreeItem)this.materialView.getSelectionModel().getSelectedItem()).getValue();
            meshGroup.highlightTriangles(selectedMaterial, "selectedface");
         } else {
            meshGroup.resetColor("selectedface");
         }
      });
   }
}
