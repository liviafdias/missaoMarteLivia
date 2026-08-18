package missao;

public class Engenheiro extends Passageiro {
    public Engenheiro(String nome, int x, int y) {
        super(nome, "Engenheiro", x, y);
    }

    // exc. 4
    @Override
    public int getPontuacao() {
        return 15;
    }
}
