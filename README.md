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
