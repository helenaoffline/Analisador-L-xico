package lexical;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import util.TokenType;

public class Scanner {
    // Variáveis de controle do autômato
    private int state;              // Estado atual do analisador
    private char[] sourceCode;      // Código fonte convertido em vetor de caracteres
    private int pos;                // Posição atual no vetor de caracteres
    private int line = 1;           // Linha atual (começa em 1)
    private int column = 0;         // Coluna atual (começa em 0)
    private boolean inMultilineComment = false; // Indica se estamos dentro de um comentário /* */
    private int i;

    // Construtor: carrega o conteúdo do arquivo em memória
    public Scanner(String filename) throws LexicalException {
        try {
            String content = new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8);
            sourceCode = content.toCharArray();
            pos = 0;
        } catch (IOException e) {
            e.printStackTrace();
            throw new LexicalException("Erro ao abrir arquivo: " + e.getMessage(), 0, 0);
        }
    }

    // -------------------------
    // Questão 7: Palavras reservadas
    // -------------------------
    private static final Map<String, TokenType> keywords = new HashMap<>();
    static {
        keywords.put("int", TokenType.KEYWORD);
        keywords.put("float", TokenType.KEYWORD);
        keywords.put("print", TokenType.KEYWORD);
        keywords.put("if", TokenType.KEYWORD);
        keywords.put("else", TokenType.KEYWORD);
    }
    private static final Map<String, TokenType> keywords02 = new HashMap<>();
    static {
        keywords02.put("let", TokenType.KEYWORD02);
        keywords02.put("const", TokenType.KEYWORD02);
    }

    private static final Map<String, TokenType> keywords03 = new HashMap<>();
    static {
        keywords03.put("number", TokenType.KEYWORD03);
        keywords03.put("float", TokenType.KEYWORD03);
    }


    // -------------------------
    // Metodo principal: lê e retorna o próximo token
    // -------------------------
    public Token nextToken() throws LexicalException {
        char currentChar;
        String
                content = ""; // Acumula o lexema (texto do token)
        state = 0;           // Estado inicial

        while (true) {
            // Verificação de fim de arquivo
            if (isEoF()) {
                // Se acabou no meio de um identificador, retorna ele
                if (state == 1) {
                    if (keywords.containsKey(content))
                        return new Token(keywords.get(content), content); // Palavra reservada
                    else if (keywords02.containsKey(content)) {
                        return new Token(keywords02.get(content), content);
                    } else if (keywords03.containsKey(content)) {
                        return new Token(keywords03.get(content), content);
                    } else
                        return new Token(TokenType.IDENTIFIER, content); // Identificador comum
                }
                return null;  // Fim do arquivo: não há mais tokens
            }

            // Lê próximo caractere
            currentChar = nextCharRaw();

            // -------------------------
            // Questão 8: Comentários
            // -------------------------
            if (inMultilineComment) {
                // Fecha comentário de bloco quando encontra
                if (currentChar == '*' && peekChar() == '/') {
                    nextCharRaw();
                    inMultilineComment = false;
                }
                continue;  // Ignora conteúdo dentro do comentário
            }

            // Comentário de linha única (# até o fim da linha)
            if (currentChar == '#') {
                while (!isEoF() && currentChar != '\n' && currentChar != '\r') {
                    currentChar = nextCharRaw();
                }
                continue; // Ignora comentário
            }

            // Comentário de múltiplas linhas /* ... */
            if (currentChar == '/' && peekChar() == '*') {
                boolean hasClosing = false;

                // olha pra frente pra ver se existe um "*/"
                for (int i = pos + 1; i < sourceCode.length; i++) {
                    if (sourceCode[i] == '*' && i + 1 < sourceCode.length && sourceCode[i+1] == '/') {
                        hasClosing = true;
                        break;
                    }
                }

                if (hasClosing) {
                    nextCharRaw(); // consome o '*'
                    inMultilineComment = true;
                    continue; // ignora o conteúdo do comentário
                } else {
                    // não tem fechamento, então trata como dois operadores
                    return new Token(TokenType.MATH_OPERATOR, String.valueOf(currentChar));
                    // o '*' será lido na próxima iteração do autômato
                }
            }


            // -------------------------
            // Questão 9: Erros léxicos
            // -------------------------
            checkIllegalCharacter(currentChar, line, column);

            // -------------------------
            // Autômato finito para tokens
            // -------------------------
            switch(state) {
                case 0:
                    // -------------------------
                    // Questão 1: Identificadores (inclui "_")
                    // -------------------------
                    if(isLetter(currentChar) || currentChar == '_') {
                        content += currentChar;
                        state = 1;
                    }
                    // -------------------------
                    // Questão 6: Números inteiros e decimais
                    // -------------------------
                    else if(isDigit(currentChar)) {
                        content += currentChar;
                        state = 3; // número começa em digito
                    }

                    else if(currentChar == '.') {
                        content += currentChar;
                        state = 3
                        ; // número começa em . logo é um possível
                    }
                    // -------------------------
                    // Questão 2: Operadores matemáticos
                    // -------------------------
                    else if(isMathOperator(currentChar)) {
                        return new Token(TokenType.MATH_OPERATOR, String.valueOf(currentChar));
                    }
                    // -------------------------
                    // Questão 3: Atribuição (=)
                    // Questão 4: Relacionais (==)
                    // -------------------------
                    else if (currentChar == '=') {
                        if (peekChar() == '=') { // "=="
                            char next = nextCharRaw();
                            return new Token(TokenType.REL_OPERATOR, "==");
                        }
                        return new Token(TokenType.ASSIGNMENT, String.valueOf(currentChar)); // "=" simples
                    }
                    // -------------------------
                    // Questão 4: Relacionais (> >= < <= !=)
                    // -------------------------
                    else if (currentChar == '>' || currentChar == '<' || currentChar == '!') {
                        if (peekChar() == '=') { // >=, <=, !=
                            char next = nextCharRaw();
                            return new Token(TokenType.REL_OPERATOR, "" + currentChar + next);
                        } else {
                            if (currentChar == '!') {
                                throw new LexicalException("Erro léxico: caractere ilegal '" + currentChar + "'", line, column);
                            } else {
                                //caso se ja >>
                                return new Token(TokenType.REL_OPERATOR, String.valueOf(currentChar)); // > ou <
                            }
                        }
                    }
                    // -------------------------
                    // Questão 5: Parênteses
                    // -------------------------
                    else if (currentChar == '(') {
                        return new Token(TokenType.LEFT_PAREN, String.valueOf(currentChar));
                    } else if (currentChar == ')') {
                        return new Token(TokenType.RIGHT_PAREN, String.valueOf(currentChar));
                    }
                    else if (currentChar == ':') {
                        return new Token(TokenType.DOISPONTOS, String.valueOf(currentChar));
                    }
                    else if (currentChar == ';') {
                        return new Token(TokenType.PONTOVIRGULA, String.valueOf(currentChar));
                    }
                    // Ignorar espaços, tabulações e quebras de linha
                    else if (Character.isWhitespace(currentChar)) {
                        // não faz nada
                    }
                    break;

                case 1:
                    // Continua identificador
                    if(isLetter(currentChar) || isDigit(currentChar) || currentChar == '_') {
                        content += currentChar;
                    } else {
                        back();
                        state = 2;
                    }
                    break;

                case 2:
                    // Finaliza identificador/palavra reservada
                    back();
                    if(keywords.containsKey(content)) {
                        return new Token(keywords.get(content), content); // Palavra reservada
                    } else if (keywords02.containsKey(content)) {
                        return new Token(keywords02.get(content), content);
                    } else if (keywords03.containsKey(content)) {
                        return new Token(keywords03.get(content), content);
                    }else {
                        return new Token(TokenType.IDENTIFIER, content); // Identificador
                    }

                case 3:
                    if(isDigit(currentChar)) {
                        content += currentChar; // Acumala Digito em content
                    } else if(currentChar == '.') {
                        content += currentChar;
                        state = 4;              // Caso tenha ponto vai para o state 4 que reconhece se termina ou ñ em .
                    } else {
                        back();
                        state = 6;               // finaliza número
                    }
                    break;

                case 4:
                    if(isDigit(currentChar)) {
                        content += currentChar; // Acumala Digito em content
                    } else {
                        // verifica se número termina com .
                        if(content.endsWith(".")) {
                            throw new LexicalException("Número inválido termina com ponto", line, column);
                        } else {
                            back();
                            state = 7;           // finaliza número válido
                        }
                    }
                    break;

                case 6:
                    // RECONHECER NUMBER
                    back();
                    return new Token(TokenType.NUMINT, content);

                case 7:
                    //RECONHECE FLOAT
                    back();
                    return new Token(TokenType.NUMDECIMAL, content);
            }
        }
    }

    // ----------------- Funções auxiliares -----------------
    private boolean isLetter(char c) {
        return (c>='a' && c <= 'z') || (c>='A' && c <= 'Z');
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isMathOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    // Lê próximo caractere e atualiza linha/coluna
    private char nextCharRaw() throws LexicalException {
        if (pos >= sourceCode.length)
            return (char)-1;

        char c = sourceCode[pos++];
        if (c == '\n') {
            line++;
            column = 0;
        } else {
            column++;
        }
        return c;
    }

    // Olha o próximo caractere sem consumir
    private char peekChar() {
        if (pos >= sourceCode.length)
            return (char)-1;
        return sourceCode[pos];
    }

    // Volta uma posição no código
    private void back() {
        pos--;
    }

    private boolean isEoF() {
        return pos >= sourceCode.length;
    }

    // ----------------- Questão 9: Classe de exceção para erros léxicos -----------------
    public static class LexicalException extends Exception {
        private int line;
        private int column;

        public LexicalException(String message, int line, int column) {
            super(message + " Linha: " + line + ", Coluna: " + column);
            this.line = line;
            this.column = column;
        }
        public int getLine() { return line; }
        public int getColumn() { return column; }
    }

    // Verifica se caractere é ilegal
    private void checkIllegalCharacter(char c, int line, int column) throws LexicalException {
        String illegalChars = "@`´ç¨~^$";
        if (illegalChars.indexOf(c) >= 0)
            throw new LexicalException("Erro léxico: caractere ilegal '" + c + "'", line, column);
    }
}
