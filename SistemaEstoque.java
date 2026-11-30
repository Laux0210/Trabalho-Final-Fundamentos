import java.util.Arrays;

// Coordena as operacoes, os cadastros e as estruturas de dados do sistema.
// Usa vetores de capacidade fixa e uma matriz de inteiros para os totais.
// Só esta classe altera os vetores e a matriz; as demais classes recebem copias.

public class SistemaEstoque {

    // Capacidades maximas
    private static final int MAX_PRODUTOS = 100;
    private static final int MAX_FORNECEDORES = 50;
    private static final int MAX_MOVIMENTACOES = 500;

    // Vetores de capacidade fixa
    private Produto[] produtos;
    private Fornecedor[] fornecedores;
    private Movimentacao[] movimentacoes;

    // Matriz de totais: linha = produto, coluna 0 = total de entradas, coluna 1 = total de saidas
    private int[][] totais;

    // Contadores de elementos cadastrados
    private int totalProdutos;
    private int totalFornecedores;
    private int totalMovimentacoes;

    // Construtor: cria os vetores e a matriz com o tamanho fixo
    public SistemaEstoque() {
        this.produtos = new Produto[MAX_PRODUTOS];
        this.fornecedores = new Fornecedor[MAX_FORNECEDORES];
        this.movimentacoes = new Movimentacao[MAX_MOVIMENTACOES];
        this.totais = new int[MAX_PRODUTOS][2];
    }

    // ===== Leitura (devolve copias: quem chama nao altera os dados internos) =====

    public Produto[] getProdutos() {
        return Arrays.copyOf(produtos, totalProdutos);
    }

    public Fornecedor[] getFornecedores() {
        return Arrays.copyOf(fornecedores, totalFornecedores);
    }

    public int[][] getTotais() {
        int[][] copia = new int[totalProdutos][2];
        for (int i = 0; i < totalProdutos; i++) {
            copia[i][0] = totais[i][0];
            copia[i][1] = totais[i][1];
        }
        return copia;
    }

    // Contadores e capacidades: somente getters
    public int getTotalProdutos() {
        return totalProdutos;
    }

    public int getTotalFornecedores() {
        return totalFornecedores;
    }

    public int getTotalMovimentacoes() {
        return totalMovimentacoes;
    }

    public int getMaxProdutos() {
        return MAX_PRODUTOS;
    }

    public int getMaxFornecedores() {
        return MAX_FORNECEDORES;
    }

    public int getMaxMovimentacoes() {
        return MAX_MOVIMENTACOES;
    }

    // ===== Cadastros =====

    // Guarda o fornecedor no primeiro espaco livre.
    // Devolve true se deu certo, false se alguma regra barrou.
    public boolean cadastrarFornecedor(Fornecedor fornecedor) {
        if (!fornecedorValido(fornecedor)) {
            return false; // codigo invalido, campo obrigatorio vazio ou e-mail sem @
        }
        if (totalFornecedores >= MAX_FORNECEDORES) {
            return false; // nao ha mais espaco no vetor
        }
        if (buscarFornecedor(fornecedor.getCodigo()) != null) {
            return false; // ja existe alguem com esse codigo
        }
        fornecedores[totalFornecedores] = fornecedor;
        totalFornecedores++;
        return true;
    }

