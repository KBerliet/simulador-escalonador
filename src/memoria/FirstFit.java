package memoria;

/** First Fit: percorre a lista desde o início e usa o primeiro bloco livre que couber. */
public class FirstFit extends AlgoritmoAlocacao {

    @Override
    public String getNome() {
        return "First Fit";
    }

    @Override
    protected ResultadoBusca buscar(Memoria memoria, int tamanho) {
        int examinados = 0;
        for (Bloco b = memoria.getCabeca(); b != null; b = b.getProximo()) {
            examinados++;
            if (b.isLivre() && b.getTamanho() >= tamanho) {
                return new ResultadoBusca(b, examinados);
            }
        }
        return ResultadoBusca.naoEncontrou(examinados);
    }
}
