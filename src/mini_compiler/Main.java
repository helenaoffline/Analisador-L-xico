package mini_compiler;

import lexical.Scanner;
import lexical.Token;

public class Main {

    public static void main(String[] args) {
        try {
            // Usa argumento passado pelo Run Configuration, se houver
            String filename = "/Users/helena/Downloads/projeto_final_analisadores_lexicos/programa2.mc"; // valor padrão
            if(args.length > 0) {
                filename = args[0];
            }

            Scanner sc = new Scanner(filename); // cria o scanner com o arquivo

            Token tk;

            // Loop para capturar todos os tokens do arquivo
            do {
                tk = sc.nextToken();
                System.out.println(tk);
            } while (tk != null);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
