package editor.randomstuff.newt;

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
import editor.loaders.ModelLoader;
import editor.rs.Model;
import javafx.scene.Group;

public class Canvas implements GLEventListener {
   private float rotateT = 0.0F;
   private Model model;
   private final float SCALE = 72.0F;

   public void setup(Group group) {
      Display jfxNewtDisplay = NewtFactory.createDisplay(null, false);
      Screen screen = NewtFactory.createScreen(jfxNewtDisplay, 0);
      GLCapabilities caps = new GLCapabilities(GLProfile.getMaxFixedFunc(true));
      GLWindow window = GLWindow.create(screen, caps);
      window.addGLEventListener(this);
      NewtCanvasJFX glCanvas = new NewtCanvasJFX(window);
      glCanvas.setWidth(600.0);
      glCanvas.setHeight(360.0);
      Animator animator = new Animator(window);
      animator.setUpdateFPSFrames(3, null);
      animator.start();
      this.model = ModelLoader.loadRawModel(-1);
      group.getChildren().add(glCanvas);
   }

   public void init(GLAutoDrawable glAutoDrawable) {
      GL2 gl = glAutoDrawable.getGL().getGL2();
      gl.glShadeModel(7425);
      gl.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      gl.glEnable(2929);
      gl.glClearDepth(1.0);
      gl.glDepthFunc(515);
      gl.glHint(3152, 4354);
      gl.glEnable(2977);
      gl.glBlendFunc(770, 771);
      gl.glEnable(3042);
      gl.glEnable(2832);
      gl.glEnable(2848);
      gl.glEnable(2903);
      gl.glEnable(3008);
      gl.glEnable(2884);
      gl.glEnable(2903);
      gl.glColorMaterial(1028, 4609);
      gl.glCullFace(1029);
   }

   public void dispose(GLAutoDrawable glAutoDrawable) {
   }

   public void display(GLAutoDrawable glAutoDrawable) {
      GL2 gl = glAutoDrawable.getGL().getGL2();
      gl.glClear(16384);
      gl.glClear(256);
      gl.glLoadIdentity();
      gl.glTranslatef(0.0F, 0.0F, -5.0F);
      gl.glRotatef(this.rotateT, 1.0F, 0.0F, 0.0F);
      gl.glRotatef(this.rotateT, 0.0F, 1.0F, 0.0F);
      gl.glRotatef(this.rotateT, 0.0F, 0.0F, 1.0F);
      this.rotateT += 0.2F;
      this.renderModel(gl);
   }

   private void renderModel(GL2 gl) {
      int numFaces = this.model.triangleCount;
      int[] faceTypes = this.model.triangleInfo;
      int[] faceIndicesA = this.model.faceIndicesA;
      int[] faceIndicesB = this.model.faceIndicesB;
      int[] faceIndicesC = this.model.faceIndicesC;
      int[] verticesX = this.model.verticesXCoordinate;
      int[] verticesY = this.model.verticesYCoordinate;
      int[] verticesZ = this.model.verticesZCoordinate;
      boolean hasAlpha = this.model.triangleAlpha != null;
      boolean hasFaceTypes = faceTypes != null;

      for (int face = 0; face < numFaces; face++) {
         int alpha = hasAlpha ? this.model.triangleAlpha[face] : 0;
         if (alpha != -1) {
            alpha = ~alpha & 0xFF;
            int faceType = hasFaceTypes ? faceTypes[face] & 3 : 0;
            switch (faceType) {
               case 0:
               case 1:
                  int faceA = faceIndicesA[face];
                  int faceB = faceIndicesB[face];
                  int faceC = faceIndicesC[face];
                  int color = this.model.hsbToRGB(this.model.triangleColors[face]);
                  gl.glBegin(4);
                  gl.glColor4ub((byte)(color >> 16), (byte)(color >> 8), (byte)color, (byte)alpha);
                  gl.glVertex3f(verticesX[faceA] / 72.0F, verticesY[faceA] / 72.0F, verticesZ[faceA] / 72.0F);
                  gl.glVertex3f(verticesX[faceB] / 72.0F, verticesY[faceB] / 72.0F, verticesZ[faceB] / 72.0F);
                  gl.glVertex3f(verticesX[faceC] / 72.0F, verticesY[faceC] / 72.0F, verticesZ[faceC] / 72.0F);
                  gl.glEnd();
                  break;
               default:
                  throw new IllegalStateException("Unknown face type=" + faceType);
            }
         }
      }
   }

   public void reshape(GLAutoDrawable glAutoDrawable, int x, int y, int width, int height) {
      GL2 gl = glAutoDrawable.getGL().getGL2();
      float aspect = (float)width / height;
      gl.glMatrixMode(5889);
      gl.glLoadIdentity();
      float fh = 0.5F;
      float fw = 0.5F * aspect;
      gl.glFrustumf(-fw, fw, -0.5F, 0.5F, 1.0F, 1000.0F);
      gl.glMatrixMode(5888);
      gl.glLoadIdentity();
   }
}
