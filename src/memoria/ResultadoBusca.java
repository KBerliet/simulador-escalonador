package memoria;

/** Resultado de uma busca por bloco livre: o bloco escolhido (ou nenhum) e quantos nós foram examinados. */
public final class ResultadoBusca {
    private final Bloco bloco;
    private final int examinados;

    public ResultadoBusca(Bloco bloco, int examinados) {
        this.bloco = bloco;
        this.examinados = examinados;
    }

    public static ResultadoBusca naoEncontrou(int examinados) {
        return new ResultadoBusca(null, examinados);
    }

    public boolean encontrou() { return bloco != null; }
    public Bloco getBloco() { return bloco; }
    public int getExaminados() { return examinados; }
}
