import java.util.Comparator;

public class QuickSort {

    public static void ordenar(Pedido[] v, Comparator<Pedido> criterio) {
        quickSort(v, 0, v.length - 1, criterio);
    }

    private static void quickSort(Pedido[] v, int baixo, int alto, Comparator<Pedido> criterio) {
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

    private static int particionar(Pedido[] v, int baixo, int alto, Comparator<Pedido> criterio) {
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

    private static void trocar(Pedido[] v, int i, int j) {
        Pedido temp = v[i];
        v[i] = v[j];
        v[j] = temp;
    }
}
