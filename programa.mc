// Teste do scanner (sem acentos)

// 1-Declaracao de variaveis
int idade = 25;
float altura = 1.75;
char inicial = 'M';
string nome = "Maelson";

// 2-Operacoes aritmeticas
int soma = idade + 5;
float media = (altura + 1.65) / 2;

// 3-Estruturas de decisao
if (idade > 18) {
    print("Maior de idade");
} else {
    print("Menor de idade");
}

// 4-Estrutura de repeticao
for (int i = 0; i < 5; i = i + 1) {
    print(i);
}

// 5-Funcao simples
function saudacao(string pessoa) {
    print("Ola, " + pessoa);
}
saudacao(nome);

// 6-Operadores relacionais
if (altura >= 1.70 && idade < 30) {
    print("Perfil jovem e alto");
}

// 7-Comentarios
// Este e um comentario de linha
/*
   Este e um comentario
   de multiplas linhas
*/

// 8-Operadores logicos
bool resultado = (idade > 20) || (altura < 1.60);

// 9-Comandos de entrada e saida simulados
input("Digite seu nome: ");
print("Bem-vindo!");


