package compiler;

import compiler.parser.Parser;
import compiler.token.Token;
import enums.Phase;
import exceptions.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GarudaCompiler implements Compiler {

  private List<Token> tokens;
  private File GARUDA_PROG_FILE;
  private RuntimeArgs RUNTIME_ARGS;

  public void setRunTimeArguments(String runtimeArgs) {
    String[] argv = runtimeArgs.split(",");
    long argc = argv.length;
    RUNTIME_ARGS = new RuntimeArgs(argv, argc);
  }

  public GarudaCompiler(File file) {
    if (
      file.isDirectory() ||
      !file.exists() ||
      !file.getAbsolutePath().endsWith(".grd")
    ) {
      Toast.showToast(
        "File not found, compiler expects a *.grd file",
        Phase.COMPILATION,
        0,
        0
      );
    }
    GARUDA_PROG_FILE = file;
    tokens = new ArrayList<>();
  }

  public void analyzeLexicals() {
    try (
      FileReader fRead = new FileReader(GARUDA_PROG_FILE);
      BufferedReader buffRead = new BufferedReader(fRead);
    ) {
      int ch;
      long code_line = 1;

      StringBuffer token = new StringBuffer();
      while ((ch = advance(buffRead)) != -1) {
        char codePoint = (char) ch;
        switch (codePoint) {
          case '+':
            readOperator(
              buffRead,
              code_line,
              '+',
              '+',
              enums.Token.UNARY_PLUS,
              enums.Token.PLUS
            );
            break;
          case '-':
            readOperator(
              buffRead,
              code_line,
              '-',
              '-',
              enums.Token.UNARY_MINUS,
              enums.Token.MINUS
            );
            break;
          case '=':
            readOperator(
              buffRead,
              code_line,
              '=',
              '=',
              enums.Token.EQUAL_EQUAL,
              enums.Token.ASSIGN
            );
            break;
          case '!':
            readOperator(
              buffRead,
              code_line,
              '!',
              '=',
              enums.Token.NOT_EQUAL,
              enums.Token.NOT
            );
            break;
          case '>':
            readOperator(
              buffRead,
              code_line,
              '>',
              '=',
              enums.Token.GREATER_EQUAL,
              enums.Token.GREATER_THAN
            );
            break;
          case '<':
            readOperator(
              buffRead,
              code_line,
              '<',
              '=',
              enums.Token.LESS_EQUAL,
              enums.Token.LESS_THAN
            );
            break;
          case '*':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("*", enums.Token.MULTIPLY, code_line));
            break;
          case '/':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("/", enums.Token.DIVIDE, code_line));
            break;
          case '(':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("(", enums.Token.LEFT_PAREN, code_line));
            break;
          case ')':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token(")", enums.Token.RIGHT_PAREN, code_line));
            break;
          case '{':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("{", enums.Token.LEFT_BRACE, code_line));
            break;
          case '}':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("}", enums.Token.RIGHT_BRACE, code_line));
            break;
          case ',':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token(",", enums.Token.COMMA, code_line));
            break;
          case '.':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token(".", enums.Token.PERIOD, code_line));
            break;
          case '[':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("[", enums.Token.LEFT_SQ_BRAC, code_line));
            break;
          case ']':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token("]", enums.Token.RIGHT_SQ_BRAC, code_line));
            break;
          case '\n':
            flushAccumulatedToken(token, code_line);
            code_line++;
            break;
          case '"':
            flushAccumulatedToken(token, code_line);
            readString(buffRead, code_line);
          case '#':
            flushAccumulatedToken(token, code_line);
            removeComment(buffRead, code_line);
            break;
          case ';':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token(";", enums.Token.SEMICOLON, code_line));
            break;
          case ':':
            flushAccumulatedToken(token, code_line);
            tokens.add(new Token(":", enums.Token.COLON, code_line));
            break;
          default:
            if (
              Character.isDigit(codePoint) ||
              Character.isLetter(codePoint) ||
              codePoint == '_'
            ) token.append(codePoint);
            else if (Character.isWhitespace(codePoint)) {
              flushAccumulatedToken(token, code_line);
            } else {
              // INVALID_CHARACTER
            }
            break;
        }
      }
      flushAccumulatedToken(token, code_line);
      tokens.add(new Token("", enums.Token.EOF, code_line));
    } catch (Exception e) {
      Toast.showToast(e.getMessage(), Phase.COMPILATION, 0, 0);
    }
  }

  public List<Token> getTokens() {
    return tokens;
  }

  public void parseLexicals() {
    try {
      new Parser(this.getTokens()).parse();
    } catch (Exception e) {
      Toast.showToast(e.getMessage(), Phase.COMPILATION, 0, 0);
    }
  }

  // +------------------------Helper Fn's------------------------------+
  private int advance(BufferedReader buffRead) throws IOException {
    return buffRead.read();
  }

  private void readOperator(
    BufferedReader buffRead,
    long code_line,
    char curr,
    char successor,
    enums.Token group,
    enums.Token solo
  ) throws Exception {
    int eof_status;
    buffRead.mark(1);
    eof_status = advance(buffRead);
    if (eof_status != -1 && (char) eof_status == successor) {
      tokens.add(
        new Token(
          new StringBuilder().append(curr).append(successor).toString(),
          group,
          code_line
        )
      );
    } else {
      buffRead.reset();
      tokens.add(
        new Token(new StringBuilder().append(curr).toString(), solo, code_line)
      );
    }
  }

  private void removeComment(BufferedReader buffRead, long code_line)
    throws Exception {
    int ch;
    while ((ch = advance(buffRead)) != -1 && (char) ch != '\n');
  }

  private void readString(BufferedReader buffRead, long code_line)
    throws Exception {
    int ch;
    StringBuilder buffer = new StringBuilder();

    while ((ch = advance(buffRead)) != -1 && (char) ch != '"') {
      if ((char) ch == '\\') {
        int next = advance(buffRead);

        if (next == -1) {
          Toast.showToast(
            "Unterminated escape sequence at line",
            Phase.COMPILATION,
            code_line,
            next
          );
        }

        switch ((char) next) {
          case 'n':
            buffer.append('\n');
            break;
          case 't':
            buffer.append('\t');
            break;
          case '"':
            buffer.append('"');
            break;
          case '\\':
            buffer.append('\\');
            break;
          default:
            Toast.showToast(
              "Invalid escape sequence: \\",
              Phase.COMPILATION,
              code_line,
              next
            );
            break;
        }
      } else {
        buffer.append((char) ch);
      }
    }

    if (ch == -1) {
      Toast.showToast(
        "Unterminated escape sequence at line",
        Phase.COMPILATION,
        code_line,
        1
      );
    }
    tokens.add(new Token(buffer.toString(), enums.Token.STRING, code_line));
  }

  private void flushAccumulatedToken(StringBuffer buffer, long code_line) {
    if (buffer.length() == 0) return;

    String word = buffer.toString();

    enums.Token type;

    switch (word) {
      case "main":
        type = enums.Token.MAIN;
        break;
      case "print":
        type = enums.Token.PRINT;
        break;
      case "and":
        type = enums.Token.AND;
        break;
      case "or":
        type = enums.Token.OR;
        break;
      case "not":
        type = enums.Token.NOT;
        break;
      case "True":
        type = enums.Token.TRUE;
        break;
      case "False":
        type = enums.Token.FALSE;
        break;
      case "new":
        type = enums.Token.NEW;
        break;
      case "if":
        type = enums.Token.IF;
        break;
      case "elif":
        type = enums.Token.ELIF;
        break;
      case "else":
        type = enums.Token.ELSE;
        break;
      case "while":
        type = enums.Token.WHILE;
        break;
      case "for":
        type = enums.Token.FOR;
        break;
      case "break":
        type = enums.Token.BREAK;
        break;
      case "continue":
        type = enums.Token.CONTINUE;
        break;
      case "abort":
        type = enums.Token.ABORT;
        break;
      case "return":
        type = enums.Token.RETURN;
        break;
      case "void":
        type = enums.Token.VOID;
        break;
      case "int":
        type = enums.Token.INT;
        break;
      case "in":
        type = enums.Token.IN;
        break;
      case "str":
        type = enums.Token.STR;
        break;
      default:
        if (Character.isDigit(word.charAt(0))) {
          for (int i = 0; i < word.length(); i++) {
            if (!Character.isDigit(word.charAt(i))) Toast.showToast(
              "Invalid number: " + word,
              Phase.COMPILATION,
              code_line,
              i
            );
          }
          type = enums.Token.NUMBER;
        } else {
          type = enums.Token.IDENTIFIER;
        }

        break;
    }

    buffer.setLength(0);
    tokens.add(new Token(word, type, code_line));
  }
}
