package memoria;

/**
 * Memória representada por uma lista encadeada de blocos ordenada por endereço,
 * como visto em sala: cada nó é um processo (P) ou um espaço livre (L).
 */
public class Memoria {
    public static final int TAMANHO_PADRAO = 1000;

    private final int tamanhoTotal;
    private Bloco cabeca;

    public Memoria() {
        this(TAMANHO_PADRAO);
    }

    public Memoria(int tamanhoTotal) {
        if (tamanhoTotal <= 0) {
            throw new IllegalArgumentException("O tamanho da memória deve ser positivo: " + tamanhoTotal);
        }
        this.tamanhoTotal = tamanhoTotal;
        this.cabeca = new Bloco(0, tamanhoTotal, null); // começa com um único bloco livre
    }

    public Bloco getCabeca() { return cabeca; }
    public int getTamanhoTotal() { return tamanhoTotal; }

    /**
     * Coloca o processo no início do bloco livre escolhido. Se sobrar espaço,
     * a sobra vira um novo bloco livre logo depois dele na lista.
     */
    public void alocar(Bloco livre, Processo processo) {
        if (!livre.isLivre() || livre.tamanho < processo.getTamanho()) {
            throw new IllegalArgumentException("Bloco " + livre + " não comporta " + processo);
        }
        int sobra = livre.tamanho - processo.getTamanho();
        if (sobra > 0) {
            Bloco resto = new Bloco(livre.inicio + processo.getTamanho(), sobra, null);
            resto.proximo = livre.proximo;
            livre.proximo = resto;
        }
        livre.tamanho = processo.getTamanho();
        livre.processo = processo;
    }

    /**
     * Libera o bloco do processo e une com os vizinhos livres (anterior e próximo),
     * para não deixar dois buracos seguidos na lista.
     *
     * @return false se o processo não estava na memória
     */
    public boolean desalocar(int idProcesso) {
        Bloco anterior = null;
        Bloco atual = cabeca;
        while (atual != null && (atual.isLivre() || atual.processo.getId() != idProcesso)) {
            anterior = atual;
            atual = atual.proximo;
        }
        if (atual == null) {
            return false;
        }

        atual.processo = null;
        if (atual.proximo != null && atual.proximo.isLivre()) {
            atual.tamanho += atual.proximo.tamanho;
            atual.proximo = atual.proximo.proximo;
        }
        if (anterior != null && anterior.isLivre()) {
            anterior.tamanho += atual.tamanho;
            anterior.proximo = atual.proximo;
        }
        return true;
    }

    /** Bloco que contém o endereço (usado pelo Next Fit para retomar a busca). */
    public Bloco blocoNoEndereco(int endereco) {
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (endereco >= b.inicio && endereco <= b.getFim()) {
                return b;
            }
        }
        throw new IllegalArgumentException("Endereço fora da memória: " + endereco);
    }

    public int getEspacoLivre() {
        int total = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (b.isLivre()) total += b.tamanho;
        }
        return total;
    }

    public int getEspacoOcupado() {
        return tamanhoTotal - getEspacoLivre();
    }

    public int getQuantidadeBlocosLivres() {
        int total = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (b.isLivre()) total++;
        }
        return total;
    }

    public int getMaiorBlocoLivre() {
        int maior = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (b.isLivre() && b.tamanho > maior) maior = b.tamanho;
        }
        return maior;
    }

    public int getQuantidadeBlocos() {
        int total = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) total++;
        return total;
    }

    /** Lista encadeada no formato P1[0-23] -> L[24-999]. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (b != cabeca) sb.append(" -> ");
            sb.append(b);
        }
        return sb.toString();
    }

    /** Barra com 1 caractere a cada "unidadesPorCaractere": # = ocupado, . = livre. */
    public String mapaVisual(int unidadesPorCaractere) {
        StringBuilder sb = new StringBuilder();
        Bloco b = cabeca;
        for (int inicio = 0; inicio < tamanhoTotal; inicio += unidadesPorCaractere) {
            int meio = Math.min(inicio + unidadesPorCaractere / 2, tamanhoTotal - 1);
            while (meio > b.getFim()) b = b.proximo;
            sb.append(b.isLivre() ? '.' : '#');
        }
        return sb.toString();
    }
}
