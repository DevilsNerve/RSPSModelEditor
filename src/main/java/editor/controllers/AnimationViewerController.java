package editor.controllers;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.jfoenix.controls.JFXSlider;
import editor.loaders.Definition;
import editor.loaders.NPCDefinition;
import editor.model.definition.DefinitionType;
import editor.model.definition.ItemDefs;
import editor.model.definition.NPCDefs;
import editor.model.definition.ObjectDefs;
import editor.model.definition.SeqDefs;
import editor.model.mesh.RSMeshGroup;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.util.Callback;

public class AnimationViewerController implements Initializable {
   @FXML
   private ListView<Definition> definitionView;
   @FXML
   private ListView<Integer> idsView;
   @FXML
   private ChoiceBox<DefinitionType> typeChoiceBox;
   @FXML
   private TextField definitionSearchField;
   @FXML
   private TextField idSearchField;
   @FXML
   private JFXSlider fpsSlider;
   private final SeqDefs seqDefs;
   private final editor.SharedProperties sharedProperties;
   private final ItemDefs itemDefs;
   private final NPCDefs npcDefs;
   private final ObjectDefs objectDefs;
   private final Callback<ListView<Definition>, ListCell<Definition>> definitionFactory;
   private final ModelController modelController;

   @Inject
   public AnimationViewerController(
      SeqDefs seqDefs,
      ItemDefs itemDefs,
      NPCDefs npcDefs,
      ObjectDefs objectDefs,
      editor.SharedProperties sharedProperties,
      @Named("definitionCellFactory") Callback<ListView<Definition>, ListCell<Definition>> definitionFactory,
      ModelController modelController
   ) {
      this.seqDefs = seqDefs;
      this.sharedProperties = sharedProperties;
      this.itemDefs = itemDefs;
      this.npcDefs = npcDefs;
      this.objectDefs = objectDefs;
      this.definitionFactory = definitionFactory;
      this.modelController = modelController;
      System.out.println(modelController);
   }

   public void initialize(URL location, ResourceBundle resources) {
      this.typeChoiceBox.getItems().addAll(DefinitionType.values());
      this.idsView.getItems().addAll(IntStream.range(0, this.seqDefs.getDefinitions().length).boxed().collect(Collectors.toList()));
      this.initCellFactories();
      this.initListeners();
      this.initBindings();
   }

   private void initCellFactories() {
      this.definitionView.setCellFactory(this.definitionFactory);
   }

   private void initListeners() {
      this.idsView.setOnMouseClicked(event -> {
         int id = (Integer)this.idsView.getSelectionModel().getSelectedItem();
         ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).animate(id);
      });
      this.typeChoiceBox.setOnAction(action -> {
         DefinitionType selected = (DefinitionType)this.typeChoiceBox.getSelectionModel().getSelectedItem();
         switch (selected) {
            case ITEM:
               this.definitionView.getItems().setAll(this.itemDefs.getDefinitions());
               break;
            case NPC:
               this.definitionView.getItems().setAll(this.npcDefs.getDefinitions());
               break;
            case OBJECT:
               this.definitionView.getItems().setAll(this.objectDefs.getDefinitions());
         }
      });
      this.definitionView.setOnMouseClicked(event -> {
         Definition selected = (Definition)this.definitionView.getSelectionModel().getSelectedItem();
         Definition def$temp = selected;
         if (def$temp instanceof NPCDefinition) {
            NPCDefinition def = (NPCDefinition)def$temp;
            this.modelController.initScene(def.getModelIds()[0]);
            ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).animate(def.getWalkAnim());
         }
      });
   }

   private void initBindings() {
      this.sharedProperties.getAnimationFPS().bind(this.fpsSlider.valueProperty());
   }
}
