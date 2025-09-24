package util;

// Enumeração dos tipos de tokens reconhecidos pelo Scanner
public enum TokenType {
    // Identificadores (variáveis, nomes de funções, etc.)
    IDENTIFIER,

    // Constantes numéricas (inteiros e decimais)
    NUMBER,

    // Operadores relacionais (>, >=, <, <=, !=, ==)
    REL_OPERATOR,

    // Operadores matemáticos (+, -, *, /)
    MATH_OPERATOR,

    // Operador de atribuição (=)
    ASSIGNMENT,

    // Palavras reservadas (int, float, print, if, else)
    KEYWORD,

    // Parênteses
    LEFT_PAREN,   // "("
    RIGHT_PAREN   // ")"
}
