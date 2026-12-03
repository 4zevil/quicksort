import java.util.Comparator;

/**
 * Implementa a ordenação QuickSort para vetores de pedidos
 */
public class QuickSort {

    /**
     * Construtor vazio do algoritmo QuickSort
     */
    public QuickSort() {
    }

    /**
     * Ordena o vetor recebido de acordo com o critério informado
     *
     * @param v vetor de pedidos a ordenar
     * @param criterio critério que define a ordem dos pedidos
     */
    public static void ordenar(Pedido[] v, Comparator<Pedido> criterio) {
        quickSort(v, 0, v.length - 1, criterio);
    }

    /**
     * Ordena recursivamente os segmentos do vetor delimitados pelos índices informados
     *
     * @param v vetor de pedidos
     * @param baixo índice inicial do segmento
     * @param alto índice final do segmento
     * @param criterio critério que define a ordem dos pedidos
     */
    public static void quickSort(Pedido[] v, int baixo, int alto, Comparator<Pedido> criterio) {
        while (baixo < alto) {
            int p = particionar(v, baixo, alto, criterio);

            if (p - baixo + 1 < alto - p) {
                quickSort(v, baixo, p, criterio);
                baixo = p + 1;
            } else {
                quickSort(v, p + 1, alto, criterio);
                alto = p;
            }
        }
    }

    /**
     * Particiona um segmento do vetor em torno de um pivô
     *
     * @param v vetor de pedidos
     * @param baixo índice inicial do segmento
     * @param alto índice final do segmento
     * @param criterio critério que define a ordem dos pedidos
     * @return índice que divide as partições
     */
    public static int particionar(Pedido[] v, int baixo, int alto, Comparator<Pedido> criterio) {
        Pedido pivo = v[baixo + (alto - baixo) / 2];
        int i = baixo - 1;
        int j = alto + 1;

        while (true) {
            do {
                i++;
            } while (criterio.compare(v[i], pivo) < 0);

            do {
                j--;
            } while (criterio.compare(v[j], pivo) > 0);

            if (i >= j) {
                return j;
            }
            trocar(v, i, j);
        }
    }

    /**
     * Troca a posição de dois pedidos no vetor
     *
     * @param v vetor de pedidos
     * @param i índice do primeiro pedido
     * @param j índice do segundo pedido
     */
    public static void trocar(Pedido[] v, int i, int j) {
        Pedido temp = v[i];
        v[i] = v[j];
        v[j] = temp;
    }
}
