package missao.modelo;

/**
 * Classe base de todo elemento que ocupa uma posicao no mapa.
 * Concentra coordenadas, colisao e distancia, evitando repetir
 * x/y e colideCom em Nave, Passageiro, Asteroide e Inimigo.
 */
public abstract class ElementoEspacial {

    private int x;
    private int y;

    protected ElementoEspacial(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /** Só as subclasses podem reposicionar o elemento (encapsulamento). */
    protected void setPosicao(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean estaEm(int x, int y) {
        return this.x == x && this.y == y;
    }

    public boolean colideCom(ElementoEspacial outro) {
        return outro != null && outro.estaEm(this.x, this.y);
    }

    /** Distancia de Manhattan: numero de movimentos w/a/s/d entre dois pontos. */
    public int distanciaAte(int x, int y) {
        return Math.abs(this.x - x) + Math.abs(this.y - y);
    }

    public int distanciaAte(ElementoEspacial outro) {
        return distanciaAte(outro.getX(), outro.getY());
    }

    /** Simbolo usado na renderizacao do mapa. Substitui o uso de instanceof. */
    public abstract char getSimbolo();
}
