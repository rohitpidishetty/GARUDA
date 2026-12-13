package compiler;

import java.util.Arrays;

public class RuntimeArgs {

  private String[] argv;
  private long argc;

  public RuntimeArgs(String[] argv, long argc) {
    this.argv = argv;
    this.argc = argc;
  }

  public String[] getArgVList() {
    return this.argv;
  }

  public long getArgCLength() {
    return this.argc;
  }

  @Override
  public String toString() {
    return String.format(
      "(*argv = %s, argc = %d)",
      Arrays.toString(argv),
      argc
    );
  }
}
