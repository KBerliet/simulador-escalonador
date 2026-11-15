package simulador;

import java.util.Comparator;

/** Prioridade: maior prioridade primeiro (5 até 1), sem preempção. */
public class EscalonadorPrioridade extends Escalonador {

    @Override
    public String getNome() {
        return "PRIORIDADE";
    }

    @Override
    protected void ordenarFila() {
        filaProntos.sort(Comparator.comparingInt(Processo::getPrioridade).reversed()
                .thenComparingInt(Processo::getTempoChegada));
    }
}
