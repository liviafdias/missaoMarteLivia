package missao.ranking;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import missao.modelo.Dificuldade;

/**
 * Exc. 9 - ranking dos melhores pilotos.
 *
 * Entry e Arquivo sao classes aninhadas estaticas porque so existem em
 * funcao do ranking, no mesmo estilo de Map.Entry do proprio Java. Assim
 * todo o assunto "ranking" cabe em um arquivo so.
 *
 * Toda essa logica estava solta dentro do Main, como metodos estaticos
 * (loadRanking, saveRanking, parseRankingJson, isTopScore) e uma classe
 * interna privada, duplicados tambem no Main_.
 */
public class Ranking {

        public static final int TAMANHO = 5;

        private static final Comparator<Entry> POR_PONTUACAO_DESC =
                Comparator.comparingInt(Entry::getPontuacao).reversed();

        private final Arquivo arquivo;
        private final List<Entry> entradas;

        public Ranking(Arquivo arquivo) {
            this.arquivo = arquivo;
            this.entradas = new ArrayList<>(arquivo.carregar());
            ordenarELimitar();
        }

        public boolean vazio() {
            return entradas.isEmpty();
        }

        public List<Entry> getEntradas() {
            return Collections.unmodifiableList(entradas);
        }

        public boolean entraNoTop(int pontuacao) {
            if (pontuacao <= 0) {
                return false;
            }
            if (entradas.size() < TAMANHO) {
                return true;
            }
            return pontuacao > entradas.get(entradas.size() - 1).getPontuacao();
        }

        /** Registra e persiste. Retorna true se a partida entrou no Top 5. */
        public boolean registrar(Entry entrada) {
            if (!entraNoTop(entrada.getPontuacao())) {
                return false;
            }
            entradas.add(entrada);
            ordenarELimitar();
            arquivo.salvar(entradas);
            return entradas.contains(entrada);
        }

        public void apagar() {
            arquivo.apagar();
            entradas.clear();
        }

        private void ordenarELimitar() {
            entradas.sort(POR_PONTUACAO_DESC);
            while (entradas.size() > TAMANHO) {
                entradas.remove(entradas.size() - 1);
            }
        }

    // ------------------------------------------------------------------
    // Classes aninhadas
    // ------------------------------------------------------------------

    /** Registro imutavel de uma partida vencida. */
    public static class Entry {

            private static final DateTimeFormatter FORMATO_BR =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            private final String nome;
            private final int pontuacao;
            private final LocalDateTime dataHora;
            private final int passageirosResgatados;
            private final Dificuldade dificuldade;

            public Entry(String nome, int pontuacao, LocalDateTime dataHora,
                                int passageirosResgatados, Dificuldade dificuldade) {
                this.nome = nome;
                this.pontuacao = pontuacao;
                this.dataHora = dataHora;
                this.passageirosResgatados = passageirosResgatados;
                this.dificuldade = dificuldade;
            }

            public String getNome() {
                return nome;
            }

            public int getPontuacao() {
                return pontuacao;
            }

            public LocalDateTime getDataHora() {
                return dataHora;
            }

            public int getPassageirosResgatados() {
                return passageirosResgatados;
            }

            public Dificuldade getDificuldade() {
                return dificuldade;
            }

            /** Data em padrao brasileiro para exibicao. No arquivo continua ISO. */
            public String getDataHoraFormatada() {
                return dataHora == null ? "-" : dataHora.format(FORMATO_BR);
            }
    }

    /**
     * Leitura e gravacao do ranking.json, sem bibliotecas externas.
     *
     * Correcoes em relacao a versao anterior:
     * - grava dificuldade.name() (FACIL/MEDIO/DIFICIL). Antes gravava "Facil"
     *   e lia com valueOf, entao TODA entrada salva voltava como MEDIO.
     * - o parser respeita aspas, entao nomes com virgula nao corrompem o arquivo.
     * - data/hora gravada em ISO e convertida para LocalDateTime na leitura.
     */
    public static class Arquivo {

            private final Path caminho;

            public Arquivo(Path caminho) {
                this.caminho = caminho;
            }

            public List<Entry> carregar() {
                if (!Files.exists(caminho)) {
                    return new ArrayList<>();
                }
                try {
                    String json = new String(Files.readAllBytes(caminho), StandardCharsets.UTF_8).trim();
                    return parse(json);
                } catch (IOException e) {
                    // arquivo ilegivel nao deve impedir o jogo de rodar
                    return new ArrayList<>();
                }
            }

