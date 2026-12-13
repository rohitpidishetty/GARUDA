package compiler.parser;

import compiler.token.Token;
import enums.Phase;
import exceptions.Toast;
import java.util.List;

// Recursive Descent Parser (RDP)
public class Parser {

  private List<Token> tokens;
  private int current = 0;
  private int offset;

  public Parser(List<Token> tokens) {
    this.tokens = tokens;
    this.offset = tokens.size();
  }

  public void parse() {
    while (!isEndOfFile()) parseDeclaration();
  }

  private void parseDeclaration() {
    Token token = advance();
    switch (token.getTokenType()) {
      case MAIN:
        parseFunctionDeclaration();
        break;
      case IDENTIFIER:
        back();
        parseAssignment();
        break;
      default:
        break;
    }
  }

  private boolean match(enums.Token type) {
    if (check(type)) {
      advance();
      return true;
    }
    return false;
  }

  private boolean check(enums.Token type) {
    return peek().getTokenType() == type;
  }

  private void consume(enums.Token type, String message) {
    if (!match(type)) {
      Toast.showToast(message, Phase.COMPILATION, peek().getLineNumber(), 1);
    }
  }

  private void parseReturnType(String message) {
    if (
      match(enums.Token.INT) ||
      match(enums.Token.STR) ||
      match(enums.Token.VOID) ||
      match(enums.Token.IDENTIFIER)
    ) {
      return;
    }
    Toast.showToast(message, Phase.COMPILATION, peek().getLineNumber(), 1);
  }

  private void parseFunctionDeclaration() {
    // main ( args ) : int {
    // 1    2 3      4 5   6
    Token returnTypeToken;
    consume(enums.Token.LEFT_PAREN, "Expected symbol (");
    consume(enums.Token.IDENTIFIER, "Expected parameter 'args'");
    consume(enums.Token.RIGHT_PAREN, "Expected symbol )");
    consume(enums.Token.COLON, "Expected type declaration ':'");
    parseReturnType("Expected return type");
    returnTypeToken = previous();
    consume(enums.Token.LEFT_BRACE, "Expected symbol {");
    parseBlock(returnTypeToken);
  }

  private void parseBlock(Token returnTypeToken) {
    if (returnTypeToken == null) {
      Toast.showToast(
        "Return type missing",
        Phase.COMPILATION,
        previous().getLineNumber(),
        1
      );
    }

    while (!isEndOfFile() && !check(enums.Token.RIGHT_BRACE)) {
      parseStatement(returnTypeToken);
    }

    consume(enums.Token.RIGHT_BRACE, "Expected symbol }");
  }

  private void parseStatement(Token returnTypeToken) {
    if (check(enums.Token.IDENTIFIER)) {
      // fn_call();
      // a = 1;
      if (next() == null) {
        Toast.showToast(
          "Unexpected end of statement",
          Phase.COMPILATION,
          peek().getLineNumber(),
          1
        );
      }
      if (next().getTokenType() == enums.Token.LEFT_PAREN) {
        parseFunctionCall();
      } else if (next().getTokenType() == enums.Token.ASSIGN) {
        parseAssignment();
      } else {
        Toast.showToast(
          "Invalid statement starting with: " + peek().getTokenWord(),
          Phase.COMPILATION,
          peek().getLineNumber(),
          1
        );
      }
    } else if (match(enums.Token.RETURN)) parseReturnStatement();
    else if (check(enums.Token.PRINT)) parsePrintStatement();
    else if (match(enums.Token.FOR)) {
      consume(enums.Token.IDENTIFIER, "Expected a variable");
      consume(enums.Token.IN, "Expected keyword 'in'");
      consume(enums.Token.LEFT_PAREN, "Expected '('");
      parseLoopSignature();
      consume(enums.Token.LEFT_BRACE, "Expected '{");
      parseBlock(new Token(null, null, 0));
    }
  }

  private void parseLoopSignature() {
    // (initialize, halt_condition, incrementor) || (,,)
    if (check(enums.Token.COMMA)) {
      advance();
      consume(enums.Token.COMMA, "Expected ','");
      consume(enums.Token.RIGHT_PAREN, "Expected ')'");
      return;
    } else {
      if (check(enums.Token.NUMBER) || check(enums.Token.IDENTIFIER)) {
        advance();
        consume(enums.Token.COMMA, "Expected ','");
        if (check(enums.Token.NUMBER) || check(enums.Token.IDENTIFIER)) {
          advance();
          consume(enums.Token.COMMA, "Expected ','");
          if (check(enums.Token.NUMBER) || check(enums.Token.IDENTIFIER)) {
            advance();
            consume(enums.Token.RIGHT_PAREN, "Expected ')'");
            return;
          } else Toast.showToast(
            "Expected a variable or number",
            Phase.COMPILATION,
            peek().getLineNumber(),
            1
          );
        } else Toast.showToast(
          "Expected a variable or number",
          Phase.COMPILATION,
          peek().getLineNumber(),
          1
        );
      } else Toast.showToast(
        "Expected a variable or number",
        Phase.COMPILATION,
        peek().getLineNumber(),
        1
      );
    }
  }

