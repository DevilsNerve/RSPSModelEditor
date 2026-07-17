package editor.controllers;

import com.google.inject.Inject;
import editor.model.SelectedVertexWrapper;
import editor.model.VertexWeight;
import editor.model.mesh.RSMeshGroup;
import editor.rs.Model;
import java.net.URL;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.beans.property.IntegerProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point3D;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.scene.input.MouseButton;

public class WeightController implements Initializable {
   @FXML
   private Spinner<Integer> weightSpinner;
   @FXML
   private Slider weightSlider;
   @FXML
   private ListView<Integer> weightView;
   @FXML
   private ListView<Integer> selectionView;
   @FXML
   private MenuItem removeSelectionItem;
   @FXML
   private MenuItem clearMenuItem;
   private final editor.SharedProperties sharedProperties;
   private IntegerProperty integerProperty;

   @Inject
   public WeightController(editor.SharedProperties sharedProperties) {
      this.sharedProperties = sharedProperties;
   }

   public void initialize(URL location, ResourceBundle resources) {
      this.initListeners();
      this.selectionView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
      this.weightView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
      this.weightView.itemsProperty().bindBidirectional(this.sharedProperties.getWeightProperty());
   }

   private void initListeners() {
      SpinnerValueFactory<Integer> factory = new IntegerSpinnerValueFactory(1, 255, 1);
      this.weightSpinner.setValueFactory(factory);
      this.integerProperty = IntegerProperty.integerProperty(this.weightSpinner.getValueFactory().valueProperty());
      this.weightSlider.valueChangingProperty().addListener((observable, oldValue, newValue) -> {
         if (!newValue) {
            int weight = (int)this.weightSlider.getValue();
            this.integerProperty.set(weight);
         }
      });
      this.weightSpinner.valueProperty().addListener((observable, oldValue, newValue) -> this.weightSlider.setValue(newValue.intValue()));
      this.weightSlider.setOnKeyReleased(x -> {
         int value = (int)this.weightSlider.getValue();
         this.weightSpinner.getValueFactory().setValue(value);
      });
      this.weightSpinner.getValueFactory().valueProperty().addListener((observable, oldValue, weight) -> this.changeWeight(weight));
      this.sharedProperties.getSelectedVertex().addListener((observable, oldValue, selectedVertex) -> this.addSelection(selectedVertex));
      this.weightView.setOnMouseClicked(event -> {
         if (event.getButton() == MouseButton.PRIMARY) {
            RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
            meshGroup.removeNodes("weightvertices");
            this.weightView.getSelectionModel().getSelectedItems().forEach(selectedWeight -> {
               this.weightSpinner.getValueFactory().setValue(selectedWeight);
               this.selectWithWeight(meshGroup, selectedWeight);
            });
         }
      });
      this.clearMenuItem.setOnAction(x -> ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).removeNodes("weightvertices"));
      this.removeSelectionItem.setOnAction(x -> {});
   }

   private void selectWithWeight(RSMeshGroup meshGroup, int selectedWeight) {
      Model model = meshGroup.getModel();
      Set<VertexWeight> weights = new HashSet<>();

      for (int vertex = 0; vertex < model.vertexCount; vertex++) {
         if (model.vertexWeights[vertex] == selectedWeight) {
            weights.add(
               new VertexWeight(
                  vertex,
                  selectedWeight,
                  new Point3D(model.verticesXCoordinate[vertex], model.verticesYCoordinate[vertex], model.verticesZCoordinate[vertex]).multiply(0.03F)
               )
            );
         }
      }

      meshGroup.drawWeights(weights, "weightvertices");
   }

   private void addSelection(SelectedVertexWrapper selectedVertex) {
      if (selectedVertex != null) {
         int vertexIndex = selectedVertex.getVertexIndex();
         Model model = ((RSMeshGroup)this.sharedProperties.getMeshGroup().get()).getModel();
         int weight = model.vertexWeights[vertexIndex];
         this.weightSpinner.getValueFactory().setValue(weight);
         if (!this.selectionView.getItems().contains(weight)) {
            this.selectionView.getItems().add(weight);
         }
      }
   }

   private void changeWeight(int weight) {
      if (this.weightView.getSelectionModel().getSelectedItems().size() <= 1) {
         SelectedVertexWrapper selectedVertex = (SelectedVertexWrapper)this.sharedProperties.getSelectedVertex().get();
         RSMeshGroup meshGroup = (RSMeshGroup)this.sharedProperties.getMeshGroup().get();
         Model model = meshGroup.getModel();
         if (selectedVertex != null) {
            model.vertexWeights[selectedVertex.getVertexIndex()] = weight;
            System.out.println("Edited weight of certain vertex");
         } else {
            int selectedWeight = (Integer)this.weightView.getSelectionModel().getSelectedItem();

            for (int i = 0; i < model.vertexCount; i++) {
               if (model.vertexWeights[i] == selectedWeight) {
                  model.vertexWeights[i] = weight;
               }
            }

            meshGroup.setWeights();
            this.weightView.getSelectionModel().select(weight);
            meshGroup.removeNodes("weightvertices");
            this.selectWithWeight(meshGroup, weight);
            System.out.println("Edited all weights with weight " + selectedWeight + " to " + weight);
            System.out.println(this.weightView.getSelectionModel().getSelectedItem());
         }
      }
   }
}
