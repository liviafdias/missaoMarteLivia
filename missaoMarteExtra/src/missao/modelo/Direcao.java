package missao.modelo;

/**
 * Direcoes de movimento da nave. Tira do laco principal o switch
 * com quatro casos praticamente iguais.
 */
public enum Direcao {

    CIMA('w', 0, -1),
    BAIXO('s', 0, 1),
    ESQUERDA('a', -1, 0),
    DIREITA('d', 1, 0);

    private final char tecla;
    private final int deltaX;
    private final int deltaY;

    Direcao(char tecla, int deltaX, int deltaY) {
        this.tecla = tecla;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public char getTecla() {
        return tecla;
    }

    public int getDeltaX() {
        return deltaX;
    }

    public int getDeltaY() {
        return deltaY;
    }

    /** Retorna null quando a tecla nao corresponde a uma direcao. */
    public static Direcao porTecla(char tecla) {
        char minuscula = Character.toLowerCase(tecla);
        for (Direcao direcao : values()) {
            if (direcao.tecla == minuscula) {
                return direcao;
            }
        }
        return null;
    }
}
