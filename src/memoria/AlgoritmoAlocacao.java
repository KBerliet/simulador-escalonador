package memoria;

/**
 * Base dos algoritmos de alocação. Cada subclasse define como percorre a lista
 * encadeada e qual bloco livre escolhe. Se nenhum bloco contíguo couber, o
 * processo é descartado.
 *
 * "Examinados" conta cada nó da lista visitado na busca, livre ou ocupado,
 * porque a lista mistura os dois e a busca precisa passar por todos.
 */
public abstract class AlgoritmoAlocacao {

    public abstract String getNome();

    /** Procura um bloco livre com pelo menos "tamanho" unidades. */
    protected abstract ResultadoBusca buscar(Memoria memoria, int tamanho);

    /** Chamado depois de uma alocação. Só o Next Fit usa, para lembrar onde parou. */
    protected void aposAlocar(Memoria memoria, Bloco alocado) {
    }

    /** Busca um bloco e, se achar, aloca o processo nele. */
    public ResultadoBusca alocar(Memoria memoria, Processo processo) {
        ResultadoBusca busca = buscar(memoria, processo.getTamanho());
        if (busca.encontrou()) {
            memoria.alocar(busca.getBloco(), processo);
            aposAlocar(memoria, busca.getBloco());
        }
        return busca;
    }

    /** Cria uma instância nova (o Next Fit guarda estado, então cada execução precisa da sua). */
    public static AlgoritmoAlocacao criar(TipoAlgoritmo tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo de algoritmo é obrigatório");
        }
        switch (tipo) {
            case FIRST_FIT:
                return new FirstFit();
            case NEXT_FIT:
                return new NextFit();
            case BEST_FIT:
                return new BestFit();
            case WORST_FIT:
                return new WorstFit();
            default:
                throw new IllegalArgumentException("Algoritmo não suportado: " + tipo);
        }
    }
}
