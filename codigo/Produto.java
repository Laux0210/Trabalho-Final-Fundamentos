// Armazena os dados e o estado atual de cada item do estoque.
// O codigo nao muda depois do cadastro. Os setters sao de pacote:
// so o SistemaEstoque altera os dados do produto.

public class Produto {

    private final int codigo;
    private String nome;
    private String categoria;
    private double preco;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private Fornecedor fornecedor;

    public Produto(int codigo, String nome, String categoria, double preco, int quantidadeEstoque, int estoqueMinimo, Fornecedor fornecedor) {
        this.codigo = codigo;
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
        this.estoqueMinimo = estoqueMinimo;
        this.fornecedor = fornecedor;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPreco() {
        return preco;
    }

    void setPreco(double preco) {
        this.preco = preco;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    void setQuantidadeEstoque(int quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    @Override
    public String toString() {
        return "Produto [codigo=" + codigo +
                ", nome=" + nome +
                ", categoria=" + categoria +
                ", preco=" + preco +
                ", quantidadeEstoque=" + quantidadeEstoque +
                ", estoqueMinimo=" + estoqueMinimo +
                ", fornecedor=" + (fornecedor != null ? fornecedor.getNome() : "nenhum") + "]";
    }
}