  private void parsePrintStatement() {
    advance();
    consume(enums.Token.LEFT_PAREN, "Expected '('");
    parseArguments();
    consume(enums.Token.RIGHT_PAREN, "Expected ')'");
    consume(enums.Token.SEMICOLON, "Expected ';'");
  }

  private void parseReturnStatement() {
    // return;
    if (match(enums.Token.SEMICOLON)) return;

    // return expression;
    parseExpression();

    consume(enums.Token.SEMICOLON, "Expected ';' after return");
  }

  private void parseAssignment() {
    consume(enums.Token.IDENTIFIER, "Expected a variable name");
    consume(enums.Token.ASSIGN, "Expected '='");
    parseExpression();
    consume(enums.Token.SEMICOLON, "Expected ';'");
  }

  // +----------------------------------------------------------------+
  /**
   * +--------------------------------+
   *  EBNF (Extended Backus-Naur Form)
   * +--------------------------------+
   */
  private void parseExpression() {
    // -1 * 25 + (34 * 93) - -4;
    // gn(1,7) + fn() / div;
    /**
     * +--------------------------------+
     *  EBNF (Extended Backus-Naur Form)
     * +--------------------------------+
     *  expression  -> logical
     *  logical     -> equality (("and" | "or") equality)*
     *  equality    -> comparison (("==" | "!=") comparison)*
     *  comparison  -> term ((">" | "<" | ">=" | "<=") term)*
     *  term        -> unary (("+" | "-" | "*" | "/" | "%") unary)*
     *  unary       -> ("+" | "-" | "not") unary | primary
     *  primary     -> NUMBER
     *               | STRING
     *               | BOOLEAN
     *               | IDENTIFIER
     *               | functionCall
     *               | "(" expression ")"
     */
    parseLogical();
  }

  private void parseLogical() {
    parseEquality();

    while (match(enums.Token.AND) || match(enums.Token.OR)) {
      parseEquality();
    }
  }

  private void parseEquality() {
    parseComparison();

    while (match(enums.Token.EQUAL_EQUAL) || match(enums.Token.NOT_EQUAL)) {
      parseComparison();
    }
  }

  private void parseComparison() {
    parseTerm();

    while (
      match(enums.Token.GREATER_THAN) ||
      match(enums.Token.LESS_THAN) ||
      match(enums.Token.GREATER_EQUAL) ||
      match(enums.Token.LESS_EQUAL)
    ) {
      parseTerm();
    }
  }

  private void parseTerm() {
    parseUnary();

    while (
      match(enums.Token.PLUS) ||
      match(enums.Token.MINUS) ||
      match(enums.Token.MULTIPLY) ||
      match(enums.Token.DIVIDE) ||
      match(enums.Token.MODULO)
    ) parseUnary();
  }

  private void parseUnary() {
    if (
      match(enums.Token.UNARY_PLUS) ||
      match(enums.Token.UNARY_MINUS) ||
      match(enums.Token.NOT)
    ) {
      parseUnary();
      return;
    }
    parsePrimary();
  }

  private void parsePrimary() {
    if (
      match(enums.Token.NUMBER) ||
      match(enums.Token.STRING) ||
      match(enums.Token.TRUE) ||
      match(enums.Token.FALSE)
    ) {
      return;
    }

    if (match(enums.Token.IDENTIFIER)) {
      if (match(enums.Token.LEFT_PAREN)) {
        parseArguments();
        consume(enums.Token.RIGHT_PAREN, "Expected ')'");
      }
      return;
    }

    if (match(enums.Token.LEFT_PAREN)) {
      parseExpression();
      consume(enums.Token.RIGHT_PAREN, "Expected ')'");
      return;
    }

    Toast.showToast(
      "Invalid expression",
      Phase.COMPILATION,
      peek().getLineNumber(),
      1
    );
  }

  private void parseArguments() {
    if (check(enums.Token.RIGHT_PAREN)) {
      return;
    }

    do {
      parseExpression();
    } while (match(enums.Token.COMMA));
  }

  // +-------------------------------------------------------------------+

  public void parseFunctionCall() {
    consume(enums.Token.IDENTIFIER, "Expected function name");
    consume(enums.Token.LEFT_PAREN, "Expected '('");

    parseArguments();

    consume(enums.Token.RIGHT_PAREN, "Expected ')'");
    consume(enums.Token.SEMICOLON, "Expected ';'");
  }

  private Token advance() {
    if (!isEndOfFile()) current++;
    return tokens.get(current - 1);
  }

  private Token previous() {
    if (current == 0) return null;
    return tokens.get(current - 1);
  }

  private Token peek() {
    return tokens.get(current);
  }

  private Token next() {
    if ((current + 1) < offset) return tokens.get(current + 1);
    return null;
  }

  private void back() {
    current--;
  }

  private boolean isEndOfFile() {
    return peek().getTokenType() == enums.Token.EOF;
  }
}
