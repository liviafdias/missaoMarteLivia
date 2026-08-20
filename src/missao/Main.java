package missao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {
        Random random = new Random();
        Path rankingPath = Paths.get("ranking.json");
        List<RankingEntry> ranking = loadRanking(rankingPath);
        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Escolha uma opção: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            char cmd = line.charAt(0);
            switch (cmd) {
                case '1':
                    printInstrucoes();
                    printLegenda();
                    playAgain(random, scanner, ranking, rankingPath);
                    break;
                case '2':
                    if (ranking.isEmpty()) {
                        System.out.println("Ranking vazio. Seja o primeiro a marcar pontos!");
                    } else {
                        System.out.println();
                        System.out.println("Ranking Top 5:");
                        printRanking(ranking);
                    }
                    break;
                case '3':
                    resetRanking(rankingPath, ranking);
                    break;
                case '4':
                    running = false;
                    System.out.println("Encerrando jogo Missão Marte Unifor...");
                    break;
                default:
                    System.out.println("Opção inválida. Escolha 1, 2, 3 ou 4.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("================================================================");
        System.out.println("           MISSÃO MARTE UNIFOR - MENU PRINCIPAL");
        System.out.println("================================================================");
        System.out.println("1. Nova missão");
        System.out.println("2. Ranking");
        System.out.println("3. Apagar ranking");
        System.out.println("4. Sair");
        System.out.println("================================================================");
    }

    private static void printInstrucoes() {
        System.out.println();
        System.out.println("Bem-vindo à Missão Marte Unifor! Sua nave foi selecionada para uma expedição de resgate e pesquisa na superfície marciana.");
        System.out.println("Seu objetivo é localizar e embarcar todos os passageiros necessários para completar a missão antes que o seu tempo (pontuação) chegue a zero.");
        System.out.println();
        System.out.println("Objetivo:");
        System.out.println(" - Mover a nave pelo mapa");
        System.out.println(" - Encontrar e embarcar todos os passageiros");
        System.out.println(" - Evitar colisões com asteroides");
        System.out.println(" - Manter a pontuação acima de zero");
        System.out.println();
        System.out.println("Comandos:");
        System.out.println(" - w: mover para cima");
        System.out.println(" - s: mover para baixo");
        System.out.println(" - a: mover para a esquerda");
        System.out.println(" - d: mover para a direita");
        System.out.println(" - c: embarcar passageiro na posição atual");
        System.out.println(" - q: sair do jogo");
        System.out.println();
    }

    private static void printLegenda() {
        System.out.println("Legenda:");
        System.out.println(" - ^ = Nave");
        System.out.println(" - L = Base");
        System.out.println(" - + = Inimigo");
        System.out.println(" - o = Asteroide");
        System.out.println(" - P = Professor");
        System.out.println(" - E = Engenheiro");
        System.out.println(" - A = Astronauta");
        System.out.println(" - . = Vazio");
        System.out.println();
    }

    private static void resetRanking(Path rankingPath, List<RankingEntry> ranking) {
        try {
            Files.deleteIfExists(rankingPath);
            ranking.clear();
            System.out.println("Histórico de ranking apagado!");
        } catch (IOException e) {
            System.out.println("Não foi possível resetar o ranking: " + e.getMessage());
        }
    }

    private static void playAgain(Random random, Scanner scanner, List<RankingEntry> ranking, Path rankingPath) {
        System.out.print("Digite o nome do piloto: ");
        String pilotoNome = scanner.nextLine().trim();
        if (pilotoNome.isEmpty()) {
            pilotoNome = "Piloto Anônimo";
        }

        System.out.print("Digite um número para o tamanho do mapa (ex: 5 cria um mapa de -5 a +5): ");
        int tamanho = Integer.parseInt(scanner.nextLine().trim());
        int minX = -tamanho;
        int maxX = tamanho;
        int minY = -tamanho;
        int maxY = tamanho;

        Dificuldade dificuldade = null;
        boolean dificuldadeValida = false;
        while (!dificuldadeValida) {
            System.out.print("Escolha o nível de dificuldade (Fácil - Médio - Difícil): ");
            String entrada = scanner.nextLine().trim().toUpperCase();
            String entradaNormalizada = Normalizer.normalize(entrada, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            System.out.println("================================================================");
            System.out.println();
            try {
                dificuldade = Dificuldade.valueOf(entradaNormalizada);
                dificuldadeValida = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Dificuldade inválida! Digite Fácil, Médio ou Difícil.");
            }
        }
       
        Missao missao = criarNovaMissao(random, minX, maxX, minY, maxY, dificuldade);
        Nave nave = missao.getNave();
        int score = dificuldade.getPontosIniciais();
        boolean running = true;

        while (running) {
            desenharMapa(missao, minX, maxX, minY, maxY, score, pilotoNome);
            System.out.printf("Nave em (%d,%d) | Pontos: %d | Passageiros a bordo: %d | Passageiros restantes: %d | Vidas restantes: %d\n",
                    nave.getX(), nave.getY(), score, nave.getPassageiros().size(), missao.todosEmbarcados() ? 0 : missao.getPassageiros().size(), nave.getVidas());

            System.out.print("Para onde ir? ");
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.isEmpty()) continue;
            char cmd = line.charAt(0);
            switch (cmd) {
                case 'w': nave.moveUp(); score--; break;
                case 's': nave.moveDown(); score--; break;
                case 'a': nave.moveLeft(); score--; break;
                case 'd': nave.moveRight(); score--; break;
                case 'c': {
                    Passageiro p = missao.passagemNaPosicao();
                    if (p == null) {
                        System.out.println("Nenhum passageiro nesta posição.");
                    } else {
                        boolean ok = missao.embarcarPassageiroNaPosicao();
                        if (ok) {
                            score += p.getPontuacao();
                            System.out.printf("Passageiro embarcado. +%d pontos! %n", p.getPontuacao());
                        } else {
                            System.out.println("Nave cheia, não foi possível embarcar.");
                        }
                    }
                    break;
                }
                case 'q': running = false; break;
                default: System.out.println("Comando desconhecido.");
            }

            missao.moverInimigos(random, minX, maxX, minY, maxY);

            if (missao.verificaColisao()) {
                nave.perderVida();
                if (nave.getVidas() > 0) {
                    System.out.printf("Colisão! Vidas restantes: %d %n", nave.getVidas());
                    continue;
                } else {
                    System.out.println("Vidas zeradas. Game over!");
                    break;
                }
            }

            if (score <= 0) {
                System.out.println("Pontuação zerada. Game over!");
                break;
            }

            if (missao.todosEmbarcados() && nave.getX() == 0 && nave.getY() == 0) {
                System.out.println("Todos os passageiros embarcados! Missão concluída com sucesso.");
                System.out.printf("Pontuação final: %d\n", score);
                if (score > 0 && isTopScore(ranking, score)) {
                    String dataHoraAtual = java.time.LocalDateTime.now().toString();
                    int nPassageirosEmbarcados = nave.getPassageiros().size();
                    ranking.add(new RankingEntry(pilotoNome, score, dataHoraAtual, nPassageirosEmbarcados, dificuldade));

                    List<RankingEntry> rankingOrdenado = ranking.stream()
                            .sorted(Comparator.comparingInt((RankingEntry e) -> e.score).reversed())
                            .limit(5)
                            .collect(Collectors.toList());
                    ranking.clear();
                    ranking.addAll(rankingOrdenado);

                    saveRanking(rankingPath, ranking);
                    // System.out.println("Novo ranking salvo! Você está entre os 5 maiores pontuadores.");
                }
                break;
            } else if (missao.todosEmbarcados() && (nave.getX() != 0 || nave.getY() != 0)) {
                System.out.println("Todos os passageiros embarcados! Volte a base para concluir a missão.");
            }
        }

        if (!ranking.isEmpty()) {
            System.out.println();
            System.out.println("Ranking Top 5:");
            printRanking(ranking);
        } else {
            System.out.println();
            System.out.println("Ranking vazio. Seja o primeiro a marcar pontos!");
        }
    }

    private static void printRanking(List<RankingEntry> ranking) {
        int position = 1;
        for (RankingEntry entry : ranking) {
            String dataNormalizada = entry.dataHora.substring(0, 10);
            System.out.printf("%d. %s - %d pontos (%s, %s)%n", position++, entry.name, entry.score, entry.dificuldade, dataNormalizada);
        }
    }

    private static Missao criarNovaMissao(Random random, int minX, int maxX, int minY, int maxY, Dificuldade dificuldade) {
        Nave nave = new Nave("A-1", dificuldade.getQuantidadePassageiros());
        Missao missao = new Missao(nave);

        while (missao.getPassageiros().size() < dificuldade.getQuantidadePassageiros()) {
            int x = random.nextInt(maxX - minX + 1) + minX;
            int y = random.nextInt(maxY - minY + 1) + minY;
            if (x == nave.getX() && y == nave.getY()) continue;
            if (posicaoOcupada(missao, x, y)) continue;

            int tipoIndex = missao.getPassageiros().size() % 3;
            if (tipoIndex == 0) {
                missao.addPassageiro(new Professor("Professor " + (missao.getPassageiros().size() + 1), x, y));
            } else if (tipoIndex == 1) {
                missao.addPassageiro(new Engenheiro("Engenheiro " + (missao.getPassageiros().size() + 1), x, y));
            } else {
                missao.addPassageiro(new Astronauta("Astronauta " + (missao.getPassageiros().size() + 1), x, y));
            }
        }

        while (missao.getAsteroides().size() < dificuldade.getQuantidadeAsteroides()) {
            int x = random.nextInt(maxX - minX + 1) + minX;
            int y = random.nextInt(maxY - minY + 1) + minY;
            if (x == nave.getX() && y == nave.getY()) continue;
            if (posicaoOcupada(missao, x, y)) continue;
            missao.addAsteroide(new Asteroide(x, y));
        }

        while (missao.getInimigos().size() < 2) {
            int x = random.nextInt(maxX - minX + 1) + minX;
            int y = random.nextInt(maxY - minY + 1) + minY;
            if (x == nave.getX() && y == nave.getY()) continue;
            if (posicaoOcupada(missao, x, y)) continue;
            missao.addInimigo(new Inimigo(x, y));
        }

        return missao;
    }

    private static boolean posicaoOcupada(Missao missao, int x, int y) {
        if (missao.getNave().getX() == x && missao.getNave().getY() == y) return true;
        for (Passageiro p : missao.getPassageiros()) {
            if (p.getX() == x && p.getY() == y) return true;
        }
        for (Asteroide a : missao.getAsteroides()) {
            if (a.getX() == x && a.getY() == y) return true;
        }
        for (Inimigo i : missao.getInimigos()) {
            if (i.getX() == x && i.getY() == y) return true;
        }
        return false;
    }

    private static void desenharMapa(Missao missao, int minX, int maxX, int minY, int maxY, int score, String pilotoNome) {
        System.out.println();
        System.out.printf("======================== MAPA DA MISSÃO ========================");
        //System.out.printf("Mapa da Missão (Pontos: %d) - Piloto: %s%n", score, pilotoNome);
        System.out.println();
        System.out.print("    ");
        for (int x = minX; x <= maxX; x++) {
            System.out.printf(" %2d", x);
        }
        System.out.println();
        System.out.print("    ");
        for (int x = minX; x <= maxX; x++) {
            System.out.print(" __");
        }
        System.out.println();

        for (int y = minY; y <= maxY; y++) {
            System.out.printf("%3d|", y);
            for (int x = minX; x <= maxX; x++) {
                char symbol = '.';
                if (missao.getNave().getX() == x && missao.getNave().getY() == y) {
                    symbol = '^';
                } else if (x == 0 && y == 0) {
                    symbol = 'L';
                } else {
                    for (Passageiro p : missao.getPassageiros()) {
                        if (p.getX() == x && p.getY() == y) {
                            if (p instanceof Engenheiro) {
                                symbol = 'E';
                            } else if (p instanceof Professor) {
                                symbol = 'P';
                            } else {
                                symbol = 'A';
                            }
                            break;
                        }
                    }
                    if (symbol == '.') {
                        for (Asteroide a : missao.getAsteroides()) {
                            if (a.getX() == x && a.getY() == y) {
                                symbol = 'o';
                                break;
                            }
                        }
                        for (Inimigo i : missao.getInimigos()) {
                            if (i.getX() == x && i.getY() == y) {
                                symbol = '+';
                                break;
                            }
                        }
                    }
                }
                System.out.printf(" %2c", symbol);
            }
            System.out.println();
        }

        System.out.println("Passageiros restantes:");
        for (Passageiro p : missao.getPassageiros()) {
            System.out.printf(" - %s (%s) em (%d,%d)\n", p.getNome(), p.getTipo(), p.getX(), p.getY());
        }
        System.out.println();
    }

    private static boolean isTopScore(List<RankingEntry> ranking, int score) {
        if (ranking.size() < 5) {
            return true;
        }
        return score > ranking.get(ranking.size() - 1).score;
    }

    private static List<RankingEntry> loadRanking(Path path) {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try {
            String json = new String(Files.readAllBytes(path), StandardCharsets.UTF_8).trim();
            return parseRankingJson(json);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private static void saveRanking(Path path, List<RankingEntry> ranking) {
        StringBuilder builder = new StringBuilder();
        builder.append("[");
        for (int i = 0; i < ranking.size(); i++) {
            RankingEntry entry = ranking.get(i);
            builder.append("{\"name\":\"")
                    .append(entry.name.replace("\"", "\\\""))
                    .append("\",\"score\":")
                    .append(entry.score)
                    .append(",\"dataHora\":\"")
                    .append(entry.dataHora.replace("\"", "\\\""))
                    .append("\",\"nPassageirosEmbarcados\":")
                    .append(entry.nPassageirosEmbarcados)
                    .append(",\"dificuldade\":\"")
                    .append(entry.dificuldade.toString())
                    .append("\"}");
            if (i < ranking.size() - 1) {
                builder.append(",");
            }
        }
        builder.append("]");
        try {
            Files.write(path, builder.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.out.println("Não foi possível salvar o ranking: " + e.getMessage());
        }
    }

    private static List<RankingEntry> parseRankingJson(String json) {
        List<RankingEntry> ranking = new ArrayList<>();
        if (json.isEmpty() || json.equals("[]")) {
            return ranking;
        }
        json = json.trim();
        if (json.startsWith("[")) {
            json = json.substring(1);
        }
        if (json.endsWith("]")) {
            json = json.substring(0, json.length() - 1);
        }

        int index = 0;
        while (index < json.length()) {
            int start = json.indexOf('{', index);
            if (start < 0) break;
            int end = json.indexOf('}', start);
            if (end < 0) break;
            String object = json.substring(start + 1, end);
            String name = null;
            Integer score = null;
            String dataHora = "";
            Integer nPassageirosEmbarcados = 0;
            Dificuldade dificuldade = Dificuldade.MEDIO;

            for (String part : object.split(",")) {
                String[] pair = part.split(":", 2);
                if (pair.length != 2) continue;
                String key = pair[0].trim().replaceAll("\"", "");
                String value = pair[1].trim();

                if (key.equals("name")) {
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        name = value.substring(1, value.length() - 1).replace("\\\"", "\"");
                    }
                } else if (key.equals("score")) {
                    try {
                        score = Integer.parseInt(value);
                    } catch (NumberFormatException ignored) {
                    }
                } else if (key.equals("dataHora")) {
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        dataHora = value.substring(1, value.length() - 1).replace("\\\"", "\"");
                    }
                } else if (key.equals("nPassageirosEmbarcados")) {
                    try {
                        nPassageirosEmbarcados = Integer.parseInt(value);
                    } catch (NumberFormatException ignored) {
                    }
                } else if (key.equals("dificuldade")) {
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        String dificuldadeTexto = value.substring(1, value.length() - 1);
                        try {
                            dificuldade = Dificuldade.valueOf(dificuldadeTexto);
                        } catch (IllegalArgumentException ignored) {
                        }
                    }
                }
            }

            if (name != null && score != null) {
                ranking.add(new RankingEntry(name, score, dataHora, nPassageirosEmbarcados, dificuldade));
            }
            index = end + 1;
        }

        ranking.sort(Comparator.comparingInt((RankingEntry e) -> e.score).reversed());
        return ranking;
    }

    private static class RankingEntry {
        private final String name;
        private final int score;
        private final String dataHora;
        private final int nPassageirosEmbarcados;
        private final Dificuldade dificuldade;

        private RankingEntry(String name, int score, String dataHora, int nPassageirosEmbarcados, Dificuldade dificuldade) {
            this.name = name;
            this.score = score;
            this.dataHora = dataHora;
            this.nPassageirosEmbarcados = nPassageirosEmbarcados;
            this.dificuldade = dificuldade;
        }
    }
}