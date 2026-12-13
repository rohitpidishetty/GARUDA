package enums;

public enum Token {
  // Keywords
  MAIN,
  PRINT,
  AND,
  OR,
  NOT,
  TRUE,
  FALSE,

  // Identifiers and literals
  IDENTIFIER,
  NUMBER,
  STRING,

  // Arithmetic operators
  PLUS,
  MINUS,
  MULTIPLY,
  DIVIDE,
  UNARY_PLUS,
  UNARY_MINUS,
  MODULO,

  // Assignment and comparison
  ASSIGN,
  EQUAL_EQUAL,
  NOT_EQUAL,
  GREATER_THAN,
  GREATER_EQUAL,
  LESS_THAN,
  LESS_EQUAL,

  // Delimiters
  LEFT_PAREN,
  RIGHT_PAREN,
  LEFT_BRACE,
  RIGHT_BRACE,
  COMMA,
  LEFT_SQ_BRAC,
  RIGHT_SQ_BRAC,
  SEMICOLON,
  COLON,
  COMMENT_LINE,

  PERIOD,

  EOF,

  // Reserved Keywords
  NEW,
  IF,
  ELIF,
  ELSE,
  WHILE,
  FOR,
  BREAK,
  CONTINUE,
  ABORT,
  RETURN,
  VOID,
  INT,
  STR,
  IN,

  // Data-type
  RETURN_TYPE,
}
