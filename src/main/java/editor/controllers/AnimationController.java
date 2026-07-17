package editor.controllers;

import com.google.inject.Inject;
import editor.animation.ModelType;
import editor.model.mesh.RSMeshGroup;
import editor.rs.Model;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;

public class AnimationController implements Initializable {
   @FXML
   private ChoiceBox<ModelType> modelPartChoiceBox;
   @FXML
   private Button animateButton;
   private final editor.SharedProperties sharedProperties;

   @Inject
   public AnimationController(editor.SharedProperties sharedProperties) {
      this.sharedProperties = sharedProperties;
   }

   public void initialize(URL location, ResourceBundle resources) {
      this.modelPartChoiceBox.getItems().addAll(ModelType.values());
      this.animateButton.setOnMouseClicked(x -> {
         ModelType type = (ModelType)this.modelPartChoiceBox.getValue();
         int weight = type.getWeight();
         Model model = ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).getModel();
         if (model.vertexWeights == null) {
            model.vertexWeights = new int[model.vertexCount];
         }

         for (int i = 0; i < model.vertexCount; i++) {
            model.vertexWeights[i] = model.verticesXCoordinate[i] < 0 ? weight - 1 : weight;
         }

         ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).setWeights();
      });
   }
}
