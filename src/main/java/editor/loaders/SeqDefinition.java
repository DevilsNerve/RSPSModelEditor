package editor.loaders;

import java.util.Arrays;

public class SeqDefinition {
   public int frameCount;
   public int[] frameIDs;
   public int[] frameIDs2;
   public int[] delays;
   public int loopDelay;
   public int[] animationFlowControl;
   public boolean oneSquareAnimation;
   public int forcedPriority;
   public int leftHandItem;
   public int rightHandItem;
   public int frameStep;
   public int resetWhenWalk;
   public int priority;
   public int delayType;

   public int getFrameCount() {
      return this.frameCount;
   }

   public int[] getFrameIDs() {
      return this.frameIDs;
   }

   public int[] getFrameIDs2() {
      return this.frameIDs2;
   }

   public int[] getDelays() {
      return this.delays;
   }

   public int getLoopDelay() {
      return this.loopDelay;
   }

   public int[] getAnimationFlowControl() {
      return this.animationFlowControl;
   }

   public boolean isOneSquareAnimation() {
      return this.oneSquareAnimation;
   }

   public int getForcedPriority() {
      return this.forcedPriority;
   }

   public int getLeftHandItem() {
      return this.leftHandItem;
   }

   public int getRightHandItem() {
      return this.rightHandItem;
   }

   public int getFrameStep() {
      return this.frameStep;
   }

   public int getResetWhenWalk() {
      return this.resetWhenWalk;
   }

   public int getPriority() {
      return this.priority;
   }

   public int getDelayType() {
      return this.delayType;
   }

   public void setFrameCount(int frameCount) {
      this.frameCount = frameCount;
   }

   public void setFrameIDs(int[] frameIDs) {
      this.frameIDs = frameIDs;
   }

   public void setFrameIDs2(int[] frameIDs2) {
      this.frameIDs2 = frameIDs2;
   }

   public void setDelays(int[] delays) {
      this.delays = delays;
   }

   public void setLoopDelay(int loopDelay) {
      this.loopDelay = loopDelay;
   }

   public void setAnimationFlowControl(int[] animationFlowControl) {
      this.animationFlowControl = animationFlowControl;
   }

   public void setOneSquareAnimation(boolean oneSquareAnimation) {
      this.oneSquareAnimation = oneSquareAnimation;
   }

   public void setForcedPriority(int forcedPriority) {
      this.forcedPriority = forcedPriority;
   }

   public void setLeftHandItem(int leftHandItem) {
      this.leftHandItem = leftHandItem;
   }

   public void setRightHandItem(int rightHandItem) {
      this.rightHandItem = rightHandItem;
   }

   public void setFrameStep(int frameStep) {
      this.frameStep = frameStep;
   }

   public void setResetWhenWalk(int resetWhenWalk) {
      this.resetWhenWalk = resetWhenWalk;
   }

   public void setPriority(int priority) {
      this.priority = priority;
   }

   public void setDelayType(int delayType) {
      this.delayType = delayType;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SeqDefinition)) {
         return false;
      } else {
         SeqDefinition other = (SeqDefinition)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getFrameCount() != other.getFrameCount()) {
            return false;
         } else if (this.getLoopDelay() != other.getLoopDelay()) {
            return false;
         } else if (this.isOneSquareAnimation() != other.isOneSquareAnimation()) {
            return false;
         } else if (this.getForcedPriority() != other.getForcedPriority()) {
            return false;
         } else if (this.getLeftHandItem() != other.getLeftHandItem()) {
            return false;
         } else if (this.getRightHandItem() != other.getRightHandItem()) {
            return false;
         } else if (this.getFrameStep() != other.getFrameStep()) {
            return false;
         } else if (this.getResetWhenWalk() != other.getResetWhenWalk()) {
            return false;
         } else if (this.getPriority() != other.getPriority()) {
            return false;
         } else if (this.getDelayType() != other.getDelayType()) {
            return false;
         } else if (!Arrays.equals(this.getFrameIDs(), other.getFrameIDs())) {
            return false;
         } else if (!Arrays.equals(this.getFrameIDs2(), other.getFrameIDs2())) {
            return false;
         } else {
            return !Arrays.equals(this.getDelays(), other.getDelays()) ? false : Arrays.equals(this.getAnimationFlowControl(), other.getAnimationFlowControl());
         }
      }
   }

   protected boolean canEqual(Object other) {
      return other instanceof SeqDefinition;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getFrameCount();
      result = result * 59 + this.getLoopDelay();
      result = result * 59 + (this.isOneSquareAnimation() ? 79 : 97);
      result = result * 59 + this.getForcedPriority();
      result = result * 59 + this.getLeftHandItem();
      result = result * 59 + this.getRightHandItem();
      result = result * 59 + this.getFrameStep();
      result = result * 59 + this.getResetWhenWalk();
      result = result * 59 + this.getPriority();
      result = result * 59 + this.getDelayType();
      result = result * 59 + Arrays.hashCode(this.getFrameIDs());
      result = result * 59 + Arrays.hashCode(this.getFrameIDs2());
      result = result * 59 + Arrays.hashCode(this.getDelays());
      return result * 59 + Arrays.hashCode(this.getAnimationFlowControl());
   }

   @Override
   public String toString() {
      return "SeqDefinition(frameCount="
         + this.getFrameCount()
         + ", frameIDs="
         + Arrays.toString(this.getFrameIDs())
         + ", frameIDs2="
         + Arrays.toString(this.getFrameIDs2())
         + ", delays="
         + Arrays.toString(this.getDelays())
         + ", loopDelay="
         + this.getLoopDelay()
         + ", animationFlowControl="
         + Arrays.toString(this.getAnimationFlowControl())
         + ", oneSquareAnimation="
         + this.isOneSquareAnimation()
         + ", forcedPriority="
         + this.getForcedPriority()
         + ", leftHandItem="
         + this.getLeftHandItem()
         + ", rightHandItem="
         + this.getRightHandItem()
         + ", frameStep="
         + this.getFrameStep()
         + ", resetWhenWalk="
         + this.getResetWhenWalk()
         + ", priority="
         + this.getPriority()
         + ", delayType="
         + this.getDelayType()
         + ")";
   }
}
