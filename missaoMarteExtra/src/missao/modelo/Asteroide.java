package missao.modelo;

public class Asteroide extends ElementoEspacial {

    public Asteroide(int x, int y) {
        super(x, y);
    }

    @Override
    public char getSimbolo() {
        return 'o';
    }
}
