package exceptions;

import enums.Phase;

public class Toast {

  public static void showToast(
    String message,
    Phase phase,
    long line,
    int col
  ) {
    System.out.println("(GARUDA ERROR)!");
    System.out.println("  [Phase]: " + phase.toString().toLowerCase());
    if (line != 0 && col != 0) System.out.println("  [Line number]: " + line);
    System.out.println("  " + message);
    System.exit(1);
  }
}
