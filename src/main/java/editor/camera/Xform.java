package editor.camera;

import javafx.scene.Group;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Transform;
import javafx.scene.transform.Translate;

public class Xform extends Group {
   Translate t = new Translate();
   Translate p = new Translate();
   Rotate rx = new Rotate();
   public Rotate ry = new Rotate();
   Rotate rz = new Rotate();
   Scale s = new Scale();

   public Xform() {
      this.rx.setAxis(Rotate.X_AXIS);
      this.ry.setAxis(Rotate.Y_AXIS);
      this.rz.setAxis(Rotate.Z_AXIS);
      this.getTransforms().addAll(new Transform[]{this.t, this.rz, this.ry, this.rx, this.s});
   }
}
