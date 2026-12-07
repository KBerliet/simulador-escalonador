package simulador;

import java.util.ArrayList;
import java.util.List;

/**
 * Testa a contagem de trocas quando a CPU fica ociosa.
 * Regra: troca = a CPU passa direto de um processo para outro diferente.
 * Se a CPU ficar ociosa entre os dois, não conta como troca.
 *
 * Rodar: java -cp out simulador.TesteOciosidade
 */
public class TesteOciosidade {
    private static int falhas = 0;

    public static void main(String[] args) {
        // P1 termina no ciclo 3, a CPU fica ociosa até o ciclo 10, quando chega o P2
        List<Processo> comOciosidade = new ArrayList<>();
        comOciosidade.add(new Processo(1, 3, 1, 0));
        comOciosidade.add(new Processo(2, 3, 1, 10));

        // P2 chega antes de o P1 terminar: não há ociosidade
        List<Processo> semOciosidade = new ArrayList<>();
        semOciosidade.add(new Processo(1, 3, 1, 0));
        semOciosidade.add(new Processo(2, 3, 1, 1));

        for (TipoAlgoritmo tipo : TipoAlgoritmo.values()) {
            int trocasCom = trocas(tipo, comOciosidade);
            int trocasSem = trocas(tipo, semOciosidade);
            confere(tipo + " com ociosidade entre os processos: 0 trocas (obtido " + trocasCom + ")", trocasCom == 0);
            confere(tipo + " sem ociosidade: 1 troca (obtido " + trocasSem + ")", trocasSem == 1);
        }

        System.out.println(falhas == 0 ? "\nTodos os testes passaram." : "\n" + falhas + " teste(s) falharam.");
        if (falhas > 0) System.exit(1);
    }

    private static int trocas(TipoAlgoritmo tipo, List<Processo> carga) {
        int quantum = 10; // maior que os processos: o RR se comporta como FCFS
        return new CPU(Escalonador.criar(tipo, quantum), 0).executarSimulacao(carga).getTrocasDeProcesso();
    }

    private static void confere(String descricao, boolean ok) {
        System.out.println((ok ? "OK    " : "FALHOU") + " - " + descricao);
        if (!ok) falhas++;
    }
}
