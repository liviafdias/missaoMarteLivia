package missao.jogo;

import java.io.UncheckedIOException;
import java.util.Random;

import missao.console.Console;
import missao.modelo.Dificuldade;
import missao.modelo.Mapa;
import missao.ranking.Ranking;

/**
 * Exc. 10 - menu interativo (jogar, ranking, resetar, sair).
 */
public class MenuPrincipal {

    private final Console console;
    private final Ranking ranking;
    private final Random random;

    public MenuPrincipal(Console console, Ranking ranking, Random random) {
        this.console = console;
        this.ranking = ranking;
        this.random = random;
    }

    public void executar() {
        boolean executando = true;
        while (executando) {
            console.mostrarMenu();
            char opcao = console.lerComando("Escolha uma opção: ");
            switch (opcao) {
                case '1':
                    iniciarNovaMissao();
                    break;
                case '2':
                    console.mostrarRanking(ranking);
                    break;
                case '3':
                    apagarRanking();
                    break;
                case '4':
                    executando = false;
                    console.mostrarMensagem("Encerrando o jogo Missão Marte Unifor...");
                    break;
                case '\0':
                    break;
                default:
                    console.mostrarErro("Opção inválida. Escolha 1, 2, 3 ou 4.");
            }
            console.linhaEmBranco();
        }
    }

    private void iniciarNovaMissao() {
        console.mostrarInstrucoes();
        console.mostrarLegenda();

        String piloto = console.lerNome("Nome do piloto (Enter para anônimo): ", "Piloto Anônimo");
        Mapa mapa = console.lerMapa();
        Dificuldade dificuldade = console.lerDificuldade();
        console.mostrarConfiguracao(dificuldade, mapa);

        try {
            Missao missao = new GeradorDeMissao(random).gerar(mapa, dificuldade);
            new Partida(missao, dificuldade, piloto, random, console, ranking).jogar();
        } catch (IllegalArgumentException | IllegalStateException e) {
            console.mostrarErro(e.getMessage());
            return;
        }
        console.mostrarRanking(ranking);
    }

    private void apagarRanking() {
        try {
            ranking.apagar();
            console.mostrarMensagem("Histórico de ranking apagado!");
        } catch (UncheckedIOException e) {
            console.mostrarErro(e.getMessage());
        }
    }
}
