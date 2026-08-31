package missao.jogo;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.Random;

import missao.console.Console;
import missao.modelo.Dificuldade;
import missao.modelo.Direcao;
import missao.modelo.Passageiro;
import missao.modelo.Pontuacao;
import missao.ranking.Ranking;

/**
 * Laco principal de uma partida.
 *
 * Ordem de verificacao corrigida. Na versao anterior, o "continue" apos a
 * colisao pulava a checagem de pontuacao, permitindo continuar jogando com
 * a pontuacao ja zerada.
 *
 * Turno: comando -> movimento -> inimigos -> pontuacao -> colisao -> vitoria.
 */
public class Partida {

    private final Missao missao;
    private final Pontuacao pontuacao;
    private final Dificuldade dificuldade;
    private final String piloto;
    private final Random random;
    private final Console console;
    private final Ranking ranking;

    public Partida(Missao missao, Dificuldade dificuldade, String piloto, Random random,
                   Console console, Ranking ranking) {
        this.missao = missao;
        this.dificuldade = dificuldade;
        this.pontuacao = new Pontuacao(dificuldade);
        this.piloto = piloto;
        this.random = random;
        this.console = console;
        this.ranking = ranking;
    }

    public void jogar() {
        boolean emAndamento = true;

        while (emAndamento) {
            console.desenharMapa(missao);
            console.mostrarStatus(missao, pontuacao, piloto);

            char comando = console.lerComando("Para onde ir? ");
            if (comando == 'q') {
                console.mostrarMensagem("Missão abandonada. Voltando ao menu...");
                return;
            }
            if (!executarComando(comando)) {
                continue; // comando invalido nao consome turno
            }

            missao.moverInimigos(random);

            if (pontuacao.zerada()) {
                console.mostrarMensagem("Pontuação zerada. Game over!");
                return;
            }

            if (missao.verificaColisao()) {
                missao.getNave().perderVida();
                if (missao.getNave().semVidas()) {
                    console.mostrarMensagem("Colisão! Vidas zeradas. Game over!");
                    return;
                }
                console.mostrarMensagem(String.format("Colisão! Vidas restantes: %d", missao.getNave().getVidas()));
            }

            if (missao.concluida()) {
                registrarVitoria();
                emAndamento = false;
            }
        }
    }

    /** Retorna true quando o comando gastou o turno. */
    private boolean executarComando(char comando) {
        Direcao direcao = Direcao.porTecla(comando);
        if (direcao != null) {
            if (!missao.getNave().mover(direcao, missao.getMapa())) {
                console.mostrarErro("Limite do mapa! A nave não pode sair da área da missão.");
                return false;
            }
            pontuacao.gastarMovimento();
            return true;
        }
        if (comando == 'c') {
            return embarcar();
        }
        console.mostrarErro("Comando desconhecido. Use w, s, a, d, c ou q.");
        return false;
    }

    private boolean embarcar() {
        Passageiro naPosicao = missao.passageiroNaPosicaoDaNave();
        if (naPosicao == null) {
            console.mostrarErro("Nenhum passageiro nesta posição.");
            return false;
        }
        Passageiro embarcado = missao.embarcarPassageiroNaPosicao();
        if (embarcado == null) {
            console.mostrarErro("Nave cheia, não foi possível embarcar.");
            return false;
        }
        pontuacao.adicionar(embarcado.getPontuacao());
        console.mostrarMensagem(String.format("%s embarcado. +%d pontos!",
                embarcado.getNome(), embarcado.getPontuacao()));
        return true;
    }

    private void registrarVitoria() {
        console.mostrarMensagem("Todos os passageiros embarcados e nave pousada. Missão concluída!");
        console.mostrarMensagem(String.format("Pontuação final: %d", pontuacao.getValor()));

        Ranking.Entry entrada = new Ranking.Entry(piloto, pontuacao.getValor(), LocalDateTime.now(),
                missao.getNave().getQuantidadeEmbarcada(), dificuldade);
        try {
            if (ranking.registrar(entrada)) {
                console.mostrarMensagem("Novo recorde! Você entrou no Top " + Ranking.TAMANHO + ".");
            }
        } catch (UncheckedIOException e) {
            console.mostrarErro(e.getMessage());
        }
    }
}
