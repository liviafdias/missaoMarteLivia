package missao.modelo;

import java.util.Random;

/**
 * Representa a area jogavel. Antes os limites (minX, maxX, minY, maxY)
 * eram passados como quatro parametros para varios metodos; agora
 * viajam juntos dentro de um unico objeto.
 */
public class Mapa {

    public static final int TAMANHO_MINIMO = 2;
    public static final int TAMANHO_MAXIMO = 15;
    public static final int TAMANHO_PADRAO = 5;

    private final int tamanho;
    private final int min;
    private final int max;

    public Mapa(int tamanho) {
        if (tamanho < TAMANHO_MINIMO || tamanho > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                    "Tamanho do mapa deve estar entre " + TAMANHO_MINIMO + " e " + TAMANHO_MAXIMO);
        }
        this.tamanho = tamanho;
        this.min = -tamanho;
        this.max = tamanho;
    }

    public int getTamanho() {
        return tamanho;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    /** Quantidade total de casas do mapa. */
    public int totalDeCasas() {
        int lado = max - min + 1;
        return lado * lado;
    }

    public boolean contem(int x, int y) {
        return x >= min && x <= max && y >= min && y <= max;
    }

    /** A base / plataforma de pouso fica sempre na origem. */
    public boolean ehBase(int x, int y) {
        return x == 0 && y == 0;
    }

    public int coordenadaAleatoria(Random random) {
        return random.nextInt(max - min + 1) + min;
    }
}
