import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pedido {
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int id;
    private final LocalDateTime dataPedido;
    private final String cliente;
    private final double valorTotal;
    private final String status;
    private final int quantidadeItens;
    private final String metodoPagamento;
    private final LocalDate dataEntrega;
    private final String cidade;
    private final String categoria;
    private final String linhaOriginal;

    private Pedido(int id, LocalDateTime dataPedido, String cliente, double valorTotal,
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

    public int getId() { return id; }
    public LocalDateTime getDataPedido() { return dataPedido; }
    public String getCliente() { return cliente; }
    public double getValorTotal() { return valorTotal; }
    public String getStatus() { return status; }
    public int getQuantidadeItens() { return quantidadeItens; }
    public String getMetodoPagamento() { return metodoPagamento; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public String getCidade() { return cidade; }
    public String getCategoria() { return categoria; }
    public String getLinhaOriginal() { return linhaOriginal; }
}
