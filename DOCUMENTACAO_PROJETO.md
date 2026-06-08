# Space Invaders – Algorithmic Defense
## Documentação Completa do Projeto (Manual do Aluno & Guia Técnico)

Este documento foi criado para fornecer uma visão absoluta sobre o projeto **Space Invaders – Algorithmic Defense**, cobrindo desde a arquitetura de software até os detalhes mais íntimos dos algoritmos implementados. Foi desenhado para ajudar o aluno a responder qualquer pergunta técnica e para que o professor compreenda a profundidade da implementação.

---

## 1. Visão Geral do Projeto
O jogo é uma releitura moderna do clássico *Space Invaders*, focada em conceitos de **Algoritmos e Estruturas de Dados 1**. Em vez de apenas atirar, o jogador deve gerenciar recursos, progredir em uma Árvore de Habilidades permanente e utilizar módulos de defesa baseados em algoritmos clássicos de ordenação para reorganizar as rotas de invasão.

### Objetivo do Jogo
Defender a Base Terrestre de ondas de invasores. Cada invasor possui um valor de energia. O jogador usa o canhão para destruir os inimigos da frente ou utiliza "Módulos de Ordenação" para colocar os inimigos mais fracos à frente, facilitando a limpeza da rota.

---

## 2. Arquitetura do Sistema
O projeto segue uma estrutura inspirada no padrão **MVC (Model-View-Controller)**, garantindo que a lógica do jogo esteja separada da interface gráfica.

- **Model (Modelo):** `CampoBatalha.java`, `Nave.java`, `Habilidade.java`, `PowerUp.java`. Representam os dados e as regras de negócio.
- **Controller (Controlador):** `Jogo.java`, `Progressao.java`, `Ordenadores.java`. Gerenciam o fluxo do jogo, aplicam regras e processam algoritmos.
- **View (Visão):** `JanelaJogo.java`, `PainelCampo.java`, `PainelInfo.java`, `PainelControles.java`, `ArvoreHabilidades.java`. Responsáveis por renderizar o estado do jogo e capturar inputs.

---

## 3. Requisitos Acadêmicos (O que o Professor vai olhar)

### A. Recursão (Obrigatório)
A recursão foi implementada em pontos críticos da lógica de jogo:
1.  **Localização de Alvos:** No método `encontrarInvasorMaisFrente` (`CampoBatalha.java`), a busca pelo primeiro inimigo de uma rota é feita de forma recursiva, percorrendo a matriz até encontrar um valor maior que zero.
2.  **Contagem de Inimigos:** O método `contarInvasoresRecursivo` percorre toda a matriz $N \times M$ célula por célula usando chamadas recursivas para totalizar os inimigos ativos.
3.  **Algoritmos de Ordenação:** **Merge Sort** e **Quick Sort** utilizam recursão para a estratégia de "Dividir e Conquistar".

### B. Algoritmos de Ordenação (Os 6 Módulos)
Todos os algoritmos foram implementados manualmente em `Ordenadores.java`, sem o uso de `Arrays.sort()`.

1.  **Selection Sort (Scanner de Prioridade):** Busca o menor elemento e o coloca no início. O(n²).
2.  **Insertion Sort (Reorganização Tática):** Insere cada elemento na posição correta comparando com os anteriores. Eficiente para listas quase ordenadas. O(n²).
3.  **Bubble Sort (Pulso de Impacto):** Compara pares adjacentes. Implementado com a otimização de parada precoce (flag `houveTroca`). O(n²).
4.  **Merge Sort (Divisão de Esquadrilha):** Divide o vetor ao meio recursivamente e mescla os resultados. O(n log n).
5.  **Quick Sort (Ataque Hiperluz):** Usa um pivô para particionar os dados. O(n log n) médio.
6.  **Heap Sort (Domínio Orbital):** Transforma o vetor em um *Max-Heap* e extrai os elementos em ordem. O(n log n).

### C. Estruturas de Dados
- **Matriz Bidimensional:** O campo de batalha é um `int[][]`.
- **Listas Dinâmicas (`ArrayList`):** Usadas para gerenciar as estatísticas dos algoritmos e os power-ups ativos.
- **Conjuntos (`HashSet`):** Usados em `Progressao.java` para garantir que habilidades não sejam duplicadas.
- **Enums:** `Habilidade` e `PowerUp.Tipo` organizam de forma tipada as constantes do sistema.

