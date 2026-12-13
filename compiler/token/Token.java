package compiler.token;

public class Token {

  private String tokenWord;
  private enums.Token tokenType;
  private long line;

  public String getTokenWord() {
    return this.tokenWord;
  }

  public enums.Token getTokenType() {
    return this.tokenType;
  }

  public long getLineNumber() {
    return this.line;
  }

  public Token(String tokenWord, enums.Token tokenType, long line) {
    this.tokenWord = tokenWord;
    this.tokenType = tokenType;
    this.line = line;
  }

  @Override
  public String toString() {
    return String.format("%-20s | %-20s | Line %d", tokenType, tokenWord, line);
  }
}
