package missao.modelo;

import java.text.Normalizer;

/**
 * Exc. 8 - niveis de dificuldade.
 *
 * Valores rebalanceados: no codigo anterior o nivel FACIL tinha MAIS
 * asteroides e MAIS passageiros que o MEDIO. Agora a progressao e coerente:
 * quanto mais dificil, menos pontos e vidas e mais obstaculos.
 */
public enum Dificuldade {

    FACIL("Fácil", 40, 3, 3, 1, 5),
    MEDIO("Médio", 30, 5, 4, 2, 3),
    DIFICIL("Difícil", 20, 8, 5, 3, 2);

    private final String rotulo;
    private final int pontosIniciais;
    private final int quantidadeAsteroides;
    private final int quantidadePassageiros;
    private final int quantidadeInimigos;
    private final int vidas;

    Dificuldade(String rotulo, int pontosIniciais, int quantidadeAsteroides,
                int quantidadePassageiros, int quantidadeInimigos, int vidas) {
        this.rotulo = rotulo;
        this.pontosIniciais = pontosIniciais;
        this.quantidadeAsteroides = quantidadeAsteroides;
        this.quantidadePassageiros = quantidadePassageiros;
        this.quantidadeInimigos = quantidadeInimigos;
        this.vidas = vidas;
    }

    public int getPontosIniciais() {
        return pontosIniciais;
    }

    public int getQuantidadeAsteroides() {
        return quantidadeAsteroides;
    }

    public int getQuantidadePassageiros() {
        return quantidadePassageiros;
    }

    public int getQuantidadeInimigos() {
        return quantidadeInimigos;
    }

    public int getVidas() {
        return vidas;
    }

    /** Quantas casas do mapa esta dificuldade ocupa (obstaculos + base). */
    public int casasNecessarias() {
        return quantidadeAsteroides + quantidadePassageiros + quantidadeInimigos + 1;
    }

    /**
     * Aceita "facil", "FÁCIL", "f", "1"... e devolve MEDIO quando a entrada
     * esta vazia (valor padrao ao apertar Enter).
     */
    public static Dificuldade fromTexto(String entrada) {
        if (entrada == null || entrada.trim().isEmpty()) {
            return MEDIO;
        }
        String texto = Normalizer.normalize(entrada.trim().toUpperCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        switch (texto) {
            case "F":
            case "1":
            case "FACIL":
                return FACIL;
            case "M":
            case "2":
            case "MEDIO":
                return MEDIO;
            case "D":
            case "3":
            case "DIFICIL":
                return DIFICIL;
            default:
                throw new IllegalArgumentException("Dificuldade inválida: " + entrada);
        }
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
