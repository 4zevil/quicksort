import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Suíte de testes automatizados e visuais para o projeto QuickSort (ORDER BY ED S.A.).
 * <p>
 * Valida o parsing de {@link Pedido}, os 7 critérios de ordenação com desempate por ID,
 * o particionamento de Hoare com pivô do meio em {@link QuickSort}, casos de borda,
 * ausência de StackOverflow em vetores já ordenados/invertidos, integridade de multiconjunto,
 * execução ponta a ponta de {@link OrdenadorPedidos} e homologação na base oficial de 50.000 pedidos.
 * </p>
 *
 * @author Gabriel Lira Figueira
 * @author Eduarda Santana Santos
 * @author João Luís Aragão Rocha
 * @version 1.0
 */
public class TestesQuickSort {

    /** Comparador textual sensível às regras de acentuação do português do Brasil. */
    public static final Collator TEXTO = Collator.getInstance(Locale.forLanguageTag("pt-BR"));

    /** Contador total de asserções executadas na suíte. */
    public static int totalTestes = 0;

    /** Contador de asserções que obtiveram êxito. */
    public static int sucessos = 0;

    /** Contador de asserções que falharam. */
    public static int falhas = 0;

    /**
     * Valida uma asserção e imprime o resultado visual no console.
     *
     * @param condicao  condição booleana esperada
     * @param descricao texto descritivo do teste
     */
    public static void verificar(boolean condicao, String descricao) {
        totalTestes++;
        if (condicao) {
            sucessos++;
            System.out.printf("  [OK]    %s%n", descricao);
        } else {
            falhas++;
            System.out.printf("  [FALHA] %s%n", descricao);
        }
    }

    /**
     * Imprime um cabeçalho estilizado para delimitar o relatório de execução.
     *
     * @param titulo texto exibido no cabeçalho principal
     */
    public static void imprimirCabecalho(String titulo) {
        System.out.println("\n================================================================================");
        System.out.println("  " + titulo);
        System.out.println("================================================================================");
    }

    /**
     * Imprime um separador visual para identificar cada cenário de teste.
     *
     * @param titulo nome ou descrição do cenário
     */
    public static void imprimirSecao(String titulo) {
        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.println("  " + titulo);
        System.out.println("--------------------------------------------------------------------------------");
    }

