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
