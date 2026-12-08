package memoria;

import java.util.Random;

/** Gera processos com ID incremental e tamanho aleatório entre 10 e 50 unidades. */
public class GeradorDeProcessos {
    public static final int TAMANHO_MINIMO = 10;
    public static final int TAMANHO_MAXIMO = 50;

    private final Random random;
    private int proximoId = 1;

    /** Mesma seed = mesma sequência de processos, para comparar os algoritmos de forma justa. */
    public GeradorDeProcessos(long seed) {
        this.random = new Random(seed);
    }

    public Processo gerar() {
        int tamanho = TAMANHO_MINIMO + random.nextInt(TAMANHO_MAXIMO - TAMANHO_MINIMO + 1);
        return new Processo(proximoId++, tamanho);
    }
}
