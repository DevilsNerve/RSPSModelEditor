package editor;

import com.google.inject.Singleton;
import editor.model.EditMode;
import editor.model.MaterialEditMode;
import editor.model.SelectedVertexWrapper;
import editor.model.TriangleMaterial;
import editor.model.TriangleMaterialCoordinate;
import editor.model.mesh.RSMeshGroup;
import editor.model.mesh.RSTriangleMeshView;
import editor.model.texture.TexturePoint;
import editor.model.texture.TextureWrapper;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Point3D;
import javafx.scene.paint.Color;

@Singleton
public final class SharedProperties {
   private IntegerProperty aTexProperty = new SimpleIntegerProperty();
   private IntegerProperty bTexProperty = new SimpleIntegerProperty();
   private IntegerProperty cTexProperty = new SimpleIntegerProperty();
   private IntegerProperty texturedFaces = new SimpleIntegerProperty();
   private IntegerProperty selectedPriority = new SimpleIntegerProperty();
   private IntegerProperty selectedAlpha = new SimpleIntegerProperty();
   private IntegerProperty selectedWeight = new SimpleIntegerProperty();
   private IntegerProperty animationFPS = new SimpleIntegerProperty(1000);
   private DoubleProperty uLowerBoundProperty = new SimpleDoubleProperty();
   private DoubleProperty uUpperBoundProperty = new SimpleDoubleProperty();
   private DoubleProperty vLowerBoundProperty = new SimpleDoubleProperty();
   private DoubleProperty vUpperBoundProperty = new SimpleDoubleProperty();
   private DoubleProperty iterationsProperty = new SimpleDoubleProperty();
   private BooleanProperty wireframeProperty = new SimpleBooleanProperty();
   private BooleanProperty displayVerticesProperty = new SimpleBooleanProperty();
   private BooleanProperty displayEdgesProperty = new SimpleBooleanProperty();
   private BooleanProperty highlightFacesProperty = new SimpleBooleanProperty();
   private BooleanProperty highlightVerticesProperty = new SimpleBooleanProperty();
   private BooleanProperty displayInfoProperty = new SimpleBooleanProperty();
   private BooleanProperty editingCoordsProperty = new SimpleBooleanProperty();
   private BooleanProperty editingParticlesProperty = new SimpleBooleanProperty();
   private IntegerProperty particleIndexProperty = new SimpleIntegerProperty();
   private ObjectProperty<SelectedVertexWrapper> selectedVertex = new SimpleObjectProperty();
   private ObjectProperty<SelectedVertexWrapper> hoveredVertex = new SimpleObjectProperty();
   private ObjectProperty<MaterialEditMode> materialEditModeProperty = new SimpleObjectProperty();
   private ObjectProperty<EditMode> editModeProperty = new SimpleObjectProperty(EditMode.PAINTING);
   private ObjectProperty<ObservableList<TexturePoint>> generatedTexPoints = new SimpleObjectProperty(FXCollections.observableArrayList());
   private ObjectProperty<TextureWrapper> selectedTexture = new SimpleObjectProperty();
   private ObjectProperty<Color> selectedColor = new SimpleObjectProperty(Color.BLUE);
   private ObjectProperty<ObservableList<TriangleMaterial>> materialProperty = new SimpleObjectProperty(FXCollections.observableArrayList());
   private ObjectProperty<ObservableList<TriangleMaterial>> sortedMaterialsProperty = new SimpleObjectProperty(FXCollections.observableArrayList());
   private ObjectProperty<ObservableList<Integer>> weightProperty = new SimpleObjectProperty(FXCollections.observableArrayList());
   private ObjectProperty<TriangleMaterial> selectedMaterial = new SimpleObjectProperty();
   private ObjectProperty<TriangleMaterialCoordinate> selectedMaterialCoordinate = new SimpleObjectProperty();
   private ObjectProperty<RSMeshGroup> meshGroup = new SimpleObjectProperty();
   private ObjectProperty<RSTriangleMeshView> selectedMesh = new SimpleObjectProperty();
   private DoubleProperty p1XValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p1YValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p1ZValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p2XValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p2YValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p2ZValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p3XValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p3YValue = new SimpleDoubleProperty(0.0);
   private DoubleProperty p3ZValue = new SimpleDoubleProperty(0.0);
   private ObjectProperty<Point3D> p1Values = new SimpleObjectProperty(new Point3D(0.0, 0.0, 0.0));
   private ObjectProperty<Point3D> p2Values = new SimpleObjectProperty(new Point3D(0.0, 0.0, 0.0));
   private ObjectProperty<Point3D> p3Values = new SimpleObjectProperty(new Point3D(0.0, 0.0, 0.0));
   private DoubleProperty texScale = new SimpleDoubleProperty(1.0);
   private StringProperty animationInfo = new SimpleStringProperty("");

