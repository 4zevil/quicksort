import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa um pedido obtido a partir do arquivo lido
 */
public class Pedido {
    /** Formato usado para interpretar a data e hora do pedido */
    public static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Identificador único do pedido */
    public final int id;
    /** Data e hora em que o pedido foi realizado */
    public final LocalDateTime dataPedido;
    /** Nome do cliente que realizou o pedido */
    public final String cliente;
    /** Valor total do pedido */
    public final double valorTotal;
    /** Situação atual do pedido */
    public final String status;
    /** Quantidade de itens incluídos no pedido */
    public final int quantidadeItens;
    /** Método de pagamento utilizado no pedido */
    public final String metodoPagamento;
    /** Data estimada para a entrega do pedido */
    public final LocalDate dataEntrega;
    /** Cidade do cliente */
    public final String cidade;
    /** Categoria do pedido */
    public final String categoria;
    /** Linha original do arquivo da qual o pedido foi criado */
    public final String linhaOriginal;

    /**
     * Construtor do pedido
     *
     * @param id identificador do pedido
     * @param dataPedido data e hora em que o pedido foi realizado
     * @param cliente nome do cliente
     * @param valorTotal valor total do pedido
     * @param status situação atual do pedido
     * @param quantidadeItens quantidade de itens do pedido
     * @param metodoPagamento método de pagamento utilizado
     * @param dataEntrega data estimada de entrega
     * @param cidade cidade do cliente
     * @param categoria categoria do pedido
     * @param linhaOriginal conteúdo original da linha de entrada
     */
    public Pedido(int id, LocalDateTime dataPedido, String cliente, double valorTotal,
                   String status, int quantidadeItens, String metodoPagamento,
                   LocalDate dataEntrega, String cidade, String categoria,
                   String linhaOriginal) {
        this.id = id;
        this.dataPedido = dataPedido;
        this.cliente = cliente;
        this.valorTotal = valorTotal;
        this.status = status;
        this.quantidadeItens = quantidadeItens;
        this.metodoPagamento = metodoPagamento;
        this.dataEntrega = dataEntrega;
        this.cidade = cidade;
        this.categoria = categoria;
        this.linhaOriginal = linhaOriginal;
    }

    /**
     * Converte uma linha do arquivo em um pedido
     *
     * @param linha linha com dez campos separados pelo caractere {@code |}
     * @return pedido criado a partir dos campos da linha
     * @throws IllegalArgumentException se a linha não tiver dez campos ou algum campo for inválido
     */
    public static Pedido deLinha(String linha) {
        String[] c = linha.split("\\|");
        if (c.length != 10) {
            throw new IllegalArgumentException("esperados 10 campos, encontrados " + c.length);
        }
        for (int i = 0; i < c.length; i++) {
            c[i] = c[i].trim();
        }
        try {
            return new Pedido(
                    Integer.parseInt(c[0]),
                    LocalDateTime.parse(c[1], FORMATO_DATA_HORA),
                    c[2],
                    Double.parseDouble(c[3]),
                    c[4],
                    Integer.parseInt(c[5]),
                    c[6],
                    LocalDate.parse(c[7]),
                    c[8],
                    c[9],
                    linha);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("campo inválido (" + e.getMessage() + ")");
        }
    }

    /**
     * Obtém o identificador do pedido
     *
     * @return identificador do pedido
     */
    public int getId() { return id; }
    /**
     * Obtém a data e hora em que o pedido foi realizado
     *
     * @return data e hora do pedido
     */
    public LocalDateTime getDataPedido() { return dataPedido; }
    /**
     * Obtém o nome do cliente
     *
     * @return nome do cliente
     */
    public String getCliente() { return cliente; }
    /**
     * Obtém o valor total do pedido
     *
     * @return valor total do pedido
     */
    public double getValorTotal() { return valorTotal; }
    /**
     * Obtém a situação atual do pedido
     *
     * @return situação atual do pedido
     */
    public String getStatus() { return status; }
    /**
     * Obtém a quantidade de itens do pedido
     *
     * @return quantidade de itens do pedido
     */
    public int getQuantidadeItens() { return quantidadeItens; }
    /**
     * Obtém o método de pagamento utilizado
     *
     * @return método de pagamento
     */
    public String getMetodoPagamento() { return metodoPagamento; }
    /**
     * Obtém a data estimada de entrega
     *
     * @return data estimada de entrega
     */
    public LocalDate getDataEntrega() { return dataEntrega; }
    /**
     * Obtém a cidade do cliente
     *
     * @return cidade do cliente
     */
    public String getCidade() { return cidade; }
    /**
     * Obtém a categoria do pedido
     *
     * @return categoria do pedido
     */
    public String getCategoria() { return categoria; }
    /**
     * Obtém o conteúdo original da linha de entrada
     *
     * @return conteúdo original da linha
     */
    public String getLinhaOriginal() { return linhaOriginal; }
}
