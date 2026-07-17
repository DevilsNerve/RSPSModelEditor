package editor.exporter;

import editor.model.format.mqo.StateType;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public interface Exporter {
   List<String> writeHeader();

   List<String> writeVertices();

   List<String> writeFaces(StateType var1);

   List<String> writeMaterials();

   List<String> writeWeights();

   List<String> writeModel();

   List<String> writePriorities();

   List<String> writeTSkins();

   List<String> writeTexIndices();

   List<String> writeFooter();

   default List<String> write() {
      return Stream.of(
            this.writeHeader(),
            this.writeMaterials(),
            this.writeModel(),
            this.writePriorities(),
            this.writeTSkins(),
            this.writeTexIndices(),
            this.writeFooter()
         )
         .filter(Objects::nonNull)
         .flatMap(Collection::stream)
         .collect(Collectors.toList());
   }
}