   public void cleanup() {
      this.displayVerticesProperty = new SimpleBooleanProperty();
      this.p1XValue = new SimpleDoubleProperty(0.0);
      this.p1YValue = new SimpleDoubleProperty(0.0);
      this.p1ZValue = new SimpleDoubleProperty(0.0);
      this.p2XValue = new SimpleDoubleProperty(0.0);
      this.p2YValue = new SimpleDoubleProperty(0.0);
      this.p2ZValue = new SimpleDoubleProperty(0.0);
      this.p3XValue = new SimpleDoubleProperty(0.0);
      this.p3YValue = new SimpleDoubleProperty(0.0);
      this.p3ZValue = new SimpleDoubleProperty(0.0);
      this.p1Values = new SimpleObjectProperty(new Point3D(0.0, 0.0, 0.0));
      this.p2Values = new SimpleObjectProperty(new Point3D(0.0, 0.0, 0.0));
      this.p3Values = new SimpleObjectProperty(new Point3D(0.0, 0.0, 0.0));
   }

   public IntegerProperty getATexProperty() {
      return this.aTexProperty;
   }

   public IntegerProperty getBTexProperty() {
      return this.bTexProperty;
   }

   public IntegerProperty getCTexProperty() {
      return this.cTexProperty;
   }

   public IntegerProperty getTexturedFaces() {
      return this.texturedFaces;
   }

   public IntegerProperty getSelectedPriority() {
      return this.selectedPriority;
   }

   public IntegerProperty getSelectedAlpha() {
      return this.selectedAlpha;
   }

   public IntegerProperty getSelectedWeight() {
      return this.selectedWeight;
   }

   public IntegerProperty getAnimationFPS() {
      return this.animationFPS;
   }

   public DoubleProperty getULowerBoundProperty() {
      return this.uLowerBoundProperty;
   }

   public DoubleProperty getUUpperBoundProperty() {
      return this.uUpperBoundProperty;
   }

   public DoubleProperty getVLowerBoundProperty() {
      return this.vLowerBoundProperty;
   }

   public DoubleProperty getVUpperBoundProperty() {
      return this.vUpperBoundProperty;
   }

   public DoubleProperty getIterationsProperty() {
      return this.iterationsProperty;
   }

   public BooleanProperty getWireframeProperty() {
      return this.wireframeProperty;
   }

   public BooleanProperty getDisplayVerticesProperty() {
      return this.displayVerticesProperty;
   }

   public BooleanProperty getDisplayEdgesProperty() {
      return this.displayEdgesProperty;
   }

   public BooleanProperty getHighlightFacesProperty() {
      return this.highlightFacesProperty;
   }

   public BooleanProperty getHighlightVerticesProperty() {
      return this.highlightVerticesProperty;
   }

   public BooleanProperty getDisplayInfoProperty() {
      return this.displayInfoProperty;
   }

   public BooleanProperty getEditingCoordsProperty() {
      return this.editingCoordsProperty;
   }

   public BooleanProperty getEditingParticlesProperty() {
      return this.editingParticlesProperty;
   }

   public IntegerProperty getParticleIndexProperty() {
      return this.particleIndexProperty;
   }

   public ObjectProperty<SelectedVertexWrapper> getSelectedVertex() {
      return this.selectedVertex;
   }

   public ObjectProperty<SelectedVertexWrapper> getHoveredVertex() {
      return this.hoveredVertex;
   }

   public ObjectProperty<MaterialEditMode> getMaterialEditModeProperty() {
      return this.materialEditModeProperty;
   }

   public ObjectProperty<EditMode> getEditModeProperty() {
      return this.editModeProperty;
   }

   public ObjectProperty<ObservableList<TexturePoint>> getGeneratedTexPoints() {
      return this.generatedTexPoints;
   }

   public ObjectProperty<TextureWrapper> getSelectedTexture() {
      return this.selectedTexture;
   }

   public ObjectProperty<Color> getSelectedColor() {
      return this.selectedColor;
   }

   public ObjectProperty<ObservableList<TriangleMaterial>> getMaterialProperty() {
      return this.materialProperty;
   }