    /**
     * Verifica se o vetor de pedidos está ordenado de acordo com o critério informado.
     *
     * @param v        vetor de pedidos a verificar
     * @param criterio comparador utilizado na ordenação
     * @return {@code true} se todos os pares adjacentes respeitam a ordem; {@code false} caso contrário
     */
    public static boolean estaOrdenado(Pedido[] v, Comparator<Pedido> criterio) {
        for (int i = 0; i < v.length - 1; i++) {
            if (criterio.compare(v[i], v[i + 1]) > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Conta quantas vezes cada linha original aparece no vetor para validação de multiconjunto.
     *
     * @param v vetor de pedidos a inspecionar
     * @return mapa associando cada {@code linhaOriginal} à sua quantidade de ocorrências
     */
    public static Map<String, Integer> contarOcorrencias(Pedido[] v) {
        Map<String, Integer> mapa = new HashMap<>();
        for (Pedido p : v) {
            String chave = p.getLinhaOriginal();
            mapa.put(chave, mapa.getOrDefault(chave, 0) + 1);
        }
        return mapa;
    }

    /**
     * Lê um arquivo UTF-8 de pedidos e converte cada linha não vazia em {@link Pedido}.
     *
     * @param caminho caminho do arquivo de entrada
     * @return vetor contendo os pedidos carregados do arquivo
     * @throws IOException se ocorrer erro na leitura do arquivo
     */
    public static Pedido[] lerPedidos(Path caminho) throws IOException {
        List<Pedido> lista = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (!linha.isEmpty()) {
                    lista.add(Pedido.deLinha(linha));
                }
            }
        }
        return lista.toArray(new Pedido[0]);
    }

    /**
     * Constrói o comparador composto correspondente a uma das 7 opções do menu,
     * aplicando o desempate determinístico por ID crescente.
     *
     * @param opcao código do critério de ordenação (1 a 7)
     * @return comparador de {@link Pedido} com desempate por ID
     */
    public static Comparator<Pedido> criarCriterio(int opcao) {
        Comparator<Pedido> principal;
        switch (opcao) {
            case 1:
                principal = (a, b) -> Double.compare(b.getValorTotal(), a.getValorTotal());
                break;
            case 2:
                principal = Comparator.comparing(Pedido::getDataPedido);
                break;
            case 3:
                principal = Comparator.comparing(Pedido::getDataEntrega);
                break;
            case 4:
                principal = (a, b) -> TEXTO.compare(a.getStatus(), b.getStatus());
                break;
            case 5:
                principal = (a, b) -> TEXTO.compare(a.getCidade(), b.getCidade());
                break;
            case 6:
                principal = (a, b) -> TEXTO.compare(a.getMetodoPagamento(), b.getMetodoPagamento());
                break;
            default:
                principal = Comparator.comparingInt(Pedido::getQuantidadeItens);
                break;
        }
        return principal.thenComparingInt(Pedido::getId);
    }

    /**
     * Ponto de entrada da suíte de testes do QuickSort.
     *
     * @param args argumentos de linha de comando (não utilizados)
     * @throws IOException se houver falha ao ler arquivos durante os testes
     */
    public static void main(String[] args) throws IOException {
        imprimirCabecalho("SUÍTE DE TESTES VISUAIS E AUTOMATIZADOS: ORDER BY ED S.A. (QUICKSORT)");

        // -------------------------------------------------------------------------
        // [Cenário 1] Parsing de Pedido (Pedido.deLinha) e Tratamento de Erros
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 1: Parsing de Campos (Pedido.deLinha) e Validações");
        String linhaValida = "  42 | 2024-10-16 14:30:05 | Maria Alice | 1250.75 | Pago | 3 | Pix | 2024-10-20 | São Paulo | Eletrônicos  ";
        Pedido p = Pedido.deLinha(linhaValida.trim());
        verificar(p.getId() == 42, "ID extraído corretamente (42)");
        verificar(p.getCliente().equals("Maria Alice"), "Nome do cliente limpo com trim()");
        verificar(p.getValorTotal() == 1250.75, "Valor total convertido para double (1250.75)");
        verificar(p.getQuantidadeItens() == 3, "Quantidade de itens extraída (3)");
        verificar(p.getCidade().equals("São Paulo"), "Cidade preservada com acentuação UTF-8");
        verificar(p.getLinhaOriginal().equals(linhaValida.trim()), "Linha original preservada para saída");

        boolean erroCampos = false;
        try {
            Pedido.deLinha("1 | 2024-10-16 14:30:05 | Só três campos");
        } catch (IllegalArgumentException e) {
            erroCampos = true;
        }
        verificar(erroCampos, "Proteção: linha com menos de 10 campos lança IllegalArgumentException");

        boolean erroTipo = false;
        try {
            Pedido.deLinha("ABC | 2024-10-16 00:00:00 | Nome | 10.0 | Pago | 1 | Pix | 2024-10-20 | Recife | Livros");
        } catch (IllegalArgumentException e) {
            erroTipo = true;
        }
        verificar(erroTipo, "Proteção: ID não numérico ('ABC') lança IllegalArgumentException");

        // -------------------------------------------------------------------------
        // [Cenário 2] Demonstração Visual + Todos os 7 Critérios + Desempate por ID
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 2: Os 7 Critérios de Ordenação e Desempate por ID");
        Path arqTeste = Path.of("pedidos_quicksort_teste.txt");
        verificar(Files.exists(arqTeste), "Arquivo de amostra 'pedidos_quicksort_teste.txt' presente");

        if (Files.exists(arqTeste)) {
            Pedido[] baseAmostra = lerPedidos(arqTeste);
            verificar(baseAmostra.length == 6, "Amostra contém exatamente 6 pedidos");

            System.out.println("\n  [Visualização da Ordenação na Opção 1 - Maior Valor Total]:");
            Pedido[] vOp1 = baseAmostra.clone();
            QuickSort.ordenar(vOp1, criarCriterio(1));
            for (int i = 0; i < vOp1.length; i++) {
                System.out.printf("    #%d | ID %-2d | R$ %8.2f | %s%n",
                        (i + 1), vOp1[i].getId(), vOp1[i].getValorTotal(), vOp1[i].getCliente());
            }
            System.out.println();

            String[] nomesCriterios = {
                "",
                "Valor Total (maior -> menor)",
                "Data do Pedido (crescente)",
                "Data de Entrega (crescente)",
                "Status (A-Z pt-BR)",
                "Cidade (A-Z pt-BR)",
                "Método de Pagamento (A-Z pt-BR)",
                "Quantidade de Itens (crescente)"
            };

            for (int op = 1; op <= 7; op++) {
                Pedido[] copia = baseAmostra.clone();
                Comparator<Pedido> crit = criarCriterio(op);
                QuickSort.ordenar(copia, crit);
                verificar(estaOrdenado(copia, crit), "Critério " + op + " (" + nomesCriterios[op] + ") ordenado corretamente");
            }
        }

        // Teste explícito de desempate por ID quando valores principais são iguais
        Pedido emp1 = Pedido.deLinha("20 | 2023-05-10 00:00:00 | Joao | 500.00 | Pago | 2 | Pix | 2023-05-15 | Maceió | Livros");
        Pedido emp2 = Pedido.deLinha("5  | 2023-05-10 00:00:00 | Maria | 500.00 | Pago | 2 | Pix | 2023-05-15 | Maceió | Livros");
        Pedido emp3 = Pedido.deLinha("12 | 2023-05-10 00:00:00 | Pedro | 500.00 | Pago | 2 | Pix | 2023-05-15 | Maceió | Livros");
        Pedido[] empatados = new Pedido[]{ emp1, emp2, emp3 };
        Comparator<Pedido> critValor = criarCriterio(1);
        QuickSort.ordenar(empatados, critValor);
        verificar(empatados[0].getId() == 5 && empatados[1].getId() == 12 && empatados[2].getId() == 20,
                "Desempate determinístico por ID crescente (5 -> 12 -> 20) quando valores são iguais");

        // -------------------------------------------------------------------------
        // [Cenário 3] Casos de Borda (Corner Cases)
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 3: Casos de Borda (Vazio, Unitário, 2 Elementos)");
        Pedido[] vazio = new Pedido[0];
        QuickSort.ordenar(vazio, critValor);
        verificar(vazio.length == 0, "Vetor vazio: executa sem exceções");

        Pedido[] unitario = new Pedido[]{ emp1 };
        QuickSort.ordenar(unitario, critValor);
        verificar(unitario.length == 1 && unitario[0].getId() == 20, "Vetor unitário: mantém único elemento intacto");

        Pedido pMaiorVal = Pedido.deLinha("1 | 2023-01-01 00:00:00 | A | 900.00 | Pago | 1 | Pix | 2023-01-05 | Recife | Livros");
        Pedido pMenorVal = Pedido.deLinha("2 | 2023-01-01 00:00:00 | B | 100.00 | Pago | 1 | Pix | 2023-01-05 | Recife | Livros");
        Pedido[] doisInvertidos = new Pedido[]{ pMenorVal, pMaiorVal };
        QuickSort.ordenar(doisInvertidos, critValor);
        verificar(doisInvertidos[0].getId() == 1 && doisInvertidos[1].getId() == 2,
                "Dois elementos invertidos: particionamento posiciona maior valor primeiro");

        // -------------------------------------------------------------------------
        // [Cenário 4] Resistência a StackOverflow (Já Ordenado, Invertido e Todos Iguais)
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 4: Estabilidade de Pilha (Ordenado, Invertido e Valores Iguais - 5.000 itens)");
        int nEstresse = 5000;
        Pedido[] jaOrdenado = new Pedido[nEstresse];
        Pedido[] invertido = new Pedido[nEstresse];
        Pedido[] todosIguais = new Pedido[nEstresse];
        for (int i = 0; i < nEstresse; i++) {
            jaOrdenado[i] = Pedido.deLinha((i + 1) + " | 2024-01-01 00:00:00 | Cliente | " + (nEstresse - i) + ".0 | Pago | 1 | Pix | 2024-01-05 | Aracaju | Geral");
            invertido[i] = Pedido.deLinha((nEstresse - i) + " | 2024-01-01 00:00:00 | Cliente | " + (i + 1) + ".0 | Pago | 1 | Pix | 2024-01-05 | Aracaju | Geral");
            todosIguais[i] = Pedido.deLinha((nEstresse - i) + " | 2024-01-01 00:00:00 | Cliente | 100.0 | Pago | 1 | Pix | 2024-01-05 | Aracaju | Geral");
        }

        QuickSort.ordenar(jaOrdenado, critValor);
        QuickSort.ordenar(invertido, critValor);
        QuickSort.ordenar(todosIguais, critValor);
        verificar(estaOrdenado(jaOrdenado, critValor), "5.000 já ordenados: sem StackOverflow (pivô do meio + TCO)");
        verificar(estaOrdenado(invertido, critValor), "5.000 totalmente invertidos: ordenados sem StackOverflow");
        verificar(estaOrdenado(todosIguais, critValor) && todosIguais[0].getId() == 1 && todosIguais[nEstresse - 1].getId() == nEstresse,
                "5.000 com mesmo valor: particionamento Hoare não trava e desempata por ID");

        // -------------------------------------------------------------------------
        // [Cenário 5] Carga Aleatória e Integridade de Multiconjunto (5.000 itens)
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 5: Carga Aleatória e Integridade de Multiconjunto (5.000 itens)");
        Random rng = new Random(2026);
        Pedido[] aleatorios = new Pedido[nEstresse];
        String[] cidades = { "São Paulo", "Rio de Janeiro", "Aracaju", "Salvador", "Maceió" };
        for (int i = 0; i < nEstresse; i++) {
            double val = Math.round(rng.nextDouble() * 10000.0 * 100.0) / 100.0;
            String cid = cidades[rng.nextInt(cidades.length)];
            aleatorios[i] = Pedido.deLinha((i + 1) + " | 2024-05-01 10:00:00 | Cliente " + i + " | " + val + " | Pago | " + (1 + rng.nextInt(10)) + " | Pix | 2024-05-10 | " + cid + " | Tech");
        }
        Map<String, Integer> freqAntes = contarOcorrencias(aleatorios);
        Comparator<Pedido> critCidade = criarCriterio(5);
        QuickSort.ordenar(aleatorios, critCidade);
        Map<String, Integer> freqDepois = contarOcorrencias(aleatorios);

        verificar(estaOrdenado(aleatorios, critCidade), "5.000 aleatórios ordenados por Cidade (pt-BR) + ID");
        verificar(freqAntes.equals(freqDepois), "Integridade de multiconjunto: zero registros perdidos ou duplicados");

        // -------------------------------------------------------------------------
        // [Cenário 6] Execução Ponta a Ponta do Menu (OrdenadorPedidos.main)
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 6: Teste Ponta a Ponta (OrdenadorPedidos.main com Menu e I/O)");
        Path tempOut = Files.createTempFile("teste_quicksort_saida_", ".txt");
        InputStream stdinOriginal = System.in;
        try {
            // Simula usuário escolhendo opção 1 (Valor Total) e depois 0 (Sair)
            System.setIn(new ByteArrayInputStream("1\n0\n".getBytes(StandardCharsets.UTF_8)));
            OrdenadorPedidos.main(new String[]{ arqTeste.toString(), tempOut.toString() });

            Pedido[] gravados = lerPedidos(tempOut);
            verificar(gravados.length == 6, "OrdenadorPedidos gravou todas as 6 linhas no arquivo de saída");
            verificar(estaOrdenado(gravados, criarCriterio(1)), "Arquivo salvo por OrdenadorPedidos está estritamente ordenado");
        } finally {
            System.setIn(stdinOriginal);
            Files.deleteIfExists(tempOut);
        }

        // -------------------------------------------------------------------------
        // [Cenário 7] Homologação na Base Oficial Completa (pedidos_quicksort.txt - 50.000)
        // -------------------------------------------------------------------------
        imprimirSecao("CENÁRIO 7: Homologação na Base Oficial (pedidos_quicksort.txt - 50.000 pedidos)");
        Path arqOficial = Path.of("pedidos_quicksort.txt");
        verificar(Files.exists(arqOficial), "Arquivo oficial 'pedidos_quicksort.txt' presente na raiz");

        Pedido[] oficial = new Pedido[0];
        long msLeitura = 0, msSortValor = 0, msSortCidade = 0;

        if (Files.exists(arqOficial)) {
            long t0 = System.nanoTime();
            oficial = lerPedidos(arqOficial);
            msLeitura = (System.nanoTime() - t0) / 1_000_000;

            verificar(oficial.length == 50000, "Base oficial carregou exatamente 50.000 pedidos válidos");

            Map<String, Integer> antesOficial = contarOcorrencias(oficial);

            // Benchmark 1: Ordenação numérica (Valor Total)
            Pedido[] copiaValor = oficial.clone();
            t0 = System.nanoTime();
            QuickSort.ordenar(copiaValor, criarCriterio(1));
            msSortValor = (System.nanoTime() - t0) / 1_000_000;

            verificar(estaOrdenado(copiaValor, criarCriterio(1)), "50.000 pedidos ordenados por Valor Total (maior -> menor) + ID");
            verificar(antesOficial.equals(contarOcorrencias(copiaValor)), "Integridade preservada nos 50.000 pedidos (Valor Total)");

            // Benchmark 2: Ordenação textual pt-BR com Collator (Cidade)
            Pedido[] copiaCidade = oficial.clone();
            t0 = System.nanoTime();
            QuickSort.ordenar(copiaCidade, criarCriterio(5));
            msSortCidade = (System.nanoTime() - t0) / 1_000_000;

            verificar(estaOrdenado(copiaCidade, criarCriterio(5)), "50.000 pedidos ordenados por Cidade (Collator pt-BR) + ID");

            oficial = copiaValor;
        }

        imprimirResumoFinal(oficial, msLeitura, msSortValor, msSortCidade);
    }

    /**
     * Imprime o quadro resumo final das asserções e o diagnóstico de desempenho
     * obtido na ordenação da base oficial de 50.000 pedidos.
     *
     * @param oficialOrdenadoValor vetor da base oficial ordenado pelo valor total
     * @param msLeitura            tempo de leitura I/O em milissegundos
     * @param msSortValor          tempo de ordenação por valor total em milissegundos
     * @param msSortCidade         tempo de ordenação por cidade com {@link Collator} em milissegundos
     */
    public static void imprimirResumoFinal(Pedido[] oficialOrdenadoValor, long msLeitura, long msSortValor, long msSortCidade) {
        System.out.println("\n================================================================================");
        System.out.println("  RESUMO FINAL DOS TESTES EXECUTADOS");
        System.out.println("================================================================================");
        System.out.printf("  Total de asserções executadas : %d%n", totalTestes);
        System.out.printf("  Verificações com sucesso      : %d%n", sucessos);
        System.out.printf("  Falhas detectadas             : %d%n", falhas);
        if (falhas == 0) {
            System.out.println("  STATUS GERAL                  : >>> TODOS OS TESTES PASSARAM COM 100% DE SUCESSO! <<<");
        } else {
            System.out.println("  STATUS GERAL                  : >>> ATENÇÃO: EXISTEM FALHAS NOS TESTES! <<<");
        }
        System.out.println("================================================================================");

        if (oficialOrdenadoValor.length > 0) {
            System.out.println("\n--------------------------------------------------------------------------------");
            System.out.println("  DIAGNÓSTICO DE PERFORMANCE O(N log N) - BASE OFICIAL (50.000 PEDIDOS)");
            System.out.println("--------------------------------------------------------------------------------");
            System.out.printf("  Total de pedidos processados   : %,d%n", oficialOrdenadoValor.length);
            System.out.printf("  Tempo de Leitura I/O           : %d ms%n", msLeitura);
            System.out.printf("  QuickSort (Valor Total)        : %d ms%n", msSortValor);
            System.out.printf("  QuickSort (Cidade pt-BR)       : %d ms%n", msSortCidade);
            System.out.println("\n  [Top 3 Pedidos Mais Caros e Último]:");
            System.out.printf("  #1      : %s%n", oficialOrdenadoValor[0].getLinhaOriginal());
            System.out.printf("  #2      : %s%n", oficialOrdenadoValor[1].getLinhaOriginal());
            System.out.printf("  #3      : %s%n", oficialOrdenadoValor[2].getLinhaOriginal());
            System.out.println("  ...");
            System.out.printf("  #50.000 : %s%n", oficialOrdenadoValor[oficialOrdenadoValor.length - 1].getLinhaOriginal());
            System.out.println("--------------------------------------------------------------------------------\n");
        }
    }
}
