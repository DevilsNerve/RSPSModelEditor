package editor.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.jfoenix.controls.JFXSlider;
import editor.ModelApplication;
import editor.camera.OrbitCamera;
import editor.loaders.Cache;
import editor.loaders.ItemDefinition;
import editor.loaders.NPCDefinition;
import editor.loaders.ObjectDefinition;
import editor.model.EditMode;
import editor.model.Grid3D;
import editor.model.IndexedCircularFifoQueue;
import editor.model.Saveable;
import editor.model.TriangleMaterial;
import editor.model.definition.ConfigDefs;
import editor.model.definition.ItemDefs;
import editor.model.definition.ModelDefs;
import editor.model.definition.NPCDefs;
import editor.model.definition.ObjectDefs;
import editor.model.definition.SeqDefs;
import editor.model.definition.SeqFrameDefs;
import editor.model.definition.SpriteDefs;
import editor.model.definition.TextureDefs;
import editor.model.mesh.RSMeshGroup;
import editor.rs.Model;
import editor.scenes.AnimationStage;
import editor.scenes.SettingsStage;
import editor.scenes.StageManager;
import editor.user.UserPreferences;
import editor.util.Misc;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.Map.Entry;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Border;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.MeshView;
import javafx.stage.DirectoryChooser;
import javafx.util.Callback;
import javafx.util.converter.NumberStringConverter;

@Singleton
public class ModelController implements Initializable {
   private static final boolean searchWithEnter = false;
   @FXML
   private AnchorPane modelPane;
   private MeshView meshView;
   @FXML
   private ListView<Integer> modelView;
   @FXML
   private ColorPicker ambientColorPicker;
   @FXML
   private ColorPicker pointLightColorPicker;
   @FXML
   private Slider pointLightXSlider;
   @FXML
   private Slider pointLightYSlider;
   @FXML
   private Slider pointLightZSlider;
   @FXML
   private Slider pointLightConstantAttenuation;
   @FXML
   private Slider pointLightLinearAttenuation;
   @FXML
   private Slider pointLightQuadraticAttenuation;
   @FXML
   private CheckBox wireframeCheckBox;
   @FXML
   private CheckBox displayVerticesCheckBox;
   @FXML
   private CheckBox displayEdgesCheckBox;
   @FXML
   private CheckBox editingCoordsBox;
   @FXML
   private CheckBox editingParticlesBox;
   @FXML
   private VBox mainVBox;
   private Group scene;
   private Model viewedModel;
   @FXML
   private AnchorPane mainPane;
   @FXML
   private TitledPane preferencesPane;
   @FXML
   private TitledPane animationPane;
   @FXML
   private ListView<TriangleMaterial> materialView;
   @FXML
   private TextField searchField;
   @FXML
   private TextField newIdField;
   @FXML
   private TextField particleIndexField;
   @FXML
   private RadioButton paintModeButton;
   @FXML
   private RadioButton selectionModeButton;
   @FXML
   private RadioButton pickingModeButton;
   @FXML
   private MenuItem loadCacheMenuItem;
   @FXML
   private MenuItem settingsMenuItem;
   @FXML
   private MenuItem saveMenuItem;
   @FXML
   private ChoiceBox<String> searchTypeBox;
   @FXML
   private JFXSlider scaleSlider;
   @FXML
   private Label animationInfoLabel;
   private final editor.SharedProperties sharedProperties;
   private RSMeshGroup meshGroup;
   private List<RSMeshGroup> viewedMeshes;
   private final TextureDefs textureDefs;
   private final StageManager stageManager;
   private final ItemDefs itemDefs;
   private final NPCDefs npcDefs;
   private final ObjectDefs objectDefs;
   private final ModelDefs modelDefs;
   private final Callback<ListView<TriangleMaterial>, ListCell<TriangleMaterial>> materialFactory;
   private ToggleGroup toggleGroup;
   private final SeqDefs seqDefs;
   private final SeqFrameDefs seqFrameDefs;
   private final Cache cache;
   private final SpriteDefs spriteDefs;
   private final Map<Integer, RSMeshGroup> cachedMeshes = new LinkedHashMap<Integer, RSMeshGroup>() {
      @Override
      protected boolean removeEldestEntry(Entry eldest) {
         return this.size() > 5;
      }
   };
   private final ObservableList<Integer> items = FXCollections.observableArrayList();
   private final boolean saveToCache = true;
   private double startX = -1.0;
   private double startY = -1.0;
   private double endX = -1.0;
   private double endY = -1.0;
   private SubScene subScene;
   private final ConfigDefs configDefs;
   private OrbitCamera orbitCamera;