            public void salvar(List<Entry> entradas) {
                StringBuilder builder = new StringBuilder("[");
                for (int i = 0; i < entradas.size(); i++) {
                    Entry entrada = entradas.get(i);
                    if (i > 0) {
                        builder.append(",");
                    }
                    builder.append("{\"nome\":\"").append(escapar(entrada.getNome()))
                           .append("\",\"pontuacao\":").append(entrada.getPontuacao())
                           .append(",\"dataHora\":\"").append(entrada.getDataHora())
                           .append("\",\"passageirosResgatados\":").append(entrada.getPassageirosResgatados())
                           .append(",\"dificuldade\":\"").append(entrada.getDificuldade().name())
                           .append("\"}");
                }
                builder.append("]");
                try {
                    Files.write(caminho, builder.toString().getBytes(StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new UncheckedIOException("Não foi possível salvar o ranking: " + e.getMessage(), e);
                }
            }

            public void apagar() {
                try {
                    Files.deleteIfExists(caminho);
                } catch (IOException e) {
                    throw new UncheckedIOException("Não foi possível apagar o ranking: " + e.getMessage(), e);
                }
            }

            // ---------- leitura do JSON ----------

            private List<Entry> parse(String json) {
                List<Entry> entradas = new ArrayList<>();
                for (String objeto : extrairObjetos(json)) {
                    Entry entrada = construir(lerCampos(objeto));
                    if (entrada != null) {
                        entradas.add(entrada);
                    }
                }
                return entradas;
            }

            /** Separa os blocos entre chaves, ignorando chaves dentro de aspas. */
            private List<String> extrairObjetos(String json) {
                List<String> objetos = new ArrayList<>();
                boolean dentroDeAspas = false;
                int inicio = -1;
                for (int i = 0; i < json.length(); i++) {
                    char c = json.charAt(i);
                    if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                        dentroDeAspas = !dentroDeAspas;
                    } else if (!dentroDeAspas && c == '{') {
                        inicio = i + 1;
                    } else if (!dentroDeAspas && c == '}' && inicio >= 0) {
                        objetos.add(json.substring(inicio, i));
                        inicio = -1;
                    }
                }
                return objetos;
            }

            /** Le pares chave:valor respeitando aspas (virgula no nome nao quebra mais). */
            private Map<String, String> lerCampos(String corpo) {
                Map<String, String> campos = new LinkedHashMap<>();
                List<String> partes = new ArrayList<>();
                boolean dentroDeAspas = false;
                StringBuilder atual = new StringBuilder();

                for (int i = 0; i < corpo.length(); i++) {
                    char c = corpo.charAt(i);
                    if (c == '"' && (i == 0 || corpo.charAt(i - 1) != '\\')) {
                        dentroDeAspas = !dentroDeAspas;
                        atual.append(c);
                    } else if (c == ',' && !dentroDeAspas) {
                        partes.add(atual.toString());
                        atual.setLength(0);
                    } else {
                        atual.append(c);
                    }
                }
                if (atual.length() > 0) {
                    partes.add(atual.toString());
                }

                for (String parte : partes) {
                    int separador = indiceDoisPontosForaDeAspas(parte);
                    if (separador < 0) {
                        continue;
                    }
                    String chave = limpar(parte.substring(0, separador));
                    String valor = limpar(parte.substring(separador + 1));
                    campos.put(chave, valor);
                }
                return campos;
            }

            private int indiceDoisPontosForaDeAspas(String texto) {
                boolean dentroDeAspas = false;
                for (int i = 0; i < texto.length(); i++) {
                    char c = texto.charAt(i);
                    if (c == '"' && (i == 0 || texto.charAt(i - 1) != '\\')) {
                        dentroDeAspas = !dentroDeAspas;
                    } else if (c == ':' && !dentroDeAspas) {
                        return i;
                    }
                }
                return -1;
            }

            private String limpar(String valor) {
                String texto = valor.trim();
                if (texto.length() >= 2 && texto.startsWith("\"") && texto.endsWith("\"")) {
                    texto = texto.substring(1, texto.length() - 1);
                }
                return texto.replace("\\\"", "\"");
            }

            private String escapar(String valor) {
                return valor.replace("\\", "\\\\").replace("\"", "\\\"");
            }

            /** Aceita tambem as chaves antigas (name/score/nPassageirosEmbarcados). */
            private Entry construir(Map<String, String> campos) {
                String nome = valor(campos, "nome", "name");
                String pontuacaoTexto = valor(campos, "pontuacao", "score");
                if (nome == null || pontuacaoTexto == null) {
                    return null;
                }
                int pontuacao;
                try {
                    pontuacao = Integer.parseInt(pontuacaoTexto);
                } catch (NumberFormatException e) {
                    return null;
                }

                int resgatados = 0;
                String resgatadosTexto = valor(campos, "passageirosResgatados", "nPassageirosEmbarcados");
                if (resgatadosTexto != null) {
                    try {
                        resgatados = Integer.parseInt(resgatadosTexto);
                    } catch (NumberFormatException ignored) {
                        resgatados = 0;
                    }
                }

                LocalDateTime dataHora = null;
                String dataTexto = valor(campos, "dataHora");
                if (dataTexto != null && !dataTexto.isEmpty()) {
                    try {
                        dataHora = LocalDateTime.parse(dataTexto);
                    } catch (DateTimeParseException ignored) {
                        dataHora = null;
                    }
                }

                Dificuldade dificuldade = Dificuldade.MEDIO;
                String dificuldadeTexto = valor(campos, "dificuldade");
                if (dificuldadeTexto != null) {
                    try {
                        // fromTexto normaliza acentos, entao arquivos antigos
                        // gravados como "Fácil" continuam sendo lidos corretamente.
                        dificuldade = Dificuldade.fromTexto(dificuldadeTexto);
                    } catch (IllegalArgumentException ignored) {
                        dificuldade = Dificuldade.MEDIO;
                    }
                }

                return new Entry(nome, pontuacao, dataHora, resgatados, dificuldade);
            }

            private String valor(Map<String, String> campos, String... chaves) {
                for (String chave : chaves) {
                    if (campos.containsKey(chave)) {
                        return campos.get(chave);
                    }
                }
                return null;
            }
    }
}
