package memoria;

/**
 * Nó da lista encadeada que representa a memória. Cada nó é um segmento
 * contíguo: ocupado por um processo (P) ou livre (L, um "buraco").
 * Só a classe Memoria altera os campos.
 */
public final class Bloco {
    int inicio;
    int tamanho;
    Processo processo; // null = bloco livre
    Bloco proximo;

    Bloco(int inicio, int tamanho, Processo processo) {
        this.inicio = inicio;
        this.tamanho = tamanho;
        this.processo = processo;
    }

    public int getInicio() { return inicio; }
    public int getTamanho() { return tamanho; }
    public int getFim() { return inicio + tamanho - 1; }
    public Processo getProcesso() { return processo; }
    public Bloco getProximo() { return proximo; }
    public boolean isLivre() { return processo == null; }

    @Override
    public String toString() {
        String dono = isLivre() ? "L" : "P" + processo.getId();
        return dono + "[" + inicio + "-" + getFim() + "]";
    }
}
