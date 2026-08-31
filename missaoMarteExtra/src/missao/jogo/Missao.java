package missao.jogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import missao.modelo.Asteroide;
import missao.modelo.ElementoEspacial;
import missao.modelo.Inimigo;
import missao.modelo.Mapa;
import missao.modelo.Nave;
import missao.modelo.Passageiro;

/**
 * Agrega o estado do jogo e concentra as regras que dependem de mais de um
 * elemento: colisao, ocupacao de casas, embarque e condicao de vitoria.
 *
 * A verificacao de ocupacao, que antes existia duplicada em Missao e em Main,
 * agora vive aqui em uma unica versao.
 */
public class Missao {

    private static final int TENTATIVAS_MOVIMENTO_INIMIGO = 20;

    private final Mapa mapa;
    private final Nave nave;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();

    public Missao(Mapa mapa, Nave nave) {
        this.mapa = mapa;
        this.nave = nave;
    }

    public Mapa getMapa() {
        return mapa;
    }

    public Nave getNave() {
        return nave;
    }

    public List<Passageiro> getPassageiros() {
        return Collections.unmodifiableList(passageiros);
    }

    public List<Asteroide> getAsteroides() {
        return Collections.unmodifiableList(asteroides);
    }

    public List<Inimigo> getInimigos() {
        return Collections.unmodifiableList(inimigos);
    }

    public void addPassageiro(Passageiro p) {
        passageiros.add(p);
    }

    public void addAsteroide(Asteroide a) {
        asteroides.add(a);
    }

    public void addInimigo(Inimigo i) {
        inimigos.add(i);
    }

    /** Soma dos pontos que ainda podem ser ganhos com embarques. */
    public int pontuacaoDisponivel() {
        int total = 0;
        for (Passageiro p : passageiros) {
            total += p.getPontuacao();
        }
        return total;
    }

    /**
     * Elemento visivel em uma casa, na ordem de prioridade da renderizacao.
     * Substitui os varios lacos com instanceof que existiam em desenharMapa.
     */
    public ElementoEspacial elementoEm(int x, int y) {
        if (nave.estaEm(x, y)) {
            return nave;
        }
        for (Passageiro p : passageiros) {
            if (p.estaEm(x, y)) {
                return p;
            }
        }
        for (Asteroide a : asteroides) {
            if (a.estaEm(x, y)) {
                return a;
            }
        }
        for (Inimigo i : inimigos) {
            if (i.estaEm(x, y)) {
                return i;
            }
        }
        return null;
    }

    /**
     * Versao unica de posicaoOcupada. A base (0,0) e reservada para a nave,
     * entao nenhum obstaculo pode nascer ou parar ali.
     */
    public boolean posicaoOcupada(int x, int y, ElementoEspacial ignorar) {
        if (mapa.ehBase(x, y)) {
            return true;
        }
        if (nave != ignorar && nave.estaEm(x, y)) {
            return true;
        }
        for (Passageiro p : passageiros) {
            if (p != ignorar && p.estaEm(x, y)) {
                return true;
            }
        }
        for (Asteroide a : asteroides) {
            if (a != ignorar && a.estaEm(x, y)) {
                return true;
            }
        }
        for (Inimigo i : inimigos) {
            if (i != ignorar && i.estaEm(x, y)) {
                return true;
            }
        }
        return false;
    }

    public boolean posicaoOcupada(int x, int y) {
        return posicaoOcupada(x, y, null);
    }

    public boolean verificaColisao() {
        for (Asteroide a : asteroides) {
            if (a.colideCom(nave)) {
                return true;
            }
        }
        for (Inimigo i : inimigos) {
            if (i.colideCom(nave)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Exc. 7 - move todos os inimigos. O sorteio e repetido enquanto cair
     * sobre outro objeto, evitando que um inimigo se esconda em cima de um
     * asteroide, de um passageiro ou da base.
     */
    public void moverInimigos(Random random) {
        for (Inimigo inimigo : inimigos) {
            int tentativas = 0;
            do {
                inimigo.mover(random, mapa);
                tentativas++;
            } while (posicaoOcupadaParaInimigo(inimigo) && tentativas < TENTATIVAS_MOVIMENTO_INIMIGO);
        }
    }

    /** O inimigo pode cair sobre a nave (isso e uma colisao), mas nao sobre o resto. */
    private boolean posicaoOcupadaParaInimigo(Inimigo inimigo) {
        int x = inimigo.getX();
        int y = inimigo.getY();
        if (mapa.ehBase(x, y)) {
            return true;
        }
        for (Passageiro p : passageiros) {
            if (p.estaEm(x, y)) {
                return true;
            }
        }
        for (Asteroide a : asteroides) {
            if (a.estaEm(x, y)) {
                return true;
            }
        }
        for (Inimigo outro : inimigos) {
            if (outro != inimigo && outro.estaEm(x, y)) {
                return true;
            }
        }
        return false;
    }

    public Passageiro passageiroNaPosicaoDaNave() {
        for (Passageiro p : passageiros) {
            if (p.estaEm(nave.getX(), nave.getY())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Tenta embarcar o passageiro da casa atual.
     * Devolve o passageiro embarcado ou null quando nao houve embarque.
     */
    public Passageiro embarcarPassageiroNaPosicao() {
        Iterator<Passageiro> it = passageiros.iterator();
        while (it.hasNext()) {
            Passageiro p = it.next();
            if (p.estaEm(nave.getX(), nave.getY())) {
                if (nave.embarcar(p)) {
                    it.remove();
                    return p;
                }
                return null;
            }
        }
        return null;
    }

    public boolean todosEmbarcados() {
        return passageiros.isEmpty();
    }

    /** Exc. 10 - so vence quem resgata todos e volta a plataforma de pouso. */
    public boolean concluida() {
        return todosEmbarcados() && mapa.ehBase(nave.getX(), nave.getY());
    }
}
