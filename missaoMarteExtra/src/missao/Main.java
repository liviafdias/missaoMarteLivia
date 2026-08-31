package missao;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.Scanner;

import missao.console.Console;
import missao.jogo.MenuPrincipal;
import missao.ranking.Ranking;

/**
 * Ponto de console. Apenas monta as dependencias e entrega o controle
 * ao menu: nenhuma regra de jogo, renderizacao ou persistencia aqui.
 */
public class Main {

    private static final String ARQUIVO_RANKING = "ranking.json";

    public static void main(String[] args) {
        Path caminho = Paths.get(ARQUIVO_RANKING);
        Ranking.Arquivo arquivo = new Ranking.Arquivo(caminho);

        try (Scanner scanner = new Scanner(System.in)) {
            MenuPrincipal menu = new MenuPrincipal(
                    new Console(scanner),
                    new Ranking(arquivo),
                    new Random());
            menu.executar();
        }
    }
}
