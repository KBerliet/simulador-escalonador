# Simulador de Escalonador

Trabalho de Sistemas Operacionais. Simulador em Java dos algoritmos de escalonamento FCFS, SJF, Prioridade e Round Robin.

Todos os algoritmos rodam com a mesma lista de processos (gerada com seed fixa 42), então dá pra comparar os resultados entre eles. O Round Robin é testado com quantum 2, 5 e 10.

## Classes

- `Processo` - id, instruções restantes, prioridade (1 a 5, 5 é a maior) e tempo de chegada
- `GeradorDeProcessos` - gera os processos com 10 a 50 instruções e prioridade aleatória
- `Escalonador` - classe abstrata com a fila de prontos e a escolha do próximo processo. Cada algoritmo é uma subclasse: `EscalonadorFCFS`, `EscalonadorSJF`, `EscalonadorPrioridade` e `EscalonadorRoundRobin`
- `CPU` - executa (decrementa) uma instrução por ciclo, com um sleep entre os ciclos, e mostra no console o que está executando, aguardando e finalizado, além de quando um processo chega ou sai da CPU
- `ResultadoSimulacao` - calcula tempo médio de espera, retorno e trocas de processo
- `Main` - roda todos os testes e mostra a tabela comparativa no final

## Critérios adotados

- **Troca de processo**: a CPU passa direto de um processo para outro diferente. Se a CPU ficar ociosa entre os dois (nenhum processo pronto), a chegada do próximo **não** conta como troca, porque ele não tirou a CPU de ninguém.
- **Espera prolongada**: o processo espera muito, mas a espera tem limite, e ele sempre acaba sendo atendido. Com uma carga finita, como a de 6 processos da seed 42, todo processo termina, então o que se observa é espera prolongada.
- **Inanição (starvation)**: a espera não tem limite. Enquanto continuarem chegando processos favorecidos pelo algoritmo (maior prioridade, ou menores no SJF), o processo é adiado indefinidamente. O sinal disso é a espera crescer junto com o número de processos que chegam.

## Testes

```
java -cp out simulador.TesteOciosidade   # trocas de processo com e sem CPU ociosa
java -cp out simulador.TesteInanicao     # espera prolongada x inanição
```

O `TesteInanicao` coloca um processo de prioridade 1 junto com um fluxo de N processos de prioridade 5 e compara a espera dele:

| Algoritmo  | N=5 | N=10 | N=20 |
|------------|-----|------|------|
| FCFS       | 5   | 5    | 5    |
| Round Robin (q=2) | 11 | 11 | 11 |
| Prioridade | 30  | 55   | 105  |

No FCFS e no Round Robin a espera é limitada e não depende de N. Na Prioridade ela cresce sem limite com N: isso é inanição.

## Como rodar

Precisa do Java instalado (JDK 8 ou mais novo).

```
javac -encoding UTF-8 -d out src/simulador/*.java
java -cp out simulador.Main
```

Por padrão cada ciclo tem uma pausa de 100 ms pra dar pra acompanhar. Pra mudar, passe o tempo em ms como argumento (0 roda sem pausa):

```
java -cp out simulador.Main 0
```

---

# Fase 2 - Simulador de Alocação de Memória

Pacote `memoria` (em `src/memoria`). Compara os algoritmos First Fit, Next Fit, Best Fit e Worst Fit numa memória de 1.000 unidades representada por uma lista encadeada.

## Classes

- `Processo` - ID único e incremental e tamanho (10 a 50 unidades)
- `GeradorDeProcessos` - gera os processos com ID incremental e tamanho aleatório, a partir de uma seed
- `Bloco` - nó da lista encadeada: início, tamanho, processo (ou livre) e o próximo nó
- `Memoria` - a lista encadeada ordenada por endereço. `alocar` divide o bloco livre (a sobra vira um novo nó livre) e `desalocar` libera o bloco e une com os vizinhos livres
- `AlgoritmoAlocacao` - classe abstrata. Cada algoritmo é uma subclasse que define como percorre a lista:
  - `FirstFit` - primeiro bloco livre que couber, a partir do início
  - `NextFit` - igual ao First Fit, mas continua de onde parou na última alocação (lista circular)
  - `BestFit` - menor bloco livre que couber (percorre a lista inteira, para antes só se achar um encaixe exato)
  - `WorstFit` - maior bloco livre (percorre a lista inteira)
- `Simulacao` - uma execução de 100 segundos com a memória vazia no início
- `ColetorMetricas` / `MetricasExecucao` - coletam as métricas de uma execução e calculam a média das 100
- `Main` - roda as 100 execuções de cada algoritmo e mostra a tabela comparativa

## Regras da simulação

- A cada segundo: 2 processos novos tentam ser alocados; depois 1 ou 2 processos alocados são sorteados e removidos (no máximo os que existem).
- Se nenhum bloco livre contíguo couber o processo, ele é descartado.
- Cada algoritmo roda 100 vezes. A execução *i* usa a seed `42 + i` nos quatro algoritmos, então todos recebem a mesma sequência de processos e o mesmo sorteio de remoções.
- As métricas de memória (ocupação, blocos livres, maior bloco livre) são medidas ao fim de cada segundo e tiradas a média.
- **Blocos examinados**: cada nó da lista visitado na busca, livre ou ocupado, porque a lista mistura os dois.
- **Fragmentação externa**: `1 - maior bloco livre / espaço livre total`. Também é contado quantos processos foram descartados **mesmo havendo espaço livre total suficiente**, o que só acontece por fragmentação externa.

## Como rodar

```
javac -encoding UTF-8 -d out src/memoria/*.java
java -cp out memoria.Main                      # 100 execuções de cada algoritmo + tabela
java -cp out memoria.Main demo BEST_FIT 300    # uma execução mostrando a memória a cada segundo (300 ms de pausa)
java -cp out memoria.TesteMemoria              # testes da lista encadeada e dos algoritmos
```

No modo `demo`, o algoritmo pode ser `FIRST_FIT`, `NEXT_FIT`, `BEST_FIT` ou `WORST_FIT`. O mapa mostra 1 caractere a cada 10 unidades (`#` ocupado, `.` livre).
