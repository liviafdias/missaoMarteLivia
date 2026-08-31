package missao.modelo;

/**
 * Passageiro agora e abstrato: nao existe "passageiro generico" no jogo,
 * e cada subclasse e obrigada a definir sua pontuacao e seu simbolo.
 */
public abstract class Passageiro extends ElementoEspacial {

    private final String nome;
    private final String tipo;

    protected Passageiro(String nome, String tipo, int x, int y) {
        super(x, y);
        this.nome = nome;
        this.tipo = tipo;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    /** Pontuacao polimorfica (exc. 4): cada tipo vale um valor diferente. */
    public abstract int getPontuacao();

    @Override
    public String toString() {
        return nome + " (" + tipo + ")";
    }
}
