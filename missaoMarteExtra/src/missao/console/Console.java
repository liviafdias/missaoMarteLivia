package missao.console;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

import missao.jogo.Missao;
import missao.modelo.Dificuldade;
import missao.modelo.ElementoEspacial;
import missao.modelo.Mapa;
import missao.modelo.Nave;
import missao.modelo.Passageiro;
import missao.modelo.Pontuacao;
import missao.ranking.Ranking;

/**
 * Toda a conversa com o terminal passa por aqui: leitura do teclado com as
 * validacoes de entrada e desenho do mapa, menu, status e ranking.
 *
 * Nenhuma classe de modelo ou de regra chama System.out ou Scanner, o que
 * permitiria trocar o console por outra interface sem tocar no jogo.
 */
public class Console {

    private static final String LINHA = "================================================================";
    private static final char SIMBOLO_BASE = 'L';
    private static final char SIMBOLO_VAZIO = '.';

    private final Scanner scanner;

    public Console(Scanner scanner) {
        this.scanner = scanner;
    }

    // ------------------------------------------------------------------
    // Entrada: leitura e validacao
    // ------------------------------------------------------------------

    /** Devolve string vazia no fim da entrada, em vez de lancar excecao. */
    public String lerLinha() {
        try {
            return scanner.nextLine().trim();
        } catch (NoSuchElementException e) {
            return "";
        }
    }

    public String lerLinha(String prompt) {
        System.out.print(prompt);
        return lerLinha();
    }

    public char lerComando(String prompt) {
        String linha = lerLinha(prompt);
        return linha.isEmpty() ? '\0' : Character.toLowerCase(linha.charAt(0));
    }

    public String lerNome(String prompt, String padrao) {
        String nome = lerLinha(prompt);
        if (nome.isEmpty()) {
            return padrao;
        }
        // virgulas e aspas quebrariam o JSON do ranking
        return nome.replace("\"", "").replace(",", " ").trim();
    }

