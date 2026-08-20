package missao;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Missao {
    private Nave nave;
    private List<Passageiro> passageiros = new ArrayList<>();
    private List<Asteroide> asteroides = new ArrayList<>();
    private List<Inimigo> inimigos = new ArrayList<>();

    public Missao(Nave nave) {
        this.nave = nave;
    }

    public Nave getNave() {
        return nave;
    }

    public java.util.List<Passageiro> getPassageiros() {
        return passageiros;
    }

    public java.util.List<Asteroide> getAsteroides() {
        return asteroides;
    }

    public java.util.List<Inimigo> getInimigos() {
        return inimigos;
    }

    public void addPassageiro(Passageiro p) { passageiros.add(p); }
    public void addAsteroide(Asteroide a) { asteroides.add(a); }
    public void addInimigo(Inimigo i) { inimigos.add(i); }

    public boolean verificaColisao() {
        for (Asteroide a : asteroides) {
            if (a.colideCom(nave)) return true;
        }
        // exc. 7 
        for (Inimigo i : inimigos) {
            if (i.colideCom(nave)) return true;
        }
        return false;
    }

    // exc. 7
    public void moverInimigos(Random random, int minX, int maxX, int minY, int maxY) {
        // for (Inimigo i : inimigos) {
        //     i.move(random, minX, maxX, minY, maxY);
        // }       
        
        // Melhoria - proteger o moverInimigos() de sobreposição durante o jogo
        for (Inimigo i : inimigos) {
            int tentativas = 0;
            do {
                i.move(random, minX, maxX, minY, maxY);
                tentativas++;
            } while (posicaoOcupada(i.getX(), i.getY(), i) && tentativas < 10);
        }
    }

    // exc. 7
    private boolean posicaoOcupada(int x, int y, Inimigo ignorar) {
        if (nave.getX() == x && nave.getY() == y) return true;
        if (x==0 && y== 0) return true;
        for (Passageiro p : passageiros) {
            if (p.getX() == x && p.getY() == y) return true;
        }
        for (Asteroide a : asteroides) {
            if (a.getX() == x && a.getY() == y) return true;
        }
        for (Inimigo i : inimigos) {
            if (i != ignorar && i.getX() == x && i.getY() == y) return true;
        }
        return false;
    }

    public Passageiro passagemNaPosicao() {
        for (Passageiro p : passageiros) {
            if (p.getX() == nave.getX() && p.getY() == nave.getY()) return p;
        }
        return null;
    }

    public boolean embarcarPassageiroNaPosicao() {
        Iterator<Passageiro> it = passageiros.iterator();
        while (it.hasNext()) {
            Passageiro p = it.next();
            if (p.getX() == nave.getX() && p.getY() == nave.getY()) {
                boolean ok = nave.embarcar(p);
                if (ok) it.remove();
                return ok;
            }
        }
        return false;
    }

    public boolean todosEmbarcados() { return passageiros.isEmpty(); }
}
