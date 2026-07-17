package editor.model;

public record TriangleUV(float u1, float u2, float u3, float v1, float v2, float v3) {
   public TriangleUV normalize() {
      return new TriangleUV(this.u1 % 1.0F, this.u2 % 1.0F, this.u3 % 1.0F, this.v1 % 1.0F, this.v2 % 1.0F, this.v3 % 1.0F);
   }
}