   @Inject
   public ModelController(
      StageManager stageManager,
      ItemDefs itemDefs,
      NPCDefs npcDefs,
      ObjectDefs objectDefs,
      TextureDefs textureDefs,
      ModelDefs modelDefs,
      @Named("materialCellFactory") Callback<ListView<TriangleMaterial>, ListCell<TriangleMaterial>> materialFactory,
      editor.SharedProperties sharedProperties,
      ChoiceBox<String> searchTypeBox,
      SeqDefs seqDefs,
      SeqFrameDefs seqFrameDefs,
      Cache cache,
      SpriteDefs spriteDefs,
      ConfigDefs configDefs
   ) {
      this.stageManager = stageManager;
      this.itemDefs = itemDefs;
      this.npcDefs = npcDefs;
      this.objectDefs = objectDefs;
      this.textureDefs = textureDefs;
      this.modelDefs = modelDefs;
      this.materialFactory = materialFactory;
      this.sharedProperties = sharedProperties;
      this.searchTypeBox = searchTypeBox;
      this.seqDefs = seqDefs;
      this.seqFrameDefs = seqFrameDefs;
      this.cache = cache;
      this.spriteDefs = spriteDefs;
      this.configDefs = configDefs;
   }

   public void initialize(URL var1, ResourceBundle var2) {
      System.err.println("Sprite defs = " + this.spriteDefs);
      this.items.addAll(this.modelDefs.getDefinitions().keySet());
      this.modelView.getItems().addAll(this.items);
      this.initScene(9638);
      this.sharedProperties.getTexturedFaces().set(this.viewedModel.vertexCount - 1);
      this.materialView.setCellFactory(this.materialFactory);
      this.toggleGroup = new ToggleGroup();
      this.toggleGroup.getToggles().addAll(new Toggle[]{this.paintModeButton, this.selectionModeButton, this.pickingModeButton});
      this.initListeners();
      this.initBindings();
      SettingsStage var3 = new SettingsStage();
      var3.setBorder(Border.EMPTY);
      this.preferencesPane.setContent(var3);
      AnimationStage var4 = new AnimationStage();
      var4.setBorder(Border.EMPTY);
      this.animationPane.setContent(var4);
   }

   private void undo() {
      IndexedCircularFifoQueue<Saveable> savedMeshes = this.meshGroup.getSavedMeshes();
      Saveable savedMesh = savedMeshes.get(true);
      if (savedMesh != null) {
         savedMesh.reset(this.sharedProperties, false);
      }
   }

   private void redo() {
      IndexedCircularFifoQueue<Saveable> savedMeshes = this.meshGroup.getSavedMeshes();
      Saveable savedMesh = savedMeshes.get(false);
      if (savedMesh != null) {
         savedMesh.reset(this.sharedProperties, true);
      }
   }

