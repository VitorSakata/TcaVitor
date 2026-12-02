import com.sun.jna.Library;
import com.sun.jna.Native;

public class Menu {

    static boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
    static boolean tecladoPreparado = false;

    public static boolean pressionouTecla() {
        if (windows) {
            return KeboardManager.Crt.INSTANCE._kbhit() != 0;
        }
        KeboardManager.prepararTecladoMacLinux();
        try {
            return System.in.available() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    static void executarStty(String opcoes) {
        try {
            new ProcessBuilder("sh", "-c", "stty " + opcoes + " < /dev/tty").start().waitFor();
        } catch (Exception e) {

        }
    }

    public static final int PRETO      = 0;
    public static final int VERMELHO   = 1;
    public static final int VERDE      = 2;
    public static final int AMARELO    = 3;
    public static final int AZUL       = 4;
    public static final int MAGENTA    = 5;
    public static final int CIANO      = 6;
    public static final int CINZA      = 7;
    public static final int BRANCO     = 15;
    public static final int COR_PADRAO = -1; 

    public static void mudarCor(int cor) {
        if (cor >= 0 && cor <= 255) {
            System.out.print("\033[38;5;" + cor + "m");
        } else {
            System.out.print("\033[39m"); // cor padrão do terminal
        }
    }

    // Função para imprimir o menu com a opção selecionada destacada
    public static void atualizarMenu(int opcaoSelecionada, String[] opcoes, String tituloMenu) {

        SoundManager.tocarSom("Sons/menu.wav", false);

        KeboardManager.limparConsole();
        System.out.println("\n\n\n\n\n\n\n\n\n\n");
        mudarCor(AMARELO);
        System.out.println(AsciiArt.titulo);
        mudarCor(COR_PADRAO);
        mudarCor(MAGENTA);
        System.out.println("\t\t          ───── o quebra-cabeça dos números ─────");
        mudarCor(COR_PADRAO);
        System.out.println();
        System.out.println("\t\t\t");
        System.out.println("\t\t\t  "+tituloMenu+"    ");
        System.out.println("\t\t\t");

        //percorre as opções do menu e imprime cada uma, destacando a opção selecionada 
        for (int i = 0; i < opcoes.length; i++) {
            if (i == opcaoSelecionada) {
                System.out.print("\t\t\t[               ] ");
                mudarCor(VERDE);
                System.out.print(opcoes[i]);
                mudarCor(COR_PADRAO); // volta para a cor padrão
                System.out.println("  ");
            } else {
                System.out.println("\t\t\t  " + opcoes[i] +"  ");
            }
        }
        System.out.println("\t");
        System.out.println();

    }

    public static int escolherOpcao(String[] opcoes, String tituloMenu){

        int opcaoSelecionada = 0;//Guarda o índice da opção destacada. Começa em 0, a primeira opção. Essa variável é o "cursor" do menu.

        atualizarMenu(  opcaoSelecionada, opcoes, tituloMenu);//Desenha o menu pela primeira vez, com a primeira opção destacada. Sem isso, a tela ficaria vazia até o jogador apertar uma tecla.
        
        while (true) {     
            //Verifica se o jogador pressionou alguma tecla. Se sim, lê a tecla e atualiza a opção selecionada de acordo com a tecla pressionada.       
            if ( pressionouTecla()) {
                int teclaPressionada = KeboardManager.obtemTeclaPressionada();     
                
                switch (teclaPressionada) {
                    case 'w':
                    case 'W':
                        opcaoSelecionada--;//Move o cursor para cima, diminuindo o índice da opção selecionada
                        //Se o cursor sair do menu, volta para a última opção
                        if (opcaoSelecionada < 0) {
                            opcaoSelecionada = opcoes.length - 1;
                        }
                        atualizarMenu(opcaoSelecionada, opcoes, tituloMenu);
                        break;  

                    case 's':
                    case 'S':
                        opcaoSelecionada++;//Move o cursor para baixo, aumentando o índice da opção selecionada
                        //Se o cursor sair do menu, volta para a primeira opção
                        if (opcaoSelecionada >= opcoes.length) {
                            opcaoSelecionada = 0;
                        }
                        atualizarMenu(opcaoSelecionada, opcoes, tituloMenu);
                        break;

                    case 13: // Enter
                        return opcaoSelecionada;
                    case 27: // ESC
                        return -1; 
                }
                
            }
            
        }
    }

    public static void menuManager() {
        String [] opcoes = {            
            "NOVO JOGO        ",
            "CARREGAR JOGO    ",
            "CONFIGURAÇÕES    ",
            "RESOLVER SOZINHO ",
        }; 

        while (true) {

            int opcaoSelecionada = escolherOpcao(opcoes, "MENU PRINCIPAL");

            switch (opcaoSelecionada) {
                case 0:
                    KeboardManager.limparConsole();
                    TabuleiroManager.jogar();
                    break;
                case 1:
                    KeboardManager.limparConsole();
                    TabuleiroManager.carregarJogo();
                    break;
                case 2:
                    configManagers();
                    break;
                case 3:
                    KeboardManager.limparConsole();
                    int[][] tab = TabuleiroManager.criarMatrizInteira(tamanho);
                    TabuleiroManager.embaralharTabuleiroInteiro(tab, embaralhamentos);
                    ResolverSozinho.resolverEMostrar(tab, 500);
                    break;
                case -1:
                    KeboardManager.limparConsole();
                    mudarCor(AMARELO);
                    System.out.println(AsciiArt.msgAdeusEsc);
                    SoundManager.tocarSom("Sons/menuEsc.wav", true);
                    mudarCor(COR_PADRAO);
                    System.exit(0);
                    break;
                default:
                    System.out.println("\n\nOpção inválida.\n\n");
                    break;

            }

            KeboardManager.limparConsole();
        }
    }

    public static void configManagers() {
        String [] opcoes = {            
            "TAMANHO          ",
            "DIFICULDADE      ",
        };

        while (true) {

            int opcaoSelecionada = escolherOpcao(opcoes, "CONFIGURAÇÕES");

            switch (opcaoSelecionada) {
                case 0:
                    tamanhoManager();
                    break;
                case 1:
                    dificuldadeManager();
                    break;
                case -1:
                    return; 
                default:
                    System.out.println("\n\nOpção inválida.\n\n");
                    break;
            }
        }
    }


    public static int tamanho = 4;

    public static void tamanhoManager() {
        String [] opcoes = {            
            "3x3              ",
            "4x4              ",
            "MODO DESAFIO 5x5 ",
        };

        while (true) {

            int opcaoSelecionada = escolherOpcao(opcoes, "TAMANHO DO TABULEIRO");

            switch (opcaoSelecionada){
                case 0:
                    tamanho = 3;
                    return;
                case 1:
                    tamanho = 4;
                    return;
                case 2:
                    tamanho = 5;
                    return;
                case -1:
                    return; 
                default:
                    System.out.println("\n\nOpção inválida.\n\n");
                    break;
            }
        }
    }

    public static int embaralhamentos = 200;

    public static void dificuldadeManager() {
        String [] opcoes = {            
            "FÁCIL            ",
            "MÉDIO            ",
            "DIFÍCIL (Não recomendado no modo 5x5)         ",
        };

        while (true) {

            int opcaoSelecionada = escolherOpcao(opcoes, "DIFICULDADE DO JOGOO");

            switch (opcaoSelecionada){
                case 0:
                    embaralhamentos = 30;
                    return;
                case 1:
                    embaralhamentos = 100;
                    return;
                case 2:
                    embaralhamentos = 300;
                    return;
                case -1:
                    return; 
                default:
                    System.out.println("\n\nOpção inválida.\n\n");
                    break;
            }
        }
    }
}