package simulador;

/** First Come, First Served: atende na ordem de chegada, sem preempção. */
public class EscalonadorFCFS extends Escalonador {

    @Override
    public String getNome() {
        return "FCFS";
    }
}
