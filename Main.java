import java.util.Scanner;

public class Main {

    // Ponto de entrada: mostra o menu em repeticao e chama a opcao escolhida ate digitar 0.
    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        SistemaEstoque sistema = new SistemaEstoque();
        int opcao = -1;

        System.out.println("=== EstoqueFácil ===");

        while (opcao != 0) {
            mostrarMenu();
            System.out.print("Escolha uma opção: ");
            opcao = lerInt(entrada);
            if (opcao == 1) {
                cadastrarFornecedor(entrada, sistema);
            } else if (opcao == 2) {
                cadastrarProduto(entrada, sistema);
            } else if (opcao == 3) {
                listarProdutos(sistema);
            } else if (opcao == 4) {
                buscarProduto(entrada, sistema);
            } else if (opcao == 5) {
                registrarEntrada(entrada, sistema);
            } else if (opcao == 6) {
                registrarSaida(entrada, sistema);
            } else if (opcao == 7) {
                mostrarHistorico(sistema);
            } else if (opcao == 8) {
                reposicao(entrada, sistema);
            } else if (opcao == 9) {
                editarProduto(entrada, sistema);
            } else if (opcao == 10) {
                editarFornecedor(entrada, sistema);
            } else if (opcao == 0) {
                System.out.println("Até mais! Os dados desta sessão foram perdidos.");
            } else {
                System.out.println("Opção inválida. Tente de novo.");
            }
            System.out.println();
        }
        entrada.close();
    }

    // Le uma linha e converte; repete ate o usuario digitar um numero valido.
    public static int lerInt(Scanner entrada) {
        while (true) {
            try {
                return Integer.parseInt(entrada.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Valor inválido. Digite um número inteiro: ");
            }
        }
    }

    // Le uma linha e converte para decimal (aceita virgula); repete ate o valor ser valido.
    public static double lerDouble(Scanner entrada) {
        while (true) {
            try {
                return Double.parseDouble(entrada.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.print("Valor inválido. Digite um número (ex: 5,50): ");
            }
        }
    }

    // Mostra na tela as opcoes disponiveis do menu.
    public static void mostrarMenu() {
        System.out.println("1 - Cadastrar fornecedor");
        System.out.println("2 - Cadastrar produto");
        System.out.println("3 - Listar produtos");
        System.out.println("4 - Buscar produto");
        System.out.println("5 - Registrar entrada");
        System.out.println("6 - Registrar saída");
        System.out.println("7 - Ver histórico de movimentações");
        System.out.println("8 - Reposição inteligente");
        System.out.println("9 - Editar produto");
        System.out.println("10 - Editar fornecedor");
        System.out.println("0 - Sair");
    }

    // Pede os dados do fornecedor e tenta cadastra-lo, avisando se deu certo.
    public static void cadastrarFornecedor(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Código: ");
        int codigo = lerInt(entrada);

        System.out.print("Nome: ");
        String nome = entrada.nextLine();
        System.out.print("Telefone: ");
        String telefone = entrada.nextLine();
        System.out.print("E-mail: ");
        String email = entrada.nextLine();
        System.out.print("Cidade: ");
        String cidade = entrada.nextLine();

        Fornecedor fornecedor = new Fornecedor(codigo, nome, telefone, email, cidade);
        if (sistema.cadastrarFornecedor(fornecedor)) {
            System.out.println("Fornecedor cadastrado com sucesso!");
        } else {
            System.out.println("Não foi possível cadastrar. Verifique: campos obrigatórios preenchidos, e-mail com @, código maior que zero e não repetido, e se ainda há espaço.");
        }
    }

    // Pede os dados do produto e tenta cadastra-lo; exige um fornecedor ja cadastrado.
    public static void cadastrarProduto(Scanner entrada, SistemaEstoque sistema) {
        if (sistema.getTotalFornecedores() == 0) {
            System.out.println("Cadastre um fornecedor antes de cadastrar produtos.");
            return;
        }

        System.out.print("Código do produto: ");
        int codigo = lerInt(entrada);

        System.out.print("Nome: ");
        String nome = entrada.nextLine();
        System.out.print("Categoria: ");
        String categoria = entrada.nextLine();
        System.out.print("Preço: ");
        double preco = lerDouble(entrada);
        System.out.print("Quantidade inicial: ");
        int quantidade = lerInt(entrada);
        System.out.print("Estoque mínimo: ");
        int minimo = lerInt(entrada);
        System.out.print("Código do fornecedor: ");
        int codigoFornecedor = lerInt(entrada);

        Fornecedor fornecedor = sistema.buscarFornecedorPorCodigo(codigoFornecedor);
        if (fornecedor == null) {
            System.out.println("Esse fornecedor não está cadastrado.");
            return;
        }

        Produto produto = new Produto(codigo, nome, categoria, preco, quantidade, minimo, fornecedor);
        if (sistema.cadastrarProduto(produto)) {
            System.out.println("Produto cadastrado com sucesso!");
        } else {
            System.out.println("Não foi possível cadastrar. Verifique os dados e se o código já existe.");
        }
    }

    // Mostra todos os produtos cadastrados, um por linha.
    public static void listarProdutos(SistemaEstoque sistema) {
        if (sistema.getTotalProdutos() == 0) {
            System.out.println("Nenhum produto cadastrado ainda.");
            return;
        }
        for (Produto produto : sistema.getProdutos()) {
            System.out.println(produto);
        }
    }

    // Pede um codigo e mostra o produto correspondente, se existir.
    public static void buscarProduto(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Código do produto: ");
        int codigo = lerInt(entrada);

        Produto produto = sistema.buscarProdutoPorCodigo(codigo);
        if (produto == null) {
            System.out.println("Produto não encontrado.");
        } else {
            System.out.println(produto);
        }
    }

    // Pede os dados de uma entrada de estoque e a registra no sistema.
    public static void registrarEntrada(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Código do produto: ");
        int codigo = lerInt(entrada);
        System.out.print("Quantidade: ");
        int quantidade = lerInt(entrada);
        System.out.print("Motivo: ");
        String motivo = entrada.nextLine();
        System.out.print("Data e hora (ex: 11/11/2026 10:30): ");
        String dataHora = entrada.nextLine();

        if (sistema.registrarEntrada(codigo, quantidade, dataHora, motivo)) {
            System.out.println("Entrada registrada!");
        } else {
            System.out.println("Não foi possível registrar. Confira o código, a quantidade, a data e o motivo.");
        }
    }

    // Pede os dados de uma saida de estoque e a registra, se houver quantidade suficiente.
    public static void registrarSaida(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Código do produto: ");
        int codigo = lerInt(entrada);
        System.out.print("Quantidade: ");
        int quantidade = lerInt(entrada);
        System.out.print("Motivo: ");
        String motivo = entrada.nextLine();
        System.out.print("Data e hora (ex: 11/11/2026 10:30): ");
        String dataHora = entrada.nextLine();

        if (sistema.registrarSaida(codigo, quantidade, dataHora, motivo)) {
            System.out.println("Saída registrada!");
        } else {
            System.out.println("Não foi possível registrar. Confira o código, a quantidade, a data, o motivo e se há estoque suficiente.");
        }
    }

    // Mostra todas as entradas e saidas ja registradas, na ordem em que ocorreram.
    public static void mostrarHistorico(SistemaEstoque sistema) {
        Movimentacao[] historico = sistema.historicoMovimentacoes();
        if (historico.length == 0) {
            System.out.println("Nenhuma movimentação registrada ainda.");
            return;
        }
        for (Movimentacao movimentacao : historico) {
            System.out.println(movimentacao);
        }
    }

    // Mostra o produto atual, pede os novos dados e aplica a edicao (o estoque nao muda aqui).
    public static void editarProduto(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Código do produto a editar: ");
        int codigo = lerInt(entrada);
        Produto atual = sistema.buscarProdutoPorCodigo(codigo);
        if (atual == null) {
            System.out.println("Produto não encontrado.");
            return;
        }
        System.out.println("Atual: " + atual);

        System.out.print("Novo nome: ");
        String nome = entrada.nextLine();
        System.out.print("Nova categoria: ");
        String categoria = entrada.nextLine();
        System.out.print("Novo preço: ");
        double preco = lerDouble(entrada);
        System.out.print("Novo estoque mínimo: ");
        int minimo = lerInt(entrada);
        System.out.print("Código do fornecedor: ");
        int codigoFornecedor = lerInt(entrada);

        if (sistema.editarProduto(codigo, nome, categoria, preco, minimo, codigoFornecedor)) {
            System.out.println("Produto atualizado!");
        } else {
            System.out.println("Não foi possível editar. Verifique os dados e se o fornecedor existe.");
        }
    }

    // Mostra o fornecedor atual, pede os novos dados e aplica a edicao. O codigo nao muda.
    public static void editarFornecedor(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Código do fornecedor a editar: ");
        int codigo = lerInt(entrada);
        Fornecedor atual = sistema.buscarFornecedorPorCodigo(codigo);
        if (atual == null) {
            System.out.println("Fornecedor não encontrado.");
            return;
        }
        System.out.println("Atual: " + atual);

        System.out.print("Novo nome: ");
        String nome = entrada.nextLine();
        System.out.print("Novo telefone: ");
        String telefone = entrada.nextLine();
        System.out.print("Novo e-mail: ");
        String email = entrada.nextLine();
        System.out.print("Nova cidade: ");
        String cidade = entrada.nextLine();

        if (sistema.editarFornecedor(codigo, nome, telefone, email, cidade)) {
            System.out.println("Fornecedor atualizado!");
        } else {
            System.out.println("Não foi possível editar. Verifique os campos obrigatórios e o e-mail (precisa ter @).");
        }
    }

    // Pede a quantidade-alvo e mostra os produtos que precisam de reposicao.
    public static void reposicao(Scanner entrada, SistemaEstoque sistema) {
        System.out.print("Quantidade-alvo por produto: ");
        int alvo = lerInt(entrada);
        System.out.print(sistema.reposicaoInteligente(alvo));
    }
}
