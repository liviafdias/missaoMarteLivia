package missao;

import java.util.Random;

// exc. 7
public class Inimigo {
    private int x;
    private int y;

    public Inimigo(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public boolean colideCom(Nave n) {
        return n.getX() == x && n.getY() == y;
    }

    // exc. 7
    public void move(Random random, int minX, int maxX, int minY, int maxY) {
        // reaproveitar um único Random em vez de criar vários
        // evita padrões de aleatoriedade repetidos
        x = random.nextInt(maxX - minX + 1) + minX;
        y = random.nextInt(maxY - minY + 1) + minY;
    }
    
}