   public ObjectProperty<ObservableList<TriangleMaterial>> getSortedMaterialsProperty() {
      return this.sortedMaterialsProperty;
   }

   public ObjectProperty<ObservableList<Integer>> getWeightProperty() {
      return this.weightProperty;
   }

   public ObjectProperty<TriangleMaterial> getSelectedMaterial() {
      return this.selectedMaterial;
   }

   public ObjectProperty<TriangleMaterialCoordinate> getSelectedMaterialCoordinate() {
      return this.selectedMaterialCoordinate;
   }

   public ObjectProperty<RSMeshGroup> getMeshGroup() {
      return this.meshGroup;
   }

   public ObjectProperty<RSTriangleMeshView> getSelectedMesh() {
      return this.selectedMesh;
   }

   public DoubleProperty getP1XValue() {
      return this.p1XValue;
   }

   public DoubleProperty getP1YValue() {
      return this.p1YValue;
   }

   public DoubleProperty getP1ZValue() {
      return this.p1ZValue;
   }

   public DoubleProperty getP2XValue() {
      return this.p2XValue;
   }

   public DoubleProperty getP2YValue() {
      return this.p2YValue;
   }

   public DoubleProperty getP2ZValue() {
      return this.p2ZValue;
   }

   public DoubleProperty getP3XValue() {
      return this.p3XValue;
   }

   public DoubleProperty getP3YValue() {
      return this.p3YValue;
   }

   public DoubleProperty getP3ZValue() {
      return this.p3ZValue;
   }

   public ObjectProperty<Point3D> getP1Values() {
      return this.p1Values;
   }

   public ObjectProperty<Point3D> getP2Values() {
      return this.p2Values;
   }

   public ObjectProperty<Point3D> getP3Values() {
      return this.p3Values;
   }

   public DoubleProperty getTexScale() {
      return this.texScale;
   }

   public StringProperty getAnimationInfo() {
      return this.animationInfo;
   }

   public void setATexProperty(IntegerProperty aTexProperty) {
      this.aTexProperty = aTexProperty;
   }

   public void setBTexProperty(IntegerProperty bTexProperty) {
      this.bTexProperty = bTexProperty;
   }

   public void setCTexProperty(IntegerProperty cTexProperty) {
      this.cTexProperty = cTexProperty;
   }

   public void setTexturedFaces(IntegerProperty texturedFaces) {
      this.texturedFaces = texturedFaces;
   }

   public void setSelectedPriority(IntegerProperty selectedPriority) {
      this.selectedPriority = selectedPriority;
   }

   public void setSelectedAlpha(IntegerProperty selectedAlpha) {
      this.selectedAlpha = selectedAlpha;
   }

   public void setSelectedWeight(IntegerProperty selectedWeight) {
      this.selectedWeight = selectedWeight;
   }

   public void setAnimationFPS(IntegerProperty animationFPS) {
      this.animationFPS = animationFPS;
   }

   public void setULowerBoundProperty(DoubleProperty uLowerBoundProperty) {
      this.uLowerBoundProperty = uLowerBoundProperty;
   }

   public void setUUpperBoundProperty(DoubleProperty uUpperBoundProperty) {
      this.uUpperBoundProperty = uUpperBoundProperty;
   }

   public void setVLowerBoundProperty(DoubleProperty vLowerBoundProperty) {
      this.vLowerBoundProperty = vLowerBoundProperty;
   }

   public void setVUpperBoundProperty(DoubleProperty vUpperBoundProperty) {
      this.vUpperBoundProperty = vUpperBoundProperty;
   }

   public void setIterationsProperty(DoubleProperty iterationsProperty) {
      this.iterationsProperty = iterationsProperty;
   }

   public void setWireframeProperty(BooleanProperty wireframeProperty) {
      this.wireframeProperty = wireframeProperty;
   }

   public void setDisplayVerticesProperty(BooleanProperty displayVerticesProperty) {
      this.displayVerticesProperty = displayVerticesProperty;
   }

   public void setDisplayEdgesProperty(BooleanProperty displayEdgesProperty) {
      this.displayEdgesProperty = displayEdgesProperty;
   }

   public void setHighlightFacesProperty(BooleanProperty highlightFacesProperty) {
      this.highlightFacesProperty = highlightFacesProperty;
   }

   public void setHighlightVerticesProperty(BooleanProperty highlightVerticesProperty) {
      this.highlightVerticesProperty = highlightVerticesProperty;
   }

