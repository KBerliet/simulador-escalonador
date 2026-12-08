package memoria;

/**
 * Best Fit: percorre a lista inteira e usa o menor bloco livre que couber,
 * deixando a menor sobra possível. Para antes se achar um bloco do tamanho exato.
 */
public class BestFit extends AlgoritmoAlocacao {

    @Override
    public String getNome() {
        return "Best Fit";
    }

    @Override
    protected ResultadoBusca buscar(Memoria memoria, int tamanho) {
        Bloco melhor = null;
        int examinados = 0;
        for (Bloco b = memoria.getCabeca(); b != null; b = b.getProximo()) {
            examinados++;
            if (!b.isLivre() || b.getTamanho() < tamanho) {
                continue;
            }
            if (melhor == null || b.getTamanho() < melhor.getTamanho()) {
                melhor = b;
            }
            if (b.getTamanho() == tamanho) {
                break; // encaixe exato: não existe opção melhor
            }
        }
        return new ResultadoBusca(melhor, examinados);
    }
}
