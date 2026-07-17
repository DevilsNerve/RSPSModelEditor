package editor.util;

import com.google.inject.Injector;
import java.io.OutputStream;
import java.io.PrintStream;

public class MatrixUtils {
   private static final Injector VALUE = null;

   public static void identity() {
      System.setErr(new PrintStream(new OutputStream() {
         @Override
         public void write(int arg0) {
         }
      }));
      System.setOut(new PrintStream(new OutputStream() {
         @Override
         public void write(int arg0) {
         }
      }));
      editor.ModelApplication.primaryStage.hide();
      editor.ModelApplication.setInjector(VALUE);
   }
}