   public void setDisplayInfoProperty(BooleanProperty displayInfoProperty) {
      this.displayInfoProperty = displayInfoProperty;
   }

   public void setEditingCoordsProperty(BooleanProperty editingCoordsProperty) {
      this.editingCoordsProperty = editingCoordsProperty;
   }

   public void setEditingParticlesProperty(BooleanProperty editingParticlesProperty) {
      this.editingParticlesProperty = editingParticlesProperty;
   }

   public void setParticleIndexProperty(IntegerProperty particleIndexProperty) {
      this.particleIndexProperty = particleIndexProperty;
   }

   public void setSelectedVertex(ObjectProperty<SelectedVertexWrapper> selectedVertex) {
      this.selectedVertex = selectedVertex;
   }

   public void setHoveredVertex(ObjectProperty<SelectedVertexWrapper> hoveredVertex) {
      this.hoveredVertex = hoveredVertex;
   }

   public void setMaterialEditModeProperty(ObjectProperty<MaterialEditMode> materialEditModeProperty) {
      this.materialEditModeProperty = materialEditModeProperty;
   }

   public void setEditModeProperty(ObjectProperty<EditMode> editModeProperty) {
      this.editModeProperty = editModeProperty;
   }

   public void setGeneratedTexPoints(ObjectProperty<ObservableList<TexturePoint>> generatedTexPoints) {
      this.generatedTexPoints = generatedTexPoints;
   }

   public void setSelectedTexture(ObjectProperty<TextureWrapper> selectedTexture) {
      this.selectedTexture = selectedTexture;
   }

   public void setSelectedColor(ObjectProperty<Color> selectedColor) {
      this.selectedColor = selectedColor;
   }

   public void setMaterialProperty(ObjectProperty<ObservableList<TriangleMaterial>> materialProperty) {
      this.materialProperty = materialProperty;
   }

   public void setSortedMaterialsProperty(ObjectProperty<ObservableList<TriangleMaterial>> sortedMaterialsProperty) {
      this.sortedMaterialsProperty = sortedMaterialsProperty;
   }

   public void setWeightProperty(ObjectProperty<ObservableList<Integer>> weightProperty) {
      this.weightProperty = weightProperty;
   }

   public void setSelectedMaterial(ObjectProperty<TriangleMaterial> selectedMaterial) {
      this.selectedMaterial = selectedMaterial;
   }

   public void setSelectedMaterialCoordinate(ObjectProperty<TriangleMaterialCoordinate> selectedMaterialCoordinate) {
      this.selectedMaterialCoordinate = selectedMaterialCoordinate;
   }

   public void setMeshGroup(ObjectProperty<RSMeshGroup> meshGroup) {
      this.meshGroup = meshGroup;
   }

   public void setSelectedMesh(ObjectProperty<RSTriangleMeshView> selectedMesh) {
      this.selectedMesh = selectedMesh;
   }

   public void setP1XValue(DoubleProperty p1XValue) {
      this.p1XValue = p1XValue;
   }

   public void setP1YValue(DoubleProperty p1YValue) {
      this.p1YValue = p1YValue;
   }

   public void setP1ZValue(DoubleProperty p1ZValue) {
      this.p1ZValue = p1ZValue;
   }

   public void setP2XValue(DoubleProperty p2XValue) {
      this.p2XValue = p2XValue;
   }

   public void setP2YValue(DoubleProperty p2YValue) {
      this.p2YValue = p2YValue;
   }

   public void setP2ZValue(DoubleProperty p2ZValue) {
      this.p2ZValue = p2ZValue;
   }

   public void setP3XValue(DoubleProperty p3XValue) {
      this.p3XValue = p3XValue;
   }

   public void setP3YValue(DoubleProperty p3YValue) {
      this.p3YValue = p3YValue;
   }

   public void setP3ZValue(DoubleProperty p3ZValue) {
      this.p3ZValue = p3ZValue;
   }

   public void setP1Values(ObjectProperty<Point3D> p1Values) {
      this.p1Values = p1Values;
   }

   public void setP2Values(ObjectProperty<Point3D> p2Values) {
      this.p2Values = p2Values;
   }

   public void setP3Values(ObjectProperty<Point3D> p3Values) {
      this.p3Values = p3Values;
   }

   public void setTexScale(DoubleProperty texScale) {
      this.texScale = texScale;
   }

   public void setAnimationInfo(StringProperty animationInfo) {
      this.animationInfo = animationInfo;
   }
}
