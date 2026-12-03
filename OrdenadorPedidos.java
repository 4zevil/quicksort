import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Aplicação de terminal para carregar, ordenar e salvar pedidos
 * 
 * @author Eduarda Santana Santos
 * @author Gabriel Lira Figueira
 * @author João Luís Aragão Rocha
 * @version 1.0
 */
public class OrdenadorPedidos {

    /** Local/nome do arquivo de entrada padrão */
    public static final String ENTRADA_PADRAO = "pedidos_quicksort.txt";
    /** Local/nome do arquivo de saída padrão */
    public static final String SAIDA_PADRAO = "pedidos_ordenados_quicksort.txt";

    /** Comparador para strings em português do Brasil */
    public static final Collator TEXTO = Collator.getInstance(Locale.forLanguageTag("pt-BR"));

    /**
     * Construtor vazio do ordenador de pedidos
     */
    public OrdenadorPedidos() {
    }

    /**
     * Inicia o programa, carrega os pedidos e exibe o menu com os critérios de ordenação
     */
    public static void main(String[] args) {
        /** Verificação do arquivo de entrada */
        String entrada = args.length > 0 ? args[0] : ENTRADA_PADRAO;
        /** Verificação do arquivo de saída padrão */
        String saida = args.length > 1 ? args[1] : SAIDA_PADRAO;

        /** Carregamento dos pedidos do arquivo de entrada */
        Pedido[] pedidos;
        try {
            pedidos = lerArquivo(entrada);
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo '" + entrada + "': " + e.getMessage());
            return;
        }
        System.out.println(pedidos.length + " pedidos carregados de " + entrada);

        /** Menu de opções para o usuário escolher o critério de ordenação */
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            exibirMenu();
            try {
                opcao = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            if (opcao == 0) {
                System.out.println("Encerrando...");
            } else if (opcao >= 1 && opcao <= 7) {

                Pedido[] copia = pedidos.clone();

                long inicio = System.nanoTime();
                QuickSort.ordenar(copia, criterio(opcao));
                long ms = (System.nanoTime() - inicio) / 1_000_000;

                try {
                    salvarArquivo(saida, copia);
                    System.out.println("Ordenação concluída em " + ms + " ms.");
                    System.out.println("Resultado salvo em: " + saida);
                    mostrarPrimeiros(copia, 5);
                } catch (IOException e) {
                    System.out.println("Erro ao salvar o arquivo: " + e.getMessage());
                }
            } else {
                System.out.println("Opção inválida.");
            }
        } while (opcao != 0);

        sc.close();
    }

    /**
     * Exibe as opções de ordenação disponíveis no terminal
     */
    public static void exibirMenu() {
        System.out.println("\n===== ORDER BY ED S.A =====");
        System.out.println("1 - Ordenação por Valor Total (maior para menor)");
        System.out.println("2 - Ordenação por Data do Pedido");
        System.out.println("3 - Ordenação por Data de Entrega Estimada");
        System.out.println("4 - Ordenação por Status do Pedido");
        System.out.println("5 - Ordenação por Cidade do Cliente");
        System.out.println("6 - Ordenação por Método de Pagamento");
        System.out.println("7 - Ordenação por Quantidade de Itens");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    /**
     * Cria o comparador principal de acordo com a opção escolhida, usando o id para desempate
     *
     * @param opcao opção de ordenação; valores de 1 a 6 selecionam critérios específicos e os
     *              demais selecionam a quantidade de itens
     * @return comparador de pedidos para o critério selecionado
     */
    public static Comparator<Pedido> criterio(int opcao) {
        Comparator<Pedido> principal;
        switch (opcao) {
            case 1:

                principal = (a, b) -> Double.compare(b.getValorTotal(), a.getValorTotal());
                break;
            case 2:
                principal = (a, b) -> a.getDataPedido().compareTo(b.getDataPedido());
                break;
            case 3:
                principal = (a, b) -> a.getDataEntrega().compareTo(b.getDataEntrega());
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
                principal = (a, b) -> Integer.compare(a.getQuantidadeItens(), b.getQuantidadeItens());
                break;
        }
        return principal.thenComparingInt(Pedido::getId);
    }

    /**
     * Lê o arquivo com os pedidos e converte as linhas válidas em objetos do tipo Pedido
     *
     * @param caminho caminho do arquivo a ser lido
     * @return array com os pedidos encontrados no arquivo
     * @throws IOException se ocorrer um erro ao abrir ou ler o arquivo
     */
    public static Pedido[] lerArquivo(String caminho) throws IOException {
        List<Pedido> lista = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Paths.get(caminho), StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;
                linha = linha.trim();
                if (linha.isEmpty()) {
                    continue;
                }
                try {
                    lista.add(Pedido.deLinha(linha));
                } catch (IllegalArgumentException e) {
                    System.out.println("Linha " + numeroLinha + " ignorada: " + e.getMessage());
                }
            }
        }
        return lista.toArray(new Pedido[0]);
    }

    /**
     * Grava os pedidos em um novo arquivo, preservando a linha original de cada pedido
     *
     * @param caminho caminho do arquivo de saída
     * @param pedidos array com os pedidos que serão gravados
     * @throws IOException se ocorrer um erro ao abrir ou gravar o arquivo
     */
    public static void salvarArquivo(String caminho, Pedido[] pedidos) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(caminho), StandardCharsets.UTF_8)) {
            for (Pedido p : pedidos) {
                bw.write(p.getLinhaOriginal());
                bw.newLine();
            }
        }
    }

    /**
     * Exibe no terminal os primeiros pedidos do vetor
     *
     * @param pedidos array com os pedidos a exibir
     * @param n quantidade de pedidos a ser exibidos
     */
    public static void mostrarPrimeiros(Pedido[] pedidos, int n) {
        System.out.println("Primeiros registros:");
        for (int i = 0; i < Math.min(n, pedidos.length); i++) {
            System.out.println("  " + pedidos[i].getLinhaOriginal());
        }
    }
}