   private void initListeners() {
      this.modelView.setOnMouseClicked(x -> this.selectModel());
      this.sharedProperties.getSelectedMaterial().addListener((observable, oldValue, newValue) -> this.materialView.getSelectionModel().select(newValue));
      this.displayEdgesCheckBox.setOnMouseClicked(x -> {});
      this.loadCacheMenuItem.setOnAction(x -> this.chooseCache());
      this.settingsMenuItem.setOnAction(x -> {
         this.preferencesPane.setExpanded(true);
         this.preferencesPane.requestFocus();
      });
      this.saveMenuItem.setOnAction(x -> this.saveModel());
      this.modelPane.setOnMousePressed(x -> this.modelPane.requestFocus());
      this.mainPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
         if (Misc.hotkeyPressed(event, UserPreferences.materialTabHotKey)) {
            if (this.searchField.isFocused()) {
               return;
            }

            this.stageManager.switchVisibility("selectionstage");
         }

         if (event.getCode() == KeyCode.W) {
            if (this.searchField.isFocused()) {
               return;
            }

            this.stageManager.switchVisibility("weightstage");
         }

         if (event.getCode() == KeyCode.V) {
            if (this.searchField.isFocused()) {
               return;
            }

            this.stageManager.switchVisibility("animationviewerstage");
         }

         if (event.getCode() == KeyCode.N) {
            if (this.searchField.isFocused()) {
               return;
            }

            this.stageManager.switchVisibility("mappingstage");
         }

         if (event.isControlDown() && event.getCode() == KeyCode.Z) {
            this.undo();
         }

         if (event.isControlDown() && event.getCode() == KeyCode.Y) {
            this.redo();
         }
      });
      this.materialView.setOnMouseClicked(mouseEvent -> {
         this.sharedProperties.getSelectedMaterial().set((TriangleMaterial)this.materialView.getSelectionModel().getSelectedItem());
         if (mouseEvent.getClickCount() == 2) {
            this.stageManager.switchVisibility("materialstage");
         }
      });
      this.searchField.setOnKeyReleased(x -> this.filterItems(this.searchField.getText()));
      this.searchTypeBox.valueProperty().addListener((observable, oldValue, newValue) -> this.filterItems(this.searchField.getText()));
      this.modelPane.setOnDragOver(event -> {
         if (event.getGestureSource() != this.modelPane && event.getDragboard().hasFiles()) {
            event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
         }

         event.consume();
      });
      this.modelPane.setOnDragDropped(event -> {
         Dragboard db = event.getDragboard();
         boolean success = false;
         if (db.hasFiles()) {
            success = true;
         }

         event.setDropCompleted(success);
         String path = ((File)db.getFiles().get(0)).getAbsolutePath();
         this.initScene(this.modelDefs.loadRawModel(path));
         event.consume();
      });
   }

   private void chooseCache() {
      DirectoryChooser chooser = new DirectoryChooser();
      chooser.setTitle("Choose cache directory");
      File currentDirectory = Cache.cachePath == null ? null : new File(Cache.cachePath);
      if (currentDirectory != null && currentDirectory.isDirectory()) {
         chooser.setInitialDirectory(currentDirectory);
      }

      File selectedDirectory = chooser.showDialog(ModelApplication.primaryStage);
      if (selectedDirectory == null) {
         return;
      }

      if (!this.looksLikeCache(selectedDirectory)) {
         this.showAlert(
            Alert.AlertType.ERROR,
            "Invalid cache directory",
            "That folder does not contain a supported cache.",
            "Choose a folder containing main_file_cache.dat or main_file_cache.dat2."
         );
         return;
      }

      String selectedPath = this.canonicalPath(selectedDirectory);
      String currentPath = currentDirectory == null ? "" : this.canonicalPath(currentDirectory);
      if (selectedPath.equalsIgnoreCase(currentPath)) {
         StartWindowController.rememberCachePath(selectedPath);
         this.showAlert(
            Alert.AlertType.INFORMATION,
            "Cache already loaded",
            "The editor is already using that cache.",
            selectedPath
         );
         return;
      }

      try {
         ModelApplication.reloadWithCache(selectedPath);
         StartWindowController.rememberCachePath(selectedPath);
      } catch (RuntimeException | Error error) {
         error.printStackTrace();
         this.showAlert(
            Alert.AlertType.ERROR,
            "Could not load cache",
            "The selected cache could not be opened.",
            this.describe(error)
         );
      }
   }

   private void saveModel() {
      try {
         if (this.meshGroup == null || this.viewedModel == null) {
            throw new IllegalStateException("No model is currently loaded.");
         }

         String requestedId = this.newIdField.getText() == null ? "" : this.newIdField.getText().trim();
         int targetId;
         if (requestedId.isEmpty()) {
            targetId = this.viewedModel.getModelId();
         } else {
            try {
               targetId = Integer.parseInt(requestedId);
            } catch (NumberFormatException error) {
               throw new IllegalArgumentException("Model ID must be a whole number from 0 to 2147483647.", error);
            }
         }

         if (targetId < 0) {
            throw new IllegalArgumentException("Enter a non-negative model ID before saving this model.");
         }

         File backupDirectory = new File("savedmodels");
         if (!backupDirectory.isDirectory() && !backupDirectory.mkdirs()) {
            throw new IllegalStateException("Could not create the backup folder: " + backupDirectory.getAbsolutePath());
         }

         byte[] encoded = this.meshGroup.calculateAndEncode(String.valueOf(targetId));
         int cacheIndex = this.cache.isOsrs() ? 7 : 1;
         if (this.cache.getIndex(cacheIndex) == null) {
            throw new IllegalStateException("The model cache index " + cacheIndex + " is missing.");
         }

         this.cache.getCache().put(cacheIndex, targetId, encoded);
         if (!this.cache.getIndex(cacheIndex).update()) {
            throw new IllegalStateException("The cache library did not finish writing model " + targetId + ".");
         }

         this.showAlert(
            Alert.AlertType.INFORMATION,
            "Model saved",
            "Model " + targetId + " was saved to cache index " + cacheIndex + ".",
            "Cache: " + Cache.cachePath + System.lineSeparator() + "Backup: " + new File(backupDirectory, targetId + ".dat").getAbsolutePath()
         );
      } catch (RuntimeException | Error error) {
         error.printStackTrace();
         this.showAlert(Alert.AlertType.ERROR, "Could not save model", "The model was not saved.", this.describe(error));
      }
   }

   private boolean looksLikeCache(File directory) {
      return new File(directory, "main_file_cache.dat").isFile() || new File(directory, "main_file_cache.dat2").isFile();
   }

   private String canonicalPath(File directory) {
      try {
         return directory.getCanonicalPath();
      } catch (IOException error) {
         return directory.getAbsolutePath();
      }
   }

   private String describe(Throwable error) {
      Throwable current = error;
      while (current.getCause() != null && (current.getMessage() == null || current.getMessage().isBlank())) {
         current = current.getCause();
      }
      String message = current.getMessage();
      return message == null || message.isBlank() ? current.getClass().getSimpleName() : message;
   }

   private void showAlert(Alert.AlertType type, String title, String header, String content) {
      Alert alert = new Alert(type);
      if (ModelApplication.primaryStage != null && ModelApplication.primaryStage.isShowing()) {
         alert.initOwner(ModelApplication.primaryStage);
      }
      alert.setTitle(title);
      alert.setHeaderText(header);
      alert.setContentText(content);
      alert.showAndWait();
   }

   public void dispose() {
      Set<RSMeshGroup> groups = new HashSet<>(this.cachedMeshes.values());
      if (this.meshGroup != null) {
         groups.add(this.meshGroup);
      }
      groups.forEach(RSMeshGroup::cleanup);
      this.cachedMeshes.clear();
      this.sharedProperties.cleanup();
   }

   private void filterItems(String input) {
      String query = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
      String searchType = this.searchTypeBox.getValue();
      Set<Integer> matchingModelIds = new HashSet<>();

      if (!query.isEmpty() && searchType != null) {
         switch (searchType) {
            case "Item Search":
               for (ItemDefinition definition : this.itemDefs.getDefinitions()) {
                  if (definition != null && definition.getName() != null && definition.getName().toLowerCase(Locale.ROOT).contains(query)) {
                     if (definition.getInventoryModelId() > 0) {
                        matchingModelIds.add(definition.getInventoryModelId());
                     }
                     if (definition.getMaleEquipModelId() > 0) {
                        matchingModelIds.add(definition.getMaleEquipModelId());
                     }
                     if (definition.getFemaleEquipModelId() > 0) {
                        matchingModelIds.add(definition.getFemaleEquipModelId());
                     }
                  }
               }
               break;
            case "Object Search":
               for (ObjectDefinition definition : this.objectDefs.getDefinitions()) {
                  if (definition != null && definition.getName() != null && definition.getName().toLowerCase(Locale.ROOT).contains(query)) {
                     int[] modelIds = definition.getModelIds();
                     if (modelIds != null) {
                        Arrays.stream(modelIds).forEach(matchingModelIds::add);
                     }
                  }
               }
               break;
            case "NPC Search":
               for (NPCDefinition definition : this.npcDefs.getDefinitions()) {
                  if (definition != null && definition.getName() != null && definition.getName().toLowerCase(Locale.ROOT).contains(query)) {
                     int[] modelIds = definition.getModelIds();
                     if (modelIds != null) {
                        Arrays.stream(modelIds).forEach(matchingModelIds::add);
                     }
                  }
               }
               break;
            default:
               break;
         }
      }

      FilteredList<Integer> filteredData = new FilteredList<>(this.items, id -> {
         if (query.isEmpty()) {
            return true;
         }
         if ("ID Search".equalsIgnoreCase(searchType)) {
            return String.valueOf(id).startsWith(query);
         }
         return matchingModelIds.contains(id);
      });
      this.modelView.setItems(filteredData);
   }

   private void initBindings() {
      this.sharedProperties.getWireframeProperty().bind(this.wireframeCheckBox.selectedProperty());
      this.sharedProperties.getDisplayVerticesProperty().bind(this.displayVerticesCheckBox.selectedProperty());
      this.sharedProperties.getDisplayEdgesProperty().bind(this.displayEdgesCheckBox.selectedProperty());
      this.sharedProperties.getMaterialProperty().bind(this.materialView.itemsProperty());
      ObjectBinding<EditMode> editModeBinding = Bindings.createObjectBinding(() -> {
         if (this.paintModeButton.isSelected()) {
            return EditMode.PAINTING;
         } else {
            return this.selectionModeButton.isSelected() ? EditMode.TRIANGLE_PICKING : EditMode.VERTEX_PICKING;
         }
      }, new Observable[]{this.paintModeButton.selectedProperty(), this.selectionModeButton.selectedProperty()});
      this.sharedProperties.getEditModeProperty().bind(editModeBinding);
      this.sharedProperties.getEditingCoordsProperty().bind(this.editingCoordsBox.selectedProperty());
      this.sharedProperties.getEditingParticlesProperty().bind(this.editingParticlesBox.selectedProperty());
      Bindings.bindBidirectional(this.particleIndexField.textProperty(), this.sharedProperties.getParticleIndexProperty(), new NumberStringConverter());
      this.animationInfoLabel.textProperty().bindBidirectional(this.sharedProperties.getAnimationInfo());
      this.sharedProperties.getTexScale().bind(this.scaleSlider.valueProperty());
   }

   private void selectModel() {
      if (this.modelView.getSelectionModel().getSelectedItem() != null) {
         int id = (Integer)this.modelView.getSelectionModel().getSelectedItem();
         this.initScene(id);
      }
   }

   public void initScene(int id) {
      this.modelPane.getChildren().clear();
      this.sharedProperties.cleanup();
      this.cachedMeshes.values().forEach(RSMeshGroup::cleanup);
      this.cachedMeshes.clear();
      if (editor.ModelApplication.loadRaw) {
         this.viewedModel = this.modelDefs.loadRawModel(ModelDefs.rawFolderLocation + "/" + id + ".dat");
      } else {
         this.viewedModel = this.modelDefs.loadModel(id);
      }

      this.sharedProperties.getTexturedFaces().set(this.viewedModel.vertexCount - 1);
      this.meshGroup = this.cachedMeshes
         .compute(
            id,
            (k, v) -> {
               if (v == null) {
                  RSMeshGroup meshGroup = new RSMeshGroup(
                     this.viewedModel,
                     this.textureDefs.getDefinitions(),
                     this.sharedProperties,
                     this.stageManager,
                     this.seqDefs,
                     this.seqFrameDefs,
                     this.npcDefs
                  );
                  meshGroup.buildMeshes();
                  return meshGroup;
               } else {
                  return (RSMeshGroup)v;
               }
            }
         );
      this.meshGroup.setAnimationBinding();
      this.scene = this.buildScene();
      Group grid = new Grid3D().create(48.0F, 1.25F);
      this.scene.getChildren().add(grid);
      this.subScene = this.createScene3D();
      this.scene.getChildren().add(new AmbientLight(Color.WHITE));
      this.modelPane.getChildren().addAll(new Node[]{this.subScene});
      this.meshGroup.setSortedMaterials();
      this.materialView.itemsProperty().bind(this.sharedProperties.getSortedMaterialsProperty());
      this.meshGroup.setScene(this.scene);
      this.meshGroup.setCamera(this.orbitCamera);
      this.sharedProperties.getMeshGroup().set(this.meshGroup);
      this.meshGroup.setWeights();
      this.meshGroup.drawAllTriangleVertices();
      System.out.println("Loaded: " + Arrays.toString(this.viewedModel.trianglePriorities));
   }

   private void initScene(Model model) {
      this.modelPane.getChildren().clear();
      this.viewedModel = model;
      this.sharedProperties.getTexturedFaces().set(this.viewedModel.vertexCount - 1);
      this.meshGroup = new RSMeshGroup(
         this.viewedModel, this.textureDefs.getDefinitions(), this.sharedProperties, this.stageManager, this.seqDefs, this.seqFrameDefs, this.npcDefs
      );
      this.meshGroup.buildMeshes();
      this.meshGroup.setAnimationBinding();
      this.scene = this.buildScene();
      Group grid = new Grid3D().create(48.0F, 1.25F);
      this.scene.getChildren().add(grid);
      this.subScene = this.createScene3D();
      this.scene.getChildren().add(new AmbientLight(Color.WHITE));
      this.modelPane.getChildren().addAll(new Node[]{this.subScene});
      this.meshGroup.setSortedMaterials();
      this.materialView.itemsProperty().bind(this.sharedProperties.getSortedMaterialsProperty());
      this.meshGroup.setScene(this.scene);
      this.meshGroup.setCamera(this.orbitCamera);
      this.sharedProperties.getMeshGroup().set(this.meshGroup);
      this.meshGroup.setWeights();
      this.meshGroup.drawAllTriangleVertices();
   }

   private Group buildScene() {
      Group group = new Group();
      if (RSMeshGroup.debug) {
         group.getChildren().add(this.meshGroup.getMeshView());
      } else {
         group.getChildren().addAll(this.meshGroup.getMeshes().values());
      }

      return group;
   }

   private void setupSceneLighting(Group scene) {
      AmbientLight ambient = new AmbientLight(Color.BLUE);
      ambient.colorProperty().bind(this.ambientColorPicker.valueProperty());
      PointLight pointLight = new PointLight(Color.WHITE);
      pointLight.colorProperty().bind(this.pointLightColorPicker.valueProperty());
      pointLight.translateXProperty().bind(this.pointLightXSlider.valueProperty());
      pointLight.translateYProperty().bind(this.pointLightYSlider.valueProperty());
      pointLight.translateZProperty().bind(this.pointLightZSlider.valueProperty());
      pointLight.constantAttenuationProperty().bind(this.pointLightConstantAttenuation.valueProperty());
      pointLight.linearAttenuationProperty().bind(this.pointLightLinearAttenuation.valueProperty());
      pointLight.quadraticAttenuationProperty().bind(this.pointLightQuadraticAttenuation.valueProperty());
      scene.getChildren().addAll(new Node[]{ambient, pointLight});
   }

   private SubScene createScene3D() {
      SubScene scene3d = new SubScene(this.scene, 963.0, 794.0, true, SceneAntialiasing.BALANCED);
      scene3d.fillProperty().bind(UserPreferences.backgroundColor);
      this.orbitCamera = new OrbitCamera(scene3d, this.scene);
      return scene3d;
   }
}
