import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class __delete_obj_files {

  public static void main(String[] args) throws Exception {
    File file = new File("./");
    deleteObjects(file);
  }

  private static void deleteObjects(File file) throws Exception {
    if (file.isFile()) {
      String fPath = file.getAbsolutePath();
      if (
        fPath.endsWith(".class") && !fPath.endsWith("__delete_obj_files.class")
      ) {
        Files.delete(Path.of(file.getAbsolutePath()));
      }
      return;
    }

    for (File subFile : file.listFiles()) {
      deleteObjects(subFile);
    }
  }
}
