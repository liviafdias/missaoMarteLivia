package missao;

// exc. 2
public class Astronauta extends Passageiro {
    public Astronauta(String nome, int x, int y) {
        super(nome, "Astronauta", x, y);
    }
    
    // exc. 4
    @Override
    public int getPontuacao() {
        return 20;
    }
}
