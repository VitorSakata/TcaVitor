public class ResolverSozinho {


    public static int[] dLinha  = {-1, 1, 0, 0};
    public static int[] dColuna = {0, 0, -1, 1};
    public static int[] oposto  = {1, 0, 3, 2}; 
    public static String[] nomes = {"vazio para CIMA", "vazio para BAIXO", "vazio para a ESQUERDA", "vazio para a DIREITA"};

    public static int[] jogadas = new int[500];
    public static int totalJogadas = 0;

    //calcula a distancia de cadapeça do tabuleiro até a posição correta (distancia de manhattan)
    public static int manhattan(int[][] tab) {
        int tamanho = tab.length;
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                int valor = tab[i][j];
                if (valor != 0) {
                    int linhaCerta  = (valor - 1) / tamanho;// divisao (/) = quantas linhas completas passaram = a linha
                    int colunaCerta = (valor - 1) % tamanho;// resto (%) = quantas posições sobraram na linha = a coluna
                    soma += Math.abs(i - linhaCerta) + Math.abs(j - colunaCerta);//calcula a distancia de manhattan e soma
                }
            }
        }
        return soma;
    }

    //devolve um novo tabuleiro com o espaço vazio movido na direção d (0 = cima, 1 = baixo, 2 = esquerda, 3 = direita)
    public static int[][] mover(int[][] tab, int d) {
        int tamanho = tab.length;

        int linhaVazia = 0;
        int colunaVazia = 0;
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tab[i][j] == 0) {
                    linhaVazia = i;
                    colunaVazia = j;
                }
            }
        }

        //calcula para onde o vazio vai se moveer
        int novaLinha  = linhaVazia  + dLinha[d];
        int novaColuna = colunaVazia + dColuna[d];

        if (novaLinha < 0 || novaLinha >= tamanho || novaColuna < 0 || novaColuna >= tamanho) {
            return null;
        }


        //faz uma copia do tabuleiro para buscar o caminho correto sem alterar o tabuleiro original
        int[][] novo = new int[tamanho][tamanho];
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                novo[i][j] = tab[i][j];
            }
        }

        novo[linhaVazia][colunaVazia] = novo[novaLinha][novaColuna];
        novo[novaLinha][novaColuna] = 0;
        return novo;
    }

    //busca recursiva para encontrar a solução do tabuleiro
    //Os parâmetros são: tab: o tabuleiro atual / feitas: quantas jogadas já foram feitas para chegar aqui. / limite: máximo de jogadas permitido nesta rodada. / ultima: a última direção usada (-1 se ainda não houve jogada).
    public static boolean buscar(int[][] tab, int feitas, int limite, int ultima) {

        int falta = manhattan(tab);//estima quantas jogadas ainda faltam para resolver o tabuleiro

        if (falta == 0) {
            totalJogadas = feitas;
            return true;
        }
        if (feitas + falta > limite) {
            return false;
        }

        //testa todas as direções possíveis
        for (int d = 0; d < 4; d++) {

            if (ultima != -1 && d == oposto[ultima]) {
                continue;
            }

            int[][] novo = mover(tab, d);//gera um novo tabuleiro e so continua a busca se o movimento for válido

            if (novo != null) {
                jogadas[feitas] = d;  

                if (buscar(novo, feitas + 1, limite, d)) {//chama a si mesma com o novo tabuleiro, uma jogada a mais feita e o d como ultima direção usada
                    return true;
                }
            }
        }

        return false;
    }
    
    public static void resolver(int[][] tab) {
        int limite = manhattan(tab);//primeiro limite é a menor quantidade de jogadas que faltam para resolver o tabuleiro, segundo a heurística de manhattan

        //se n achou a solução com o limite atual, aumenta o limite e tenta novamente até achar a solução
        while (buscar(tab, 0, limite, -1) == false) {
            limite++;
        }
    }

    public static void imprimir(int[][] mat) {
        int tamanho = mat.length;
        int largura = 6;

        Menu.mudarCor(Menu.AMARELO);
        TabuleiroManager.imprimirLinhaSeparadora(tamanho, largura, "╔", "╦", "╗");

        for (int i = 0; i < tamanho; i++) {
            System.out.print("\t\t║");
            for (int j = 0; j < tamanho; j++) {
                Menu.mudarCor(Menu.COR_PADRAO);
                if (mat[i][j] == 0) {
                    System.out.print(" ".repeat(largura));
                } else {
                    System.out.printf("%" + (largura - 1) + "d ", mat[i][j]);
                }
                Menu.mudarCor(Menu.AMARELO);
                System.out.print("║");
            }
            System.out.println();

            if (i < tamanho - 1) {
                TabuleiroManager.imprimirLinhaSeparadora(tamanho, largura, "╠", "╬", "╣");
            }
        }

        TabuleiroManager.imprimirLinhaSeparadora(tamanho, largura, "╚", "╩", "╝");
        Menu.mudarCor(Menu.COR_PADRAO);
    }

    public static void resolverEMostrar(int[][] tabuleiro, int esperaMs) {

        KeboardManager.limparConsole();
        System.out.printf("\n\n\n\n\n\n\n\n\n\n\n\n\n");
        System.out.println("\t\tTabuleiro inicial:\n");
        imprimir(tabuleiro);

        resolver(tabuleiro);

        if (totalJogadas == 0) {
            System.out.println("O tabuleiro já está resolvido!");
            return;
        }

        int[][] tab = tabuleiro;

        for (int i = 0; i < totalJogadas; i++) {
            int d = jogadas[i];
            tab = mover(tab, d);

            KeboardManager.limparConsole();
            SoundManager.tocarSom("Sons/mover.wav", false);

            System.out.printf("\n\n\n\n\n\n\n\n\n\n\n\n\n");
            System.out.println("\t\tJogada perfeita " + (i + 1) + " de " + totalJogadas + ": " + nomes[d] + "\n");
            imprimir(tab);

            try {
                Thread.sleep(esperaMs);
            } catch (InterruptedException e) {
            }
        }

        System.out.println("Resolvido em " + totalJogadas + " jogadas!");
    }
}

