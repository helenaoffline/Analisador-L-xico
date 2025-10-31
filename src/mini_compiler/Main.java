package mini_compiler;

import exceptions.SyntacticException;
import lexical.Scanner;
import lexical.Token;
import syntactic.Parser;
import exceptions.SyntacticException;

public class Main {

    public static void main(String[] args) throws Scanner.LexicalException {
        Scanner sc = new Scanner("/Users/helena/Desktop/UNIPE 2025-2/analisadores/projeto_final_analisadores_lexicos/programa.mc");
        try {
            Parser parser = new Parser(sc);
            parser.E();
            System.out.println("Compilation successful");
        } catch (SyntacticException e) {
            System.out.println("Syntactic error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}
