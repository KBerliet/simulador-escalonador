package simulador;

import java.util.Comparator;

/** Shortest Job First: menor quantidade de instruções primeiro, sem preempção. */
public class EscalonadorSJF extends Escalonador {

    @Override
    public String getNome() {
        return "SJF";
    }

    @Override
    protected void ordenarFila() {
        filaProntos.sort(Comparator.comparingInt(Processo::getQuantidadeInstrucoes)
                .thenComparingInt(Processo::getTempoChegada));
    }
}
