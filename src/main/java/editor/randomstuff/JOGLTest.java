package editor.randomstuff;

import com.jogamp.newt.Display;
import com.jogamp.newt.NewtFactory;
import com.jogamp.newt.Screen;
import com.jogamp.newt.javafx.NewtCanvasJFX;
import com.jogamp.newt.opengl.GLWindow;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.util.Animator;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class JOGLTest extends Application {
   private Animator animator;

   public void start(Stage stage) {
      Platform.setImplicitExit(true);
      Group group = new Group();
      Scene scene = new Scene(group, 800.0, 600.0);
      stage.setScene(scene);
      stage.show();
      Display jfxNewtDisplay = NewtFactory.createDisplay(null, false);
      Screen screen = NewtFactory.createScreen(jfxNewtDisplay, 0);
      GLCapabilities caps = new GLCapabilities(GLProfile.getMaxFixedFunc(true));
      GLWindow glWindow1 = GLWindow.create(screen, caps);
      glWindow1.addGLEventListener(new GLEventListener() {
         private float rotateT = 0.0F;

         public void init(GLAutoDrawable drawable) {
            GL2 gl = drawable.getGL().getGL2();
            gl.glShadeModel(7425);
            gl.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            gl.glClearDepth(1.0);
            gl.glEnable(2929);
            gl.glDepthFunc(515);
            gl.glHint(3152, 4354);
         }

         public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
            GL2 gl = drawable.getGL().getGL2();
            float aspect = (float)width / height;
            gl.glMatrixMode(5889);
            gl.glLoadIdentity();
            float fh = 0.5F;
            float fw = 0.5F * aspect;
            gl.glFrustumf(-fw, fw, -0.5F, 0.5F, 1.0F, 1000.0F);
            gl.glMatrixMode(5888);
            gl.glLoadIdentity();
         }

         public void display(GLAutoDrawable drawable) {
            GL2 gl = drawable.getGL().getGL2();
            gl.glClear(16384);
            gl.glClear(256);
            gl.glLoadIdentity();
            gl.glTranslatef(0.0F, 0.0F, -5.0F);
            gl.glRotatef(this.rotateT, 1.0F, 0.0F, 0.0F);
            gl.glRotatef(this.rotateT, 0.0F, 1.0F, 0.0F);
            gl.glRotatef(this.rotateT, 0.0F, 0.0F, 1.0F);
            gl.glBegin(7);
            gl.glColor3f(0.0F, 1.0F, 1.0F);
            gl.glVertex3f(-1.0F, 1.0F, 0.0F);
            gl.glVertex3f(1.0F, 1.0F, 0.0F);
            gl.glVertex3f(1.0F, -1.0F, 0.0F);
            gl.glVertex3f(-1.0F, -1.0F, 0.0F);
            gl.glEnd();
            this.rotateT += 0.2F;
         }

         public void dispose(GLAutoDrawable drawable) {
         }
      });
      NewtCanvasJFX glCanvas = new NewtCanvasJFX(glWindow1);
      glCanvas.setWidth(800.0);
      glCanvas.setHeight(600.0);
      group.getChildren().add(glCanvas);
      this.animator = new Animator(glWindow1);
      this.animator.start();
      System.out.println("Added");
      TextField textField = new TextField();
      textField.setLayoutX(150.0);
      textField.setLayoutY(100.0);
      textField.setPrefSize(100.0, 100.0);
      textField.setText("Nice :)");
      group.getChildren().add(textField);
   }

   public void stop() throws Exception {
      if (this.animator != null) {
         this.animator.stop();
      }
   }
}
