package lexical;

import util.TokenType;

public class Token {
    private TokenType type; // Tipo do token (IDENTIFIER, NUMBER, KEYWORD, etc.)
    private String text;    // Texto exato que foi reconhecido no código-fonte

    // Construtor: recebe tipo e texto
    public Token(TokenType type, String text) {
        this.type = type;
        this.text = text;
    }

    // Getters e setters
    public TokenType getType() {
        return type;
    }

    public void setType(TokenType type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        // Representação textual do token
        // Exemplo: Token [type=IDENTIFIER, text=variavel1]
        return "Token [type=" + type + ", text=" + text + "]";
    }
}
