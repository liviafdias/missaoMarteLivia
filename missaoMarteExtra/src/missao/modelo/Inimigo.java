package missao.modelo;

import java.util.Random;

/**
 * Inimigo com movimentacao aleatoria (exc. 7).
 * O sorteio usa o Random compartilhado da partida e os limites do Mapa,
 * garantindo que ele nunca apareca fora da area jogavel.
 */
public class Inimigo extends ElementoEspacial {

    public Inimigo(int x, int y) {
        super(x, y);
    }

    public void mover(Random random, Mapa mapa) {
        setPosicao(mapa.coordenadaAleatoria(random), mapa.coordenadaAleatoria(random));
    }

    @Override
    public char getSimbolo() {
        return '+';
    }
}