    /** Enter usa o valor padrao; texto invalido ou fora da faixa pede de novo. */
    public int lerInteiro(String prompt, int minimo, int maximo, int padrao) {
        while (true) {
            String linha = lerLinha(prompt);
            if (linha.isEmpty()) {
                System.out.printf("Usando o valor padrão: %d%n", padrao);
                return padrao;
            }
            try {
                int valor = Integer.parseInt(linha);
                if (valor < minimo || valor > maximo) {
                    System.out.printf("Informe um número entre %d e %d.%n", minimo, maximo);
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite apenas números.");
            }
        }
    }

    public Mapa lerMapa() {
        int tamanho = lerInteiro(
                String.format("Tamanho do mapa de %d a %d (Enter para %d): ",
                        Mapa.TAMANHO_MINIMO, Mapa.TAMANHO_MAXIMO, Mapa.TAMANHO_PADRAO),
                Mapa.TAMANHO_MINIMO, Mapa.TAMANHO_MAXIMO, Mapa.TAMANHO_PADRAO);
        return new Mapa(tamanho);
    }

    public Dificuldade lerDificuldade() {
        while (true) {
            String linha = lerLinha("Dificuldade - (F)ácil, (M)édio ou (D)ifícil (Enter para Médio): ");
            try {
                return Dificuldade.fromTexto(linha);
            } catch (IllegalArgumentException e) {
                System.out.println("Dificuldade inválida! Digite F, M ou D.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Saida: menus, mapa e ranking
    // ------------------------------------------------------------------

    public void mostrarMenu() {
        System.out.println(LINHA);
        System.out.println("           MISSÃO MARTE UNIFOR - MENU PRINCIPAL");
        System.out.println(LINHA);
        System.out.println("1. Nova missão");
        System.out.println("2. Ranking");
        System.out.println("3. Apagar ranking");
        System.out.println("4. Sair");
        System.out.println(LINHA);
    }

    public void mostrarInstrucoes() {
        System.out.println();
        System.out.println("Bem-vindo à Missão Marte Unifor! Sua nave foi selecionada para uma");
        System.out.println("expedição de resgate e pesquisa na superfície marciana.");
        System.out.println();
        System.out.println("Objetivo:");
        System.out.println(" - Encontrar e embarcar todos os passageiros");
        System.out.println(" - Evitar colisões com asteroides e inimigos");
        System.out.println(" - Voltar à plataforma de pouso (0,0) para concluir");
        System.out.println(" - Manter a pontuação acima de zero");
        System.out.println();
        System.out.println("Comandos:");
        System.out.println(" - w/s/a/d: mover a nave (cada movimento custa 1 ponto)");
        System.out.println(" - c: embarcar passageiro na posição atual");
        System.out.println(" - q: abandonar a missão");
        System.out.println();
    }

    public void mostrarLegenda() {
        System.out.println("Legenda:");
        System.out.println(" - ^ = Nave        - L = Plataforma de pouso");
        System.out.println(" - o = Asteroide   - + = Inimigo");
        System.out.println(" - P = Professor   - E = Engenheiro   - A = Astronauta");
        System.out.println(" - . = Vazio");
        System.out.println();
    }

    public void mostrarConfiguracao(Dificuldade dificuldade, Mapa mapa) {
        System.out.println();
        System.out.printf("Dificuldade: %s | Mapa: %d a %d | Pontos iniciais: %d | Vidas: %d%n",
                dificuldade, mapa.getMin(), mapa.getMax(),
                dificuldade.getPontosIniciais(), dificuldade.getVidas());
        System.out.println(LINHA);
    }

    public void desenharMapa(Missao missao) {
        Mapa mapa = missao.getMapa();
        System.out.println();
        System.out.println("======================== MAPA DA MISSÃO ========================");
        System.out.print("    ");
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            System.out.printf(" %2d", x);
        }
        System.out.println();
        System.out.print("    ");
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            System.out.print(" __");
        }
        System.out.println();

        for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
            System.out.printf("%3d|", y);
            for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
                System.out.printf(" %2c", simboloDaCasa(missao, x, y));
            }
            System.out.println();
        }
        mostrarResumoDePassageiros(missao);
    }

    /** Polimorfismo no lugar da cadeia de instanceof da versao anterior. */
    private char simboloDaCasa(Missao missao, int x, int y) {
        ElementoEspacial elemento = missao.elementoEm(x, y);
        if (elemento != null) {
            return elemento.getSimbolo();
        }
        if (missao.getMapa().ehBase(x, y)) {
            return SIMBOLO_BASE;
        }
        return SIMBOLO_VAZIO;
    }

    /**
     * Mostra apenas quantos passageiros de cada tipo faltam.
     * Listar as coordenadas exatas, como antes, entregava o jogo.
     */
    private void mostrarResumoDePassageiros(Missao missao) {
        if (missao.todosEmbarcados()) {
            System.out.println("Todos os passageiros foram resgatados. Retorne à plataforma de pouso (0,0)!");
            return;
        }
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (Passageiro p : missao.getPassageiros()) {
            contagem.merge(p.getTipo(), 1, Integer::sum);
        }
        StringBuilder resumo = new StringBuilder("A resgatar: ");
        boolean primeiro = true;
        for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
            if (!primeiro) {
                resumo.append(" | ");
            }
            resumo.append(entrada.getValue()).append("x ").append(entrada.getKey());
            primeiro = false;
        }
        System.out.println(resumo);
    }

    public void mostrarStatus(Missao missao, Pontuacao pontuacao, String piloto) {
        Nave nave = missao.getNave();
        System.out.printf("Piloto: %s | Nave em (%d,%d) | Pontos: %d | A bordo: %d/%d | Restantes: %d | Vidas: %d%n",
                piloto, nave.getX(), nave.getY(), pontuacao.getValor(),
                nave.getQuantidadeEmbarcada(), nave.getCapacidade(),
                missao.getPassageiros().size(), nave.getVidas());
    }

    public void mostrarRanking(Ranking ranking) {
        System.out.println();
        if (ranking.vazio()) {
            System.out.println("Ranking vazio. Seja o primeiro a marcar pontos!");
            return;
        }
        System.out.println("Ranking Top " + Ranking.TAMANHO + ":");
        List<Ranking.Entry> entradas = ranking.getEntradas();
        for (int i = 0; i < entradas.size(); i++) {
            Ranking.Entry e = entradas.get(i);
            System.out.printf("%d. %-15s %3d pontos | %-7s | %d resgatados | %s%n",
                    i + 1, e.getNome(), e.getPontuacao(), e.getDificuldade(),
                    e.getPassageirosResgatados(), e.getDataHoraFormatada());
        }
    }

    public void mostrarMensagem(String mensagem) {
        System.out.println(mensagem);
    }

    public void mostrarErro(String mensagem) {
        System.out.println("[!] " + mensagem);
    }

    public void linhaEmBranco() {
        System.out.println();
    }
}
