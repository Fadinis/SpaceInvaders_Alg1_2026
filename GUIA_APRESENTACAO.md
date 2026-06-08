# Guia de Apresentação: Space Invaders – Algorithmic Defense

Este guia foi criado especialmente para você estudar e consultar antes e durante a apresentação do projeto. Ele responde de forma direta, clara e fácil de lembrar aos principais pontos que o professor pode questionar.

---

## 1. Estrutura da Matriz (O Campo de Batalha)
**Como funciona:**
O campo de batalha é representado por uma matriz bidimensional de inteiros (`int[][] matriz`) na classe `CampoBatalha.java`.
*   **Linhas:** Representam as rotas horizontais (onde a nave se move).
*   **Colunas:** Representam a profundidade do espaço (a distância até a base).
*   **Valores:** 
    *   O valor `0` significa que a célula está **vazia**.
    *   Um valor `> 0` indica que há um **invasor**, e o número representa a sua **energia/vida** (entre 10 e 99).

**Para lembrar na hora:** "Professor, o campo é um `int[][]`. O `0` é espaço vazio e números maiores que zero são os inimigos com suas respectivas vidas."

---

## 2. Movimentação da Nave
**Como funciona:**
A nave (classe `Nave.java`) possui apenas uma coordenada principal: a `linha` (rota atual), já que ela fica fixa na base (coluna 0).
*   A classe `Nave` possui os métodos `subirLinha()` (diminui o índice, limitando a 0) e `descerLinha()` (aumenta o índice, limitando ao máximo de linhas - 1).
*   Na classe `JanelaJogo.java`, o **teclado é mapeado** (KeyBindings para W/A/S/D e Setas) para chamar esses métodos no controlador `Jogo`, que então atualiza a interface.

**Para lembrar na hora:** "A nave só altera o seu índice de linha (movimento vertical no grid horizontal). O teclado aciona eventos na `JanelaJogo`, que manda o objeto `Nave` alterar sua linha."

---

## 3. Lógica de Surgimento de Invasores
**Como funciona:**
Tudo acontece na classe `CampoBatalha.java`, no método `gerarInvasores()`.
*   A cada rodada, o jogo sorteia aleatoriamente de **1 a 3 invasores** para aparecer.
*   Para cada invasor, o jogo sorteia uma linha aleatória e procura a **última coluna livre** daquela linha (da direita para a esquerda). Se houver espaço seguro, o inimigo surge lá com uma energia de 10 a 99.
*   **Avanço:** No método `avancarInvasores()`, toda a matriz é deslocada uma coluna para a esquerda (índice menor). Se algum invasor chegar na coluna 0, a base é atingida.

**Para lembrar na hora:** "A cada turno o jogo sorteia de 1 a 3 inimigos e os coloca no final da matriz. O avanço é um simples *shift* de colunas no array bidimensional para a esquerda."

---

## 4. Implementação dos Algoritmos de Ordenação (Os Módulos)
**Como funciona:**
Estão todos na classe `Ordenadores.java`. Quando um módulo é ativado:
1.  O jogo pega uma cópia da linha atual da matriz (a rota onde a nave está).
2.  O array de inteiros (as vidas dos inimigos) é passado para um dos 6 métodos de ordenação construídos **manualmente** (Selection, Insertion, Bubble, Merge, Quick ou Heap).
3.  O algoritmo ordena os valores de forma crescente (inimigos mais fracos vêm para frente, os fortes vão para trás).
4.  O array ordenado é devolvido e sobrescreve a linha na matriz.

**Para lembrar na hora:** "Nenhum `Arrays.sort()` foi usado. Quando ativo um módulo, eu copio a linha atual para um array 1D, ordeno usando a lógica manual de um dos 6 algoritmos clássicos, e devolvo o array ordenado para a matriz."

---

## 5. Funcionamento da Recursão
**Como funciona:**
A recursão foi implementada na classe `CampoBatalha.java` para cumprir a exigência da disciplina. Ela é usada em dois lugares principais:
1.  **Encontrar Alvo (`encontrarInvasorMaisFrente`):** O tiro da nave precisa acertar o primeiro inimigo. O método chama a si mesmo avançando a coluna (`coluna + 1`) até encontrar um valor `> 0` (Achou!) ou chegar no fim do array (Retorna -1, erro).
2.  **Contar Inimigos (`contarInvasoresRecursivo`):** Percorre toda a matriz. Começa em `0,0`. Ele soma 1 se tiver inimigo e chama a si mesmo para a próxima coluna. Se chegar no fim da coluna, ele chama a si mesmo para a linha de baixo.

**Para lembrar na hora:** "A recursão tem o caso base (fim da matriz ou achou inimigo) e o passo recursivo. Usei para achar o primeiro inimigo de uma rota para tomar o tiro, e também para somar todos os inimigos da tela navegando célula a célula."

---

## 6. Geração das Estatísticas
**Como funciona:**
Criamos a classe `EstatisticaAlgoritmo.java` que guarda três coisas: `comparações`, `trocas` e `tempo (em nanossegundos)`.
*   Dentro de cada algoritmo em `Ordenadores.java`, nós declaramos variáveis de contador. Toda vez que um `if` compara elementos, o contador de comparação sobe. Toda vez que elementos mudam de lugar, o de trocas sobe. E usamos `System.nanoTime()` no início e no fim para medir o tempo.
*   O objeto gerado é guardado numa lista em `Jogo.java` e pode ser visto pelo jogador na tela de status.

**Para lembrar na hora:** "As estatísticas são coletadas injetando contadores dentro dos *loops/recursões* de cada algoritmo. Meço o tempo subtraindo o `System.nanoTime()` final pelo inicial."

---

## 7. Organização Geral do Código (Arquitetura)
**Como funciona:**
O projeto foi organizado separando quem mostra a tela de quem faz as contas (inspirado no modelo MVC - Model View Controller):
*   **A Lógica (Modelos e Controles):** `Jogo`, `Nave`, `CampoBatalha`, `Ordenadores`, `Progressao`. Aqui só tem arrays, números e regras. Não tem *nada* visual.
*   **O Visual (Visões):** `JanelaJogo`, `PainelCampo`, `PainelInfo`, etc. Eles usam `Graphics` do Java Swing para desenhar quadrados coloridos lendo a matriz da lógica.
*   **A Execução (Main):** Inicia a janela na thread certa do Java (`SwingUtilities.invokeLater`) para não travar a tela.

**Para lembrar na hora:** "O código é modular. A matriz matemática fica separada da parte de desenhar na tela. Isso facilita achar bugs e deixa o código limpo, seguindo boas práticas de Orientação a Objetos."
