# Missão Marte Unifor

Jogo de console em Java desenvolvido para a disciplina **Projeto e Arquitetura de Sistemas (T200)** — UNIFOR.
Extensão do código base fornecido pelo professor, com os exercícios dos Níveis 1 a 4.

**Repositório:** `https://github.com/liviafdias/missaoMarteLivia.git`

## Como compilar e executar

Requer JDK 8 ou superior.

**Linux / macOS**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out missao.Main
```

**Windows (PowerShell)**

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out missao.Main
```

O parâmetro `-encoding UTF-8` é necessário para os acentos. Se os acentos saírem errados na execução, rode `chcp 65001` antes do `java`.

O arquivo `ranking.json` é criado na pasta de onde o programa é executado.

## Como jogar

Pilote a nave pelo mapa, embarque todos os passageiros e retorne à plataforma de pouso em (0,0) antes que a pontuação chegue a zero.

| Tecla | Ação |
|---|---|
| `w` `a` `s` `d` | Mover a nave (custa 1 ponto por movimento) |
| `c` | Embarcar o passageiro da casa atual |
| `q` | Abandonar a missão |

| Símbolo | Elemento | | Símbolo | Elemento |
|---|---|---|---|---|
| `^` | Nave | | `P` | Professor (+10) |
| `L` | Plataforma de pouso | | `E` | Engenheiro (+15) |
| `o` | Asteroide | | `A` | Astronauta (+20) |
| `+` | Inimigo | | `.` | Espaço vazio |

Colidir com asteroide ou inimigo custa uma vida. Sem vidas ou sem pontos, a missão termina.

### Dificuldades

| Nível | Pontos | Asteroides | Passageiros | Inimigos | Vidas |
|---|---|---|---|---|---|
| Fácil | 40 | 3 | 3 | 1 | 5 |
| Médio | 30 | 5 | 4 | 2 | 3 |
| Difícil | 20 | 8 | 5 | 3 | 2 |

## Estrutura do projeto

```
src/missao/
├── Main.java          Ponto de entrada
├── modelo/            Elementos do jogo (Nave, Passageiro, Mapa, Dificuldade...)
├── jogo/              Regras (Missao, GeradorDeMissao, Partida, MenuPrincipal)
├── console/           Console (entrada e saída de terminal)
└── ranking/           Ranking (Top 5 em ranking.json)
```

## Exercícios implementados

| Nível | Exercício | Onde |
|---|---|---|
| 1 | Ajuste de capacidade | `GeradorDeMissao`, `Nave` |
| 1 | Subclasse `Astronauta` | `modelo/Astronauta` |
| 1 | Customização visual | `getSimbolo()` em `ElementoEspacial` e subclasses |
| 2 | Pontuação polimórfica | `Passageiro` (abstrata) e subclasses |
| 2 | Sistema de vidas | `Nave`, `Missao.verificaColisao` |
| 2 | Mapa configurável | `modelo/Mapa`, `Console.lerMapa` |
| 3 | Inimigos dinâmicos | `modelo/Inimigo`, `Missao.moverInimigos` |
| 3 | Enum `Dificuldade` | `modelo/Dificuldade` |
| 3 | Persistência expandida | `Ranking.Arquivo` |
| 4 | Plataforma de pouso | `Missao.concluida()` |
| 4 | Menu principal e reset | `jogo/MenuPrincipal` |
