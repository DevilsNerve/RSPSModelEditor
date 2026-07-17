package editor.model;

import org.apache.commons.collections4.queue.CircularFifoQueue;

public class IndexedCircularFifoQueue<T> extends CircularFifoQueue<T> {
   private int index = 0;

   public void setIndex() {
      this.index = this.size();
   }

   public IndexedCircularFifoQueue(int size) {
      super(size);
   }

   public T get(boolean undo) {
      if (this.isEmpty()) {
         return null;
      }

      if (undo) {
         this.index--;
      } else {
         this.index++;
      }

      this.index = Math.max(0, Math.min(this.size(), this.index));
      return (T)super.get(undo ? this.index : this.index - 1);
   }
}
