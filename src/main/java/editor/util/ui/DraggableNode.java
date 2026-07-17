package editor.util.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;

public class DraggableNode {
   public enum Event {
      None,
      DragStart,
      Drag,
      DragEnd;
   }

   public interface Interface {
      DraggableNode.Nature getDraggableNature();
   }

   public interface Listener {
      void accept(DraggableNode.Nature var1, DraggableNode.Event var2);
   }

   public static final class Nature implements EventHandler<MouseEvent> {
      private double lastMouseX = 0.0;
      private double lastMouseY = 0.0;
      private boolean dragging = false;
      private final boolean enabled = true;
      private final Node eventNode;
      private final List<Node> dragNodes = new ArrayList<>();
      private final List<DraggableNode.Listener> dragListeners = new ArrayList<>();

      public Nature(Node node) {
         this(node, node);
      }

      public Nature(Node eventNode, Node... dragNodes) {
         this.eventNode = eventNode;
         this.dragNodes.addAll(Arrays.asList(dragNodes));
         this.eventNode.addEventHandler(MouseEvent.ANY, this);
      }

      public final boolean addDraggedNode(Node node) {
         return !this.dragNodes.contains(node) ? this.dragNodes.add(node) : false;
      }

      public final boolean addListener(DraggableNode.Listener listener) {
         return this.dragListeners.add(listener);
      }

      public final void detatch() {
         this.eventNode.removeEventFilter(MouseEvent.ANY, this);
      }

      public final List<Node> getDragNodes() {
         return new ArrayList<>(this.dragNodes);
      }

      public final Node getEventNode() {
         return this.eventNode;
      }

      public final void handle(MouseEvent event) {
         if (MouseEvent.MOUSE_PRESSED == event.getEventType()) {
            Objects.requireNonNull(this);
            if (this.eventNode.contains(event.getX(), event.getY())) {
               this.lastMouseX = event.getSceneX();
               this.lastMouseY = event.getSceneY();
               event.consume();
            }
         } else if (MouseEvent.MOUSE_DRAGGED == event.getEventType()) {
            if (!this.dragging) {
               this.dragging = true;

               for (DraggableNode.Listener listener : this.dragListeners) {
                  listener.accept(this, DraggableNode.Event.DragStart);
               }
            }

            if (this.dragging) {
               double deltaX = event.getSceneX() - this.lastMouseX;
               double deltaY = event.getSceneY() - this.lastMouseY;

               for (Node dragNode : this.dragNodes) {
                  double initialTranslateX = dragNode.getTranslateX();
                  double initialTranslateY = dragNode.getTranslateY();
                  dragNode.setTranslateX(initialTranslateX + deltaX);
                  dragNode.setTranslateY(initialTranslateY + deltaY);
               }

               this.lastMouseX = event.getSceneX();
               this.lastMouseY = event.getSceneY();
               event.consume();

               for (DraggableNode.Listener listener : this.dragListeners) {
                  listener.accept(this, DraggableNode.Event.Drag);
               }
            }
         } else if (MouseEvent.MOUSE_RELEASED == event.getEventType() && this.dragging) {
            event.consume();
            this.dragging = false;

            for (DraggableNode.Listener listener : this.dragListeners) {
               listener.accept(this, DraggableNode.Event.DragEnd);
            }
         }
      }

      public final boolean removeDraggedNode(Node node) {
         return this.dragNodes.remove(node);
      }

      public final boolean removeListener(DraggableNode.Listener listener) {
         return this.dragListeners.remove(listener);
      }

      public final void setLastMouse(double lastMouseX, double lastMouseY) {
         this.lastMouseX = lastMouseX;
         this.lastMouseY = lastMouseY;
      }
   }
}
