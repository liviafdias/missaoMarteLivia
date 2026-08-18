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

        System.out.println("================================================================");
        System.out.println("Missão Marte Unifor — Console");
        System.out.println();
        System.out.println("Ranking dos melhores pilotos:");
        if (ranking.isEmpty()) {
            System.out.println(" - Ainda não há pontuações registradas.");
        } else {
            for (int i = 0; i < Math.min(5, ranking.size()); i++) {
                RankingEntry entry = ranking.get(i);
                System.out.printf(" %d. %s: %d pontos%n", i + 1, entry.name, entry.score);
            }
        }
                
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
        //System.out.printf("Pontuação inicial: %d pontos. Cada movimento custa 1 ponto. Cada embarque acrescenta pontos variando por tipo de passageiro.", dificuldade.getPontosIniciais());
        System.out.println();
        System.out.println("Pressione Enter para iniciar a missão...");
        scanner.nextLine();
        System.out.println("================================================================");

        boolean playAgain = true;
        while (playAgain) {
            System.out.print("Digite o nome do piloto: ");
            String pilotoNome = scanner.nextLine().trim();
            if (pilotoNome.isEmpty()) {
                pilotoNome = "Piloto Anônimo";
            }

            // exc. 6 - Mapa configurável
            System.out.print("Digite um número para o tamanho do mapa (ex: 5 cria um mapa de -5 a +5): ");
            int tamanho = Integer.parseInt(scanner.nextLine().trim());
            int minX = -tamanho;
            int maxX = tamanho;
            int minY = -tamanho;
            int maxY = tamanho;

            // exc. 8
            Dificuldade dificuldade = null;
            boolean dificuldadeValida = false;
            while (!dificuldadeValida) {
                System.out.print("Escolha o nível de dificuldade (Fácil - Médio - Difícil): ");
                String entrada = scanner.nextLine().trim().toUpperCase();
                String entradaNormalizada = Normalizer.normalize(entrada, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
                System.out.println();
                try {
                    dificuldade = Dificuldade.valueOf(entradaNormalizada);
                    dificuldadeValida = true;
                } catch (IllegalArgumentException e) {
                    System.out.println("Dificuldade inválida! Digite Fácil, Médio ou Difícil.");
                }
            }
            System.out.printf("Dificuldade escolhida: %s - pontuação inicial: %d pontos \n", dificuldade, dificuldade.getPontosIniciais());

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

                // exc. 7
                missao.moverInimigos(random, minX, maxX, minY, maxY);

                // Nova posição para esse if -> primeiro lê o comando e move a nave, depois verifica se essa movimentação resultou em colisão
                if (missao.verificaColisao()) {
                    nave.perderVida();
                    if (nave.getVidas() > 0) {
                        System.out.printf("Colisão! Vidas restantes: %d %n", nave.getVidas() );
                        continue;
                    } else {
                        System.out.println("Vidas zeradas. Game over!");
                        break;
                    }                   

                }

                if (score <= 0) {
                    System.out.println("Pontuação zerada. Missão perdida.");
                    break;
                }

                //exc. 9
                if (missao.todosEmbarcados()) {
                    System.out.println("Todos os passageiros embarcados! Missão concluída com sucesso.");
                    System.out.printf("Pontuação final: %d\n", score);
                    if (score > 0 && isTopScore(ranking, score)) {
                        String dataHoraAtual = java.time.LocalDateTime.now().toString();
                        int nPassageirosEmbarcados = nave.getPassageiros().size();
                        // ranking.add(new RankingEntry(pilotoNome, score));
                        ranking.add(new RankingEntry(pilotoNome, score, dataHoraAtual, nPassageirosEmbarcados, dificuldade));
                        ranking = ranking.stream()
                                .sorted(Comparator.comparingInt((RankingEntry e) -> e.score).reversed())
                                .limit(5)
                                .collect(Collectors.toList());
                        saveRanking(rankingPath, ranking);
                        System.out.println("Novo ranking salvo! Você está entre os 5 maiores pontuadores.");
                    }
                    break;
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

            System.out.print("Deseja iniciar nova missão? (s/n): ");
            String resposta = scanner.nextLine().trim().toLowerCase();
            if (resposta.equals("s") || resposta.equals("sim")) {
                System.out.println("Preparando nova missão...");
            } else {
                playAgain = false;
            }
        }

        scanner.close();
        System.out.println("Fim da execução.");
    }

    // exc.9
    private static void printRanking(List<RankingEntry> ranking) {
        int position = 1;
        for (RankingEntry entry : ranking) {
            String dataNormalizada = entry.dataHora.substring(0, 10);
            System.out.printf("%d. %s - %d pontos (%s, %s)%n", position++, entry.name, entry.score, entry.dificuldade, dataNormalizada);
        }
    }

    private static Missao criarNovaMissao(Random random, int minX, int maxX, int minY, int maxY, Dificuldade dificuldade) {
        // exc. 1
        // int capacidade = 4; alterar "4" para capacidade (???) algo que torne mais genérico
        // exc. 8 - torna mais genérico pela dificuldade selecionada
        Nave nave = new Nave("A-1", dificuldade.getQuantidadePassageiros());
        Missao missao = new Missao(nave);

        while (missao.getPassageiros().size() < dificuldade.getQuantidadePassageiros()) {
            int x = random.nextInt(maxX - minX + 1) + minX;
            int y = random.nextInt(maxY - minY + 1) + minY;
            if (x == nave.getX() && y == nave.getY()) continue;
            if (posicaoOcupada(missao, x, y)) continue;
            // if (missao.getPassageiros().isEmpty()) {
            //     missao.addPassageiro(new Professor("Dr. Silva", x, y));
            // } else if (missao.getPassageiros().size() == 1) {
            //     missao.addPassageiro(new Engenheiro("Eng. Rosa", x, y));
            // } else if (missao.getPassageiros().size() == 2) {
            //     missao.addPassageiro(new Professor("Dr. Lima", x, y));
            // }    
            // else {
            //     missao.addPassageiro(new Astronauta("Astronauta 1", x, y));
            // }

            // exc. 8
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

        // exc. 7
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
        // Necessária pra gerar passageiros/asteroides/inimigos na criação da missão
        if (missao.getNave().getX() == x && missao.getNave().getY() == y) return true;
        for (Passageiro p : missao.getPassageiros()) {
            if (p.getX() == x && p.getY() == y) return true;
        }
        for (Asteroide a : missao.getAsteroides()) {
            if (a.getX() == x && a.getY() == y) return true;
        }
        // exc. 7
        for (Inimigo i : missao.getInimigos()) {
            if (i.getX() == x && i.getY() == y) return true;
        }
        return false;
    }

    private static void desenharMapa(Missao missao, int minX, int maxX, int minY, int maxY, int score, String pilotoNome) {
        System.out.println();
        System.out.printf("Mapa da Missão (Pontos: %d) - Piloto: %s%n", score, pilotoNome);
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
                    // exc. 3
                    symbol = '^';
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
                                // exc. 4
                                symbol = 'o';
                                break;
                            }
                        }

                        // exc. 7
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

        System.out.println("Legenda: ^=Nave, P=Professor, E=Engenheiro, A=Astronauta, o=Asteroide, +=Inimigo, .=Vazio");
        System.out.println("Resumo de comandos: w(cima)/s(baixo)/a(esquerda)/d(direita) mover, c embarcar, q sair");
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

    //exc. 9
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

    // exc. 9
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

    // exc. 9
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
