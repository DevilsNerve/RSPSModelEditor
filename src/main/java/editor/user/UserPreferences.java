package editor.user;

import editor.model.Hotkey;
import editor.model.texture.TextureAnimationDirection;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public final class UserPreferences {
   public static ObjectProperty<Color> highlightFacesColor = new SimpleObjectProperty(Color.BLUE);
   public static ObjectProperty<Color> highlightVerticesColor = new SimpleObjectProperty(Color.WHITE);
   public static ObjectProperty<Color> backgroundColor = new SimpleObjectProperty(Color.rgb(25, 25, 25));
   public static ObjectProperty<Color> gridColor = new SimpleObjectProperty(Color.BLACK);
   public static ObjectProperty<TextureAnimationDirection> textureAnimatingDirection = new SimpleObjectProperty(TextureAnimationDirection.DOWN);
   public static BooleanProperty closeOnEsc = new SimpleBooleanProperty(true);
   public static BooleanProperty stagesDraggable = new SimpleBooleanProperty(true);
   public static BooleanProperty depthTestVertices = new SimpleBooleanProperty(true);
   public static BooleanProperty animateTextures = new SimpleBooleanProperty(true);
   public static IntegerProperty textureAnimatingSpeed = new SimpleIntegerProperty(2);
   public static Hotkey materialTabHotKey = new Hotkey(KeyCode.M, false, false, false);

   private UserPreferences() {
   }
}
