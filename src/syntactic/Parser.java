package syntactic;

import exceptions.SyntacticException;
import lexical.Scanner;
import lexical.Token;
import util.TokenType;

public class Parser {

    private Scanner scanner;
    private Token token;

    public Parser(Scanner scanner) throws Exception {
        this.scanner = scanner;
        token = this.scanner.nextToken();
    }
/*
    public void E() throws Exception {

        T();
        El();
    }

 */
public void E() throws Exception {
    while(token != null) {
        if(token.getType() == TokenType.KEYWORD02) {
            declaracao();
        } else if(token.getType() == TokenType.IDENTIFIER) {
            atribuicao();
        } else {
            throw new SyntacticException(
                    "Expected declaration or assignment, found " + token.getType() + "("+token.getText()+")"
            );
        }
    }
}


    public void El() throws Exception {
        if(token != null) {
            OP();
            T();
            El();
            declaracao();
        }
    }

    public void T() throws Exception, SyntacticException {
        if(token == null) {
            return;
        } else if(token.getType() == TokenType.IDENTIFIER || token.getType() == TokenType.NUMBER) {
            token = scanner.nextToken();
        } else {
            throw new SyntacticException("Expected ID or Number, found " + token.getType() + "("+token.getText()+")");
        }

    }

    public void OP() throws Exception, SyntacticException {
        if(token.getType() == TokenType.MATH_OPERATOR) {
            token = scanner.nextToken();
        } else {
            throw new SyntacticException("Expected MATH_OPERATOR, found " + token.getType() + "("+token.getText()+")");
        }
    }

    public void declaracao () throws Exception, SyntacticException {
        if(token.getType() == TokenType.KEYWORD02) {
            token = scanner.nextToken();
            if(token.getType() == TokenType.IDENTIFIER) {
                token = scanner.nextToken();
                if(token.getType() == TokenType.DOISPONTOS) {
                    token = scanner.nextToken();
                    if(token.getType() == TokenType.KEYWORD03 || token.getText().equals("float")) {
                        token = scanner.nextToken();
                        if(token.getType() == TokenType.PONTOVIRGULA) {
                            token = scanner.nextToken();
                        }else {
                            throw new SyntacticException("Expected ';' after the declaration, found" + token.getType() + "("+token.getText()+")");
                        }
                    }
                    else {
                        throw new SyntacticException("Expected 'number'|| 'float' after the, found" + token.getType() + "("+token.getText()+")");
                    }
                }else{
                    throw new SyntacticException("Expected ':' after the ID, found" + token.getType() + "("+token.getText()+")");
                }
            }else {
                throw new SyntacticException("Expected ID or Number, found " + token.getType() + "("+token.getText()+")");
            }
        }
    }

    public void atribuicao () throws Exception, SyntacticException {
        if(token.getType() == TokenType.IDENTIFIER) {
            token = scanner.nextToken();
            if(token.getType() == TokenType.ASSIGNMENT) {
                token = scanner.nextToken();
                expressaoAritmetica01();
                if (token == null) {
                    throw new SyntacticException("Expected ';' after declaration, found EOF");
                }
                if (token.getType() == TokenType.PONTOVIRGULA) {
                    token = scanner.nextToken();
                } else {
                    throw new SyntacticException(
                            "Expected ';' after declaration, found " +
                                    token.getType() + " (" + token.getText() + ")"
                    );
                }

            }else {
                throw new SyntacticException("Expected =, found " + token.getType() + "("+token.getText()+")");
            }
        }
    }

    public void fator ()  throws Exception, SyntacticException {
        if(token.getType() == TokenType.NUMINT || token.getType() == TokenType.NUMDECIMAL || token.getType() == TokenType.IDENTIFIER){
            token = scanner.nextToken();
        }else if (token.getType() == TokenType.LEFT_PAREN) { // Espera '('
            token = scanner.nextToken(); // Consome o '('
            expressaoAritmetica01();                // Chama a regra da Expressão (expression())
            if (token != null && token.getType() == TokenType.RIGHT_PAREN) { // Espera ')'
                token = scanner.nextToken(); // Consome o ')'
            } else {
                throw new SyntacticException("Expected ')', found " + (token != null ? token.getType() + " ("+token.getText()+")" : "EOF"));
            }
        } else {
            throw new SyntacticException("Expected Factor (Number, ID, or '('), found " + token.getType() + " ("+token.getText()+")");
        }
    }
    //
    public void termo01() throws Exception, SyntacticException {
        fator();
        termo02();
    }
    public void termo02() throws Exception, SyntacticException {
        if (token.getText().equals("*") || token .getText().equals("/")) {
            token = scanner.nextToken();
            fator();
            termo02();
        }
    }
    public void expressaoAritmetica01() throws Exception, SyntacticException {
        termo01();
        expressaoAritmetica02();
    }
    public void expressaoAritmetica02() throws Exception, SyntacticException {
        if (token.getText().equals("+") || token .getText().equals("-")) {
            token = scanner.nextToken();
            termo01();
            expressaoAritmetica02();
        }
    }

    public void expressaoAritmetica () throws Exception, SyntacticException {
        if(token.getType() == TokenType.EXPRESSAOARITMETICA) {
            token = scanner.nextToken();
            if (token.getText().equals("+")||token.getText().equals("-")) {
                token = scanner.nextToken();
                if (token.getType() == TokenType.TERMO) {
                    token = scanner.nextToken();
                    if(token.getText().equals(";")) {
                        token = scanner.nextToken();
                    }else {
                        throw new SyntacticException("Expected ';' after the declaration, found" + token.getType() + "("+token.getText()+")");
                    }
                }else {
                    throw new SyntacticException("Expected TERMO, found " + token.getType() + "("+token.getText()+")");
                }
            }else {
                throw new SyntacticException("Expected + or -, found " + token.getType() + "("+token.getText()+")");
            }
        }else {
            if (token.getType() == TokenType.TERMO){
                token = scanner.nextToken();
            }
        }
    }











}
