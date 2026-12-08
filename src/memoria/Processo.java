package memoria;

/** Processo que pede um espaço contíguo de memória. */
public final class Processo {
    private final int id;
    private final int tamanho;

    public Processo(int id, int tamanho) {
        if (tamanho <= 0) {
            throw new IllegalArgumentException("O tamanho do processo deve ser positivo: " + tamanho);
        }
        this.id = id;
        this.tamanho = tamanho;
    }

    public int getId() { return id; }
    public int getTamanho() { return tamanho; }

    @Override
    public String toString() {
        return "P" + id + "(" + tamanho + ")";
    }
}
