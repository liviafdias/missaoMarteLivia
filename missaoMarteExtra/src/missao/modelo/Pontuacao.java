package missao.modelo;

/**
 * Encapsula a pontuacao da partida. Antes era um "int score" solto
 * dentro do laco principal, alterado em varios pontos do switch.
 */
public class Pontuacao {

    public static final int CUSTO_MOVIMENTO = 1;

    private int valor;

    public Pontuacao(Dificuldade dificuldade) {
        this.valor = dificuldade.getPontosIniciais();
    }

    public int getValor() {
        return valor;
    }

    public void gastarMovimento() {
        valor -= CUSTO_MOVIMENTO;
    }

    public void adicionar(int pontos) {
        valor += pontos;
    }

    public boolean zerada() {
        return valor <= 0;
    }
}
