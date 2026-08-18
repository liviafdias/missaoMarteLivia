package missao;

// exc. 8
public enum Dificuldade {
    FACIL(30, 5, 5),
    MEDIO(20, 3, 3),
    DIFICIL(15, 6, 4);

    private final int pontosIniciais;
    private final int quantidadeAsteroides;
    private final int quantidadePassageiros;

    Dificuldade(int pontosIniciais, int quantidadeAsteroides, int quantidadePassageiros) {
        this.pontosIniciais = pontosIniciais;
        this.quantidadeAsteroides = quantidadeAsteroides;
        this.quantidadePassageiros = quantidadePassageiros;
    }

    public int getPontosIniciais() { return pontosIniciais; }
    public int getQuantidadeAsteroides() { return quantidadeAsteroides; }
    public int getQuantidadePassageiros() { return quantidadePassageiros; }

    @Override
    public String toString() {
        switch (this) {
            case FACIL: return "Fácil";
            case MEDIO: return "Médio";
            default: return "Difícil";
        }
    }
   
}
