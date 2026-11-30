
//Registra uma operacao de entrada ou saida realizada para um produto.


public class Movimentacao {
    private String tipo;
    private int quantidade;
    private String dataHora;
    private String motivo;
    private Produto produto;


    public Movimentacao(String tipo, int quantidade, String dataHora, String motivo, Produto produto)
    {
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.dataHora = dataHora;
        this.motivo = motivo;
        this.produto = produto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    @Override
    public String toString() {
        return "Movimentacao [tipo=" + tipo +
                ", quantidade=" + quantidade +
                ", dataHora=" + dataHora +
                ", motivo=" + motivo +
                ", produto=" + (produto != null ? produto.getNome() : "nenhum") + "]";
    }
}