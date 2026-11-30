// Representa uma empresa ou pessoa que fornece produtos ao estoque.
// O codigo nao muda depois do cadastro. Os setters sao de pacote,
// usados apenas pela edicao feita no SistemaEstoque.

public class Fornecedor {

    private final int codigo;
    private String nome;
    private String telefone;
    private String email;
    private String cidade;

    public Fornecedor(int codigo, String nome, String telefone, String email, String cidade) {
        this.codigo = codigo;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.cidade = cidade;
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

    public String getTelefone() {
        return telefone;
    }

    void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    void setEmail(String email) {
        this.email = email;
    }

    public String getCidade() {
        return cidade;
    }

    void setCidade(String cidade) {
        this.cidade = cidade;
    }

    @Override
    public String toString() {
        return "Fornecedor [codigo=" + codigo +
                ", nome=" + nome +
                ", telefone=" + telefone +
                ", email=" + email +
                ", cidade=" + cidade + "]";
    }
}
