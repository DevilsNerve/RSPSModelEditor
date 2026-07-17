package editor.polygonalmesh;

import java.util.Arrays;

public class SubdividedPointArray extends SymbolicPointArray {
   private final float[] controlPoints;
   private final int[][] controlInds;
   private final float[][] controlFactors;
   private final int[][] inds;
   private final float[][] factors;
   private final SubdivisionMesh.BoundaryMode boundaryMode;
   private int currPoint = 0;

   public SubdividedPointArray(SymbolicPointArray controlPointArray, int numPoints, SubdivisionMesh.BoundaryMode boundaryMode) {
      super(new float[3 * numPoints]);
      this.controlPoints = controlPointArray.data;
      this.controlInds = new int[numPoints][];
      this.controlFactors = new float[numPoints][];
      this.inds = new int[numPoints][];
      this.factors = new float[numPoints][];
      this.boundaryMode = boundaryMode;
   }

   public int addFacePoint(int[] vertices) {
      this.controlInds[this.currPoint] = vertices;
      this.controlFactors[this.currPoint] = new float[vertices.length];
      Arrays.fill(this.controlFactors[this.currPoint], 1.0F / vertices.length);
      this.inds[this.currPoint] = new int[0];
      this.factors[this.currPoint] = new float[0];
      return this.currPoint++;
   }

   public int addEdgePoint(int[] facePoints, int fromPoint, int toPoint, boolean isBoundary) {
      if (isBoundary) {
         this.controlInds[this.currPoint] = new int[]{fromPoint, toPoint};
         this.controlFactors[this.currPoint] = new float[]{0.5F, 0.5F};
         this.inds[this.currPoint] = new int[0];
         this.factors[this.currPoint] = new float[0];
      } else {
         int n = facePoints.length + 2;
         this.controlInds[this.currPoint] = new int[]{fromPoint, toPoint};
         this.controlFactors[this.currPoint] = new float[]{1.0F / n, 1.0F / n};
         this.inds[this.currPoint] = facePoints;
         this.factors[this.currPoint] = new float[facePoints.length];
         Arrays.fill(this.factors[this.currPoint], 1.0F / n);
      }

      return this.currPoint++;
   }

   public int addControlPoint(
      int[] facePoints,
      int[] edgePoints,
      int[] fromEdgePoints,
      int[] toEdgePoints,
      boolean[] isEdgeBoundary,
      int origPoint,
      boolean isBoundary,
      boolean hasInternalEdge
   ) {
      if (isBoundary) {
         if (this.boundaryMode != SubdivisionMesh.BoundaryMode.CREASE_EDGES && !hasInternalEdge) {
            this.controlInds[this.currPoint] = new int[]{origPoint};
            this.controlFactors[this.currPoint] = new float[]{1.0F};
            this.inds[this.currPoint] = new int[0];
            this.factors[this.currPoint] = new float[0];
         } else {
            this.controlInds[this.currPoint] = new int[]{origPoint};
            this.controlFactors[this.currPoint] = new float[]{0.5F};
            int numBoundaryEdges = 0;

            for (int i = 0; i < edgePoints.length; i++) {
               if (isEdgeBoundary[i]) {
                  numBoundaryEdges++;
               }
            }

            this.inds[this.currPoint] = new int[numBoundaryEdges];
            this.factors[this.currPoint] = new float[numBoundaryEdges];
            int boundaryEdgeInd = 0;

            for (int i = 0; i < edgePoints.length; i++) {
               if (isEdgeBoundary[i]) {
                  this.inds[this.currPoint][boundaryEdgeInd] = edgePoints[i];
                  this.factors[this.currPoint][boundaryEdgeInd] = 0.25F;
                  boundaryEdgeInd++;
               }
            }
         }
      } else {
         int n = facePoints.length;
         this.controlInds[this.currPoint] = new int[1 + edgePoints.length * 2];
         this.controlFactors[this.currPoint] = new float[1 + edgePoints.length * 2];
         this.controlInds[this.currPoint][0] = origPoint;
         this.controlFactors[this.currPoint][0] = (n - 3.0F) / n;

         for (int i = 0; i < edgePoints.length; i++) {
            this.controlInds[this.currPoint][1 + 2 * i] = fromEdgePoints[i];
            this.controlFactors[this.currPoint][1 + 2 * i] = 1.0F / (n * n);
            this.controlInds[this.currPoint][1 + 2 * i + 1] = toEdgePoints[i];
            this.controlFactors[this.currPoint][1 + 2 * i + 1] = 1.0F / (n * n);
         }

         this.inds[this.currPoint] = facePoints;
         this.factors[this.currPoint] = new float[facePoints.length];
         Arrays.fill(this.factors[this.currPoint], 1.0F / (n * n));
      }

      return this.currPoint++;
   }

   @Override
   public void update() {
      for (int i = 0; i < this.numPoints; i++) {
         float z = 0.0F;
         float y = 0.0F;
         float x = 0.0F;

         for (int j = 0; j < this.controlInds[i].length; j++) {
            int ci = 3 * this.controlInds[i][j];
            float f = this.controlFactors[i][j];
            x += this.controlPoints[ci] * f;
            y += this.controlPoints[ci + 1] * f;
            z += this.controlPoints[ci + 2] * f;
         }

         for (int j = 0; j < this.inds[i].length; j++) {
            int ci = 3 * this.inds[i][j];
            float f = this.factors[i][j];
            x += this.data[ci] * f;
            y += this.data[ci + 1] * f;
            z += this.data[ci + 2] * f;
         }

         this.data[3 * i] = x;
         this.data[3 * i + 1] = y;
         this.data[3 * i + 2] = z;
      }
   }
}
