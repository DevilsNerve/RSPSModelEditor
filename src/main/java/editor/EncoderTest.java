package editor;

import editor.rs.Model;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class EncoderTest {
   public static void main(String[] args) throws IOException {
      Path encodePath = Path.of("./toencode.dat");
      Path encodedPath = Path.of("./test/encoded.dat");
      byte[] decoded = Files.readAllBytes(encodePath);
      Model decodedModel = Model.decode(decoded, -1);
      byte[] encoded = decodedModel.encode();
      Files.write(encodedPath, encoded);
      byte[] encodedBytes = Files.readAllBytes(encodedPath);
      Model encodedModel = Model.decode(encodedBytes, -1);
      System.out.println("-".repeat(150));
      System.out.println("Vertices X Match = " + Arrays.equals(decodedModel.verticesXCoordinate, encodedModel.verticesXCoordinate));
      System.out.println("Vertices X Match = " + Arrays.equals(decodedModel.verticesYCoordinate, encodedModel.verticesYCoordinate));
      System.out.println("Vertices X Match = " + Arrays.equals(decodedModel.verticesZCoordinate, encodedModel.verticesZCoordinate));
      System.out.println("Indices A Match = " + Arrays.equals(decodedModel.faceIndicesA, encodedModel.faceIndicesA));
      System.out.println("Indices B Match = " + Arrays.equals(decodedModel.faceIndicesB, encodedModel.faceIndicesB));
      System.out.println("Indices C Match = " + Arrays.equals(decodedModel.faceIndicesC, encodedModel.faceIndicesC));
      System.out.println("Weights Match = " + Arrays.equals(decodedModel.vertexWeights, encodedModel.vertexWeights));
      System.out.println("Colors Match = " + Arrays.equals(decodedModel.triangleColors, encodedModel.triangleColors));
      System.out.println("Info Match = " + Arrays.equals(decodedModel.triangleInfo, encodedModel.triangleInfo));
      System.out.println("Priorities Match = " + Arrays.equals(decodedModel.trianglePriorities, encodedModel.trianglePriorities));
      System.out.println("Alpha Match = " + Arrays.equals(decodedModel.triangleAlpha, encodedModel.triangleAlpha));
      System.out.println("TSkin Match = " + Arrays.equals(decodedModel.triangleSkin, encodedModel.triangleSkin));
      System.out.println("Texture Vertex A Match = " + Arrays.equals(decodedModel.textureVertexA, encodedModel.textureVertexA));
      System.out.println("Texture Vertex B Match = " + Arrays.equals(decodedModel.textureVertexB, encodedModel.textureVertexB));
      System.out.println("Texture Vertex C Match = " + Arrays.equals(decodedModel.textureVertexC, encodedModel.textureVertexC));
      System.out.println("Particles Match = " + Arrays.equals(decodedModel.particleVertices, encodedModel.particleVertices));
      System.out.println("-".repeat(150));
      System.out.println("Vertices match: " + (decodedModel.vertexCount == encodedModel.vertexCount));
      System.out.println("Triangle Count match: " + (decodedModel.triangleCount == encodedModel.triangleCount));
      System.out.println("Textured Faces match: " + (decodedModel.texturedFaces == encodedModel.texturedFaces));
      System.out.println("hERE");
      System.out.println(Arrays.toString(decodedModel.textureVertexA));
      System.out.println(Arrays.toString(decodedModel.textureVertexB));
      System.out.println(Arrays.toString(decodedModel.textureVertexC));
   }
}
