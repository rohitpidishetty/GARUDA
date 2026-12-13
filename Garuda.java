import compiler.Compiler;
import compiler.GarudaCompiler;
import enums.Phase;
import exceptions.Toast;
import java.io.File;

public class Garuda {

  // Read .grd file
  // Tokenize
  // Parse
  // Build AST
  // Run optimizations
  // Produce final AST
  // Build C instructions
  // Link C libs
  // Compile to Object file
  // Run exe

  public static void main(String[] args) {
    if (args.length == 0) Toast.showToast(
      "Usage: garuda <source files> <run-time args> <options>",
      Phase.COMPILATION,
      0,
      0
    );
    Compiler grdCompiler = new GarudaCompiler(new File(args[0]));
    if (args.length > 1 && !args[1].startsWith("-")) {
      ((GarudaCompiler) grdCompiler).setRunTimeArguments(args[1]);
    }
    grdCompiler.analyzeLexicals();
    grdCompiler.parseLexicals();
  }
}