---

## 4. Detalhamento das Classes Principais

### `Jogo.java` (O Coração)
Gerencia o estado da partida: rodadas, vidas, XP ganho, e aplicação de buffs. É aqui que a integração entre a Árvore de Habilidades e o gameplay acontece.
*   **Mecânica de Buffs:** Permite o empilhamento de efeitos (ex: Tiro Reforçado + Overdrive + Perfurador).

### `CampoBatalha.java` (A Grade)
Contém a matriz de inteiros.
*   `0`: Célula vazia.
*   `>0`: Invasor (o valor representa sua vida/energia).
*   Implementa o avanço dos invasores (`avancarInvasores`), que move as colunas para a esquerda a cada rodada.

### `Progressao.java` (Persistência)
Utiliza o padrão **Singleton** (apenas uma instância em todo o programa).
*   **Persistência:** Salva o XP e as habilidades desbloqueadas em um arquivo `progressao.dat` usando a classe `java.util.Properties`. Isso permite que o jogador feche o jogo e mantenha seu progresso.

---

## 5. Interface Gráfica e Timers
O jogo utiliza **Java Swing**. O ponto principal é o uso de múltiplos **Timers** para criar fluidez:
1.  **Timer de Animação (400ms):** Faz os power-ups "pulsarem" visualmente.
2.  **Timer de Queda (1200ms):** Faz os power-ups caírem de forma independente das rodadas, criando um desafio extra de tempo real.
3.  **Timer de Auto-Rodada (800ms):** Após o jogador atirar, o jogo aguarda um breve momento antes de avançar a horda inimiga automaticamente, mantendo o ritmo.

---

## 6. Possíveis Perguntas do Professor (FAQ)

**1. "Por que você usou recursão para encontrar o invasor e não um loop simples?"**
*   *Resposta:* "Embora um loop fosse funcional, a recursão foi escolhida para demonstrar o domínio sobre o conceito de casos base e chamadas recursivas aplicadas a uma estrutura de matriz, conforme os requisitos da disciplina de Algoritmos 1."

**2. "Como funciona o salvamento do progresso?"**
*   *Resposta:* "Utilizei a classe `Properties` do Java, que mapeia chaves e valores para um arquivo de texto (`progressao.dat`). Ao iniciar, o sistema lê esse arquivo; ao ganhar XP ou comprar habilidades, o arquivo é atualizado via `FileWriter`. O padrão Singleton em `Progressao` garante que os dados sejam consistentes em qualquer parte do código."

**3. "Qual a diferença prática entre os algoritmos de ordenação no seu jogo?"**
*   *Resposta:* "Visualmente, todos organizam a linha da mesma forma (do menor para o maior). Porém, tecnicamente, o jogo registra as **comparações**, **trocas** e o **tempo de execução** de cada um. Isso permite comparar, por exemplo, como o Quick Sort é muito mais rápido que o Bubble Sort em linhas maiores."

**4. "O que acontece se a matriz encher completamente?"**
*   *Resposta:* "O método `campoCheio()` verifica se não existem mais células com valor zero. Se isso ocorrer, o estado `jogoAtivo` muda para `false` e a tela de derrota é acionada."

**5. "Como você tratou a concorrência no Swing?"**
*   *Resposta:* "Toda a interface é iniciada através do `SwingUtilities.invokeLater`, garantindo que a GUI rode na *Event Dispatch Thread (EDT)*, evitando erros de renderização e inconsistência de dados."

---

## 7. Árvore de Habilidades (Tiers)
A progressão é dividida em 3 níveis (Tiers):
- **Tier 1:** Básicos (Dano, Escudo Inicial, XP Extra).
- **Tier 2:** Avançados (Disparo Triplo, Escudo mais forte, Radar de Power-ups).
- **Tier 3:** Elite (Canhão Perfurador permanente, Início com super-buffs).

Isso demonstra conhecimento em **Lógica de Pré-requisitos** e **Gerenciamento de Estado**.

---
**Dica para a apresentação:** Se o professor pedir para ver o código, mostre `Ordenadores.java` para destacar os algoritmos e `CampoBatalha.java` para mostrar a recursão. Isso prova que você implementou o "grosso" da lógica manualmente.