    // Guarda o produto no primeiro espaco livre. O estoque inicial ja entra nos totais.
    // Devolve true se deu certo, false se alguma regra barrou.
    public boolean cadastrarProduto(Produto produto) {
        if (produto == null || produto.getCodigo() <= 0
                || textoVazio(produto.getNome()) || textoVazio(produto.getCategoria())) {
            return false; // codigo invalido ou campo obrigatorio vazio
        }
        if (!precoValido(produto.getPreco())) {
            return false; // preco precisa ser maior que zero e finito
        }
        if (produto.getQuantidadeEstoque() < 0 || produto.getEstoqueMinimo() < 0) {
            return false; // quantidade nao pode ser negativa
        }
        if (produto.getFornecedor() == null
                || buscarFornecedor(produto.getFornecedor().getCodigo()) == null) {
            return false; // esse fornecedor ainda nao foi cadastrado
        }
        if (totalProdutos >= MAX_PRODUTOS) {
            return false; // nao ha mais espaco no vetor
        }
        if (buscarProduto(produto.getCodigo()) != null) {
            return false; // ja existe alguem com esse codigo
        }
        produtos[totalProdutos] = produto;
        totais[totalProdutos][0] = produto.getQuantidadeEstoque(); // o estoque inicial conta como entrada
        totalProdutos++;
        return true;
    }

    // ===== Movimentacoes =====

