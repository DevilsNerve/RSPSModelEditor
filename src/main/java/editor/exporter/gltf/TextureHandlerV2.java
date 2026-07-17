package editor.exporter.gltf;

import de.javagl.jgltf.impl.v2.GlTF;
import de.javagl.jgltf.impl.v2.Image;
import de.javagl.jgltf.impl.v2.Sampler;
import de.javagl.jgltf.impl.v2.Texture;
import de.javagl.jgltf.model.Optionals;
import java.util.LinkedHashMap;
import java.util.Map;

public class TextureHandlerV2 {
   private final GlTF gltf;
   private int samplerIndex;
   private final Map<String, Integer> imageUriToTextureIndex;

   TextureHandlerV2(GlTF gltf) {
      this.gltf = gltf;
      this.samplerIndex = -1;
      this.imageUriToTextureIndex = new LinkedHashMap<>();
   }

   int getTextureIndex(String imageUri) {
      if (this.samplerIndex == -1) {
         Sampler sampler = new Sampler();
         this.samplerIndex = Optionals.of(this.gltf.getSamplers()).size();
         this.gltf.addSamplers(sampler);
      }

      Integer textureIndex = this.imageUriToTextureIndex.get(imageUri);
      if (textureIndex != null) {
         return textureIndex;
      }

      Image image = new Image();
      image.setUri(imageUri);
      int imageIndex = Optionals.of(this.gltf.getImages()).size();
      this.gltf.addImages(image);
      Texture texture = new Texture();
      texture.setSource(imageIndex);
      texture.setSampler(this.samplerIndex);
      textureIndex = Optionals.of(this.gltf.getTextures()).size();
      this.gltf.addTextures(texture);
      this.imageUriToTextureIndex.put(imageUri, textureIndex);
      return textureIndex;
   }
}
