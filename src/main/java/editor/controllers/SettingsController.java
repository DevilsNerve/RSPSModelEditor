package editor.controllers;

import com.jfoenix.controls.JFXColorPicker;
import editor.model.texture.TextureAnimationDirection;
import editor.user.UserPreferences;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Slider;

public class SettingsController implements Initializable {
   @FXML
   private JFXColorPicker facesColorPicker;
   @FXML
   private JFXColorPicker verticesColorPicker;
   @FXML
   private JFXColorPicker bgColorPicker;
   @FXML
   private JFXColorPicker gridColorPicker;
   @FXML
   private CheckBox closeOnEsc;
   @FXML
   private CheckBox stagesDraggable;
   @FXML
   private CheckBox depthTestVertices;
   @FXML
   private CheckBox animateTextures;
   @FXML
   private Slider animatingSpeedSlider;
   @FXML
   private ChoiceBox<TextureAnimationDirection> animationDirectionChoiceBox;

   public void initialize(URL location, ResourceBundle resources) {
      this.animationDirectionChoiceBox.getItems().addAll(TextureAnimationDirection.values());
      this.animationDirectionChoiceBox.getSelectionModel().select(TextureAnimationDirection.DOWN);
      this.initBindings();
   }

   private void initBindings() {
      UserPreferences.highlightFacesColor.bind(this.facesColorPicker.valueProperty());
      UserPreferences.highlightVerticesColor.bind(this.verticesColorPicker.valueProperty());
      UserPreferences.backgroundColor.bind(this.bgColorPicker.valueProperty());
      UserPreferences.gridColor.bind(this.gridColorPicker.valueProperty());
      UserPreferences.closeOnEsc.bind(this.closeOnEsc.selectedProperty());
      UserPreferences.stagesDraggable.bind(this.stagesDraggable.selectedProperty());
      UserPreferences.depthTestVertices.bind(this.depthTestVertices.selectedProperty());
      UserPreferences.animateTextures.bind(this.animateTextures.selectedProperty());
      UserPreferences.textureAnimatingSpeed.bind(this.animatingSpeedSlider.valueProperty());
      UserPreferences.textureAnimatingDirection.bind(this.animationDirectionChoiceBox.getSelectionModel().selectedItemProperty());
   }
}