    // Soma uma quantidade ao estoque de um produto e guarda o registro no historico.
    public boolean registrarEntrada(int codigoProduto, int quantidade, String dataHora, String motivo) {
        if (quantidade <= 0) {
            return false; // a quantidade precisa ser maior que zero
        }
        if (textoVazio(dataHora) || textoVazio(motivo)) {
            return false; // data e motivo sao obrigatorios
        }
        if (totalMovimentacoes >= MAX_MOVIMENTACOES) {
            return false; // o historico ja esta cheio
        }
        int indice = indiceProduto(codigoProduto);
        if (indice == -1) {
            return false; // produto nao encontrado
        }
        Produto produto = produtos[indice];
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() + quantidade);
        totais[indice][0] += quantidade; // soma nas entradas desse produto
        movimentacoes[totalMovimentacoes] = new Movimentacao("entrada", quantidade, dataHora, motivo, produto);
        totalMovimentacoes++;
        return true;
    }

    // Tira uma quantidade do estoque de um produto e guarda o registro no historico.
    // Nao deixa sair mais do que existe no estoque.
    public boolean registrarSaida(int codigoProduto, int quantidade, String dataHora, String motivo) {
        if (quantidade <= 0) {
            return false; // a quantidade precisa ser maior que zero
        }
        if (textoVazio(dataHora) || textoVazio(motivo)) {
            return false; // data e motivo sao obrigatorios
        }
        if (totalMovimentacoes >= MAX_MOVIMENTACOES) {
            return false; // o historico ja esta cheio
        }
        int indice = indiceProduto(codigoProduto);
        if (indice == -1) {
            return false; // produto nao encontrado
        }
        Produto produto = produtos[indice];
        if (quantidade > produto.getQuantidadeEstoque()) {
            return false; // nao tem essa quantidade disponivel
        }
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - quantidade);
        totais[indice][1] += quantidade; // soma nas saidas desse produto
        movimentacoes[totalMovimentacoes] = new Movimentacao("saida", quantidade, dataHora, motivo, produto);
        totalMovimentacoes++;
        return true;
    }

    // ===== Edicoes =====

    // Edita os dados de um produto. A quantidade em estoque so muda por entrada e saida.
    public boolean editarProduto(int codigo, String nome, String categoria, double preco,
                                 int estoqueMinimo, int codigoFornecedor) {
        Produto produto = buscarProduto(codigo);
        Fornecedor fornecedor = buscarFornecedor(codigoFornecedor);
        if (produto == null || fornecedor == null) {
            return false; // produto ou fornecedor nao encontrado
        }
        if (textoVazio(nome) || textoVazio(categoria)) {
            return false; // campo obrigatorio vazio
        }
        if (!precoValido(preco) || estoqueMinimo < 0) {
            return false; // preco invalido ou minimo negativo
        }
        produto.setNome(nome);
        produto.setCategoria(categoria);
        produto.setPreco(preco);
        produto.setEstoqueMinimo(estoqueMinimo);
        produto.setFornecedor(fornecedor);
        return true;
    }

    // Edita os dados de um fornecedor. O codigo nao muda.
    public boolean editarFornecedor(int codigo, String nome, String telefone, String email, String cidade) {
        Fornecedor fornecedor = buscarFornecedor(codigo);
        if (fornecedor == null) {
            return false; // fornecedor nao encontrado
        }
        if (!fornecedorValido(new Fornecedor(codigo, nome, telefone, email, cidade))) {
            return false; // campo obrigatorio vazio ou e-mail sem @
        }
        fornecedor.setNome(nome);
        fornecedor.setTelefone(telefone);
        fornecedor.setEmail(email);
        fornecedor.setCidade(cidade);
        return true;
    }

    // ===== Consultas =====

    // Devolve o fornecedor com esse codigo, ou null se nao existir.
    public Fornecedor buscarFornecedorPorCodigo(int codigo) {
        return buscarFornecedor(codigo);
    }

    // Devolve o produto com esse codigo, ou null se nao existir.
    public Produto buscarProdutoPorCodigo(int codigo) {
        return buscarProduto(codigo);
    }

    // Devolve um vetor so com as movimentacoes ja registradas (sem as posicoes vazias).
    public Movimentacao[] historicoMovimentacoes() {
        return Arrays.copyOf(movimentacoes, totalMovimentacoes);
    }

    // Lista os produtos com estoque no minimo ou abaixo e sugere quanto comprar para chegar ao alvo.
    public String reposicaoInteligente(int quantidadeAlvo) {
        if (quantidadeAlvo <= 0) {
            return "A quantidade-alvo precisa ser maior que zero.\n";
        }
        String resultado = "";
        int encontrados = 0;
        for (int i = 0; i < totalProdutos; i++) {
            Produto produto = produtos[i];
            if (produto.getQuantidadeEstoque() <= produto.getEstoqueMinimo()) {
                int sugestao = quantidadeAlvo - produto.getQuantidadeEstoque();
                resultado = resultado + produto.getNome()
                        + ": estoque " + produto.getQuantidadeEstoque()
                        + " (minimo " + produto.getEstoqueMinimo()
                        + "), sugestão de compra: " + sugestao + "\n";
                encontrados++;
            }
        }
        if (encontrados == 0) {
            return "Nenhum produto esta no estoque minimo ou abaixo dele.\n";
        }
        return resultado;
    }

    // ===== Auxiliares internos =====

    // Devolve a posicao do produto no vetor, ou -1 se nao existir.
    private int indiceProduto(int codigo) {
        for (int i = 0; i < totalProdutos; i++) {
            if (produtos[i].getCodigo() == codigo) {
                return i;
            }
        }
        return -1;
    }

    // Busca interna de fornecedor pelo codigo; devolve null se nao achar.
    private Fornecedor buscarFornecedor(int codigo) {
        for (int i = 0; i < totalFornecedores; i++) {
            if (fornecedores[i].getCodigo() == codigo) {
                return fornecedores[i];
            }
        }
        return null;
    }

    // Busca interna de produto pelo codigo; devolve null se nao achar.
    private Produto buscarProduto(int codigo) {
        for (int i = 0; i < totalProdutos; i++) {
            if (produtos[i].getCodigo() == codigo) {
                return produtos[i];
            }
        }
        return null;
    }

    // Regras do fornecedor: codigo maior que zero, campos obrigatorios e e-mail com @.
    private boolean fornecedorValido(Fornecedor f) {
        return f != null && f.getCodigo() > 0
                && !textoVazio(f.getNome()) && !textoVazio(f.getTelefone())
                && !textoVazio(f.getCidade()) && !textoVazio(f.getEmail())
                && f.getEmail().contains("@");
    }

    // Preco precisa ser maior que zero e finito (rejeita NaN e Infinity).
    private boolean precoValido(double preco) {
        return preco > 0 && !Double.isInfinite(preco);
    }

    // Diz se o texto e nulo, vazio ou so espacos.
    private boolean textoVazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
