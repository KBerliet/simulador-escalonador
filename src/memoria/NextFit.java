package memoria;

/**
 * Next Fit: igual ao First Fit, mas começa a busca de onde parou na última
 * alocação e dá a volta na lista (circular) se chegar ao fim.
 *
 * Guarda o endereço onde parou, e não o nó, porque um nó pode deixar de existir
 * quando blocos livres vizinhos são unidos.
 */
public class NextFit extends AlgoritmoAlocacao {
    private int posicao = 0;

    @Override
    public String getNome() {
        return "Next Fit";
    }

    @Override
    protected ResultadoBusca buscar(Memoria memoria, int tamanho) {
        Bloco inicio = memoria.blocoNoEndereco(posicao);
        Bloco atual = inicio;
        int examinados = 0;
        do {
            examinados++;
            if (atual.isLivre() && atual.getTamanho() >= tamanho) {
                return new ResultadoBusca(atual, examinados);
            }
            atual = (atual.getProximo() != null) ? atual.getProximo() : memoria.getCabeca();
        } while (atual != inicio);
        return ResultadoBusca.naoEncontrou(examinados);
    }

    @Override
    protected void aposAlocar(Memoria memoria, Bloco alocado) {
        // A próxima busca começa logo depois do processo que acabou de entrar
        posicao = (alocado.getFim() + 1) % memoria.getTamanhoTotal();
    }

    public int getPosicao() {
        return posicao;
    }
}
