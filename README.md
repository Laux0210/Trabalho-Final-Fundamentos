# EstoqueFácil: Sistema de Controle de Estoque

Trabalho Final da disciplina **Fundamentos de Programação em Java**.

---

## a) Autores

| Nome | Matrícula |
|------|-----------|
| João vitor martins | 26103552 |
| José Lucas | 26103574 |

---

## b) Descrição geral do sistema

O EstoqueFácil é um sistema de controle de estoque executado no terminal, escrito em Java. Ele ajuda uma pequena loja a cadastrar produtos e fornecedores, registrar entradas e saídas de mercadorias, acompanhar o histórico de movimentações e identificar produtos que precisam de reposição.

Os dados ficam apenas na memória durante a execução. Não há banco de dados nem gravação em arquivos, então ao sair do programa tudo é perdido. Essa escolha segue o escopo da disciplina, que pede vetores de tamanho fixo e uma matriz de inteiros no lugar de coleções dinâmicas.

### Funcionalidades

| Opção | Função | O que faz |
|-------|--------|-----------|
| 1 | Cadastrar fornecedor | Pede código, nome, telefone, e-mail e cidade, valida os campos e guarda o fornecedor no primeiro espaço livre. |
| 2 | Cadastrar produto | Pede código, nome, categoria, preço, quantidade inicial, estoque mínimo e código do fornecedor. Exige ao menos um fornecedor cadastrado. |
| 3 | Listar produtos | Mostra todos os produtos cadastrados com seus dados e quantidade atual. |
| 4 | Buscar produto | Procura um produto pelo código e mostra seus dados. |
| 5 | Registrar entrada | Soma uma quantidade ao estoque, registra a movimentação e acumula o total na coluna de entradas. |
| 6 | Registrar saída | Retira uma quantidade do estoque, desde que haja saldo suficiente. Registra a movimentação e acumula o total na coluna de saídas. |
| 7 | Ver histórico de movimentações | Lista todas as entradas e saídas na ordem em que aconteceram. |
| 8 | Reposição inteligente | Informa os produtos com estoque igual ou abaixo do mínimo e sugere quanto comprar para chegar a uma quantidade-alvo informada. |
| 9 | Editar produto | Mostra os dados atuais, pede os novos (nome, categoria, preço, estoque mínimo e fornecedor) e aplica as mesmas regras do cadastro. A quantidade em estoque não muda aqui. |
| 10 | Editar fornecedor | Mostra os dados atuais e pede os novos (nome, telefone, e-mail e cidade). O código não muda. |
| 0 | Sair | Encerra o programa. |

### Menu

```text
1 - Cadastrar fornecedor
2 - Cadastrar produto
3 - Listar produtos
4 - Buscar produto
5 - Registrar entrada
6 - Registrar saída
7 - Ver histórico de movimentações
8 - Reposição inteligente
9 - Editar produto
10 - Editar fornecedor
0 - Sair
```

### Reposição inteligente (funcionalidade inovadora)

A opção 8 percorre o vetor de produtos e separa os que estão com estoque igual ou abaixo do mínimo. Para cada um, calcula quanto comprar: a quantidade-alvo informada menos o estoque atual. Se nenhum produto estiver abaixo do mínimo, avisa isso. Ela usa só os dados já cadastrados, sem serviços externos.

![Método reposicaoInteligente em SistemaEstoque.java](video-prints/01_reposicao_inteligente.png)

*Trecho mostrado no vídeo; os números de linha podem diferir da versão final do código.*

### Regras de validação

- Campos obrigatórios não podem ficar vazios (fornecedor: nome, telefone, e-mail e cidade; produto: nome e categoria).
- Código de fornecedor e de produto deve ser maior que zero e não pode se repetir.
- E-mail do fornecedor precisa conter `@`.
- Preço deve ser maior que zero e finito; `NaN` e infinito são recusados (aceita vírgula ou ponto, por exemplo `5,50`).
- Movimentações exigem data e hora e motivo preenchidos.
- Quantidades iniciais e estoques mínimos não podem ser negativos.
- Entradas e saídas devem ter quantidade maior que zero.
- Edições seguem as mesmas regras dos cadastros, e o código nunca é alterado.
- Uma saída não pode ser maior que o estoque disponível.
- Produto só pode ser cadastrado com um fornecedor já cadastrado.
- Operações de busca e movimentação exigem um código de produto existente.
- Se não houver espaço nos vetores, o cadastro ou a movimentação é recusado.
- Opções inválidas no menu e números digitados incorretamente são pedidos novamente.

### Limites de capacidade

| Estrutura | Capacidade |
|-----------|-----------|
| Produtos | 100 |
| Fornecedores | 50 |
| Movimentações | 500 |

---

## c) Diagrama de classes e composição

O diagrama completo está em `diagramas/diagrama_com_relacionamentos.drawio` (abra no draw.io ou no IntelliJ). A versão em imagem foi gerada de `diagramas/diagrama_de_classes.svg`.

![Diagrama de classes do EstoqueFácil](diagramas/diagrama_de_classes.png)

No diagrama, a seta tracejada indica dependência (`Main` usa `SistemaEstoque`), os losangos vazios indicam que `SistemaEstoque` mantém vetores de `Movimentacao` (até 500), `Produto` (até 100) e `Fornecedor` (até 50), e as setas cheias indicam associação por atributo (`Movimentacao` guarda um `Produto` e `Produto` guarda um `Fornecedor`). Abaixo, o mesmo esquema em texto.

```
Main ──────────────► SistemaEstoque
                        │  composição (vetores de tamanho fixo)
          ┌─────────────┼──────────────────┐
          ▼             ▼                  ▼
      Produto[]   Fornecedor[]     Movimentacao[]
          │                                ▲
          │ referencia                     │ referencia
          ▼                                │
      Fornecedor ◄─────── Produto ─────────┘
```

| Classe | Responsabilidade | Atributos principais |
|--------|------------------|----------------------|
| `Main` | Ponto de entrada. Mostra o menu, lê as opções e chama o método correspondente. | Não possui estado. Usa um `Scanner` para leitura. |
| `SistemaEstoque` | Coordena as operações e guarda os dados em vetores fixos e na matriz de totais. Só ela altera os vetores; os getters devolvem cópias. | `Produto[] produtos`, `Fornecedor[] fornecedores`, `Movimentacao[] movimentacoes`, `int[][] totais`, contadores e constantes de capacidade. |
| `Produto` | Dados e estado atual de cada item do estoque. | `codigo`, `nome`, `categoria`, `preco`, `quantidadeEstoque`, `estoqueMinimo`, `fornecedor`. |
| `Fornecedor` | Empresa ou pessoa que abastece a loja. | `codigo`, `nome`, `telefone`, `email`, `cidade`. |
| `Movimentacao` | Registro de uma entrada ou saída de um produto. | `tipo` (`"entrada"` ou `"saida"`), `quantidade`, `dataHora`, `motivo`, `produto`. |

Atributos e construtor de `Produto` e de `Movimentacao`:

![Atributos e construtor de Produto](video-prints/04_produto_atributos_construtor.png)

![Atributos de Movimentacao](video-prints/05_movimentacao_atributos.png)

*Trechos mostrados no vídeo; na versão final o `codigo` de `Produto` e de `Fornecedor` é `final`.*

**Composição e associação.** `SistemaEstoque` é dono dos vetores: se o objeto `SistemaEstoque` deixa de existir, os produtos, fornecedores e movimentações deixam de existir com ele. Essa é a relação de composição. Já `Produto` guarda uma referência a um `Fornecedor` que existe independentemente, e `Movimentacao` guarda uma referência a um `Produto`. Essas são associações simples, em que um objeto aponta para outro sem controlar sua vida.

Vetores e matriz no `SistemaEstoque`:

![Vetores e matriz de totais](video-prints/03_vetores_e_matriz.png)

**Matriz de totais.** `int[][] totais` tem uma linha por produto, na mesma posição em que ele está no vetor `produtos`. A coluna 0 guarda o total entrado e a coluna 1 o total saído. O estoque inicial de um produto é contado como entrada no momento do cadastro.

---

## d) Fontes de consulta

- Proposta do trabalho final: `Proposta_TF (2).pdf` (na pasta do projeto).
- **Vídeo:** *Java Full Course for free*, canal Bro Code (YouTube), com cerca de 12 horas de duração. Foi o guia principal da linguagem. Link: https://www.youtube.com/watch?v=xTtL8E4LzTQ
- **Resumo em português do vídeo:** feito com IA a partir da transcrição completa do curso, organizado em 71 capítulos. Está em `video-resumo/resumo_java_bro_code_completo_pt.pdf`. Ele serviu de material de estudo e de revisão, e o grupo conferiu os conceitos no próprio vídeo.
- **Documentação oficial da linguagem Java, Oracle:** https://docs.oracle.com/en/java/

---

## e) Uso de IA

Uso de IA: o grupo utilizou o Claude, da Anthropic, como ferramenta de apoio ao longo de todo o projeto. No código, ele foi usado para depurar erros, escrever e executar testes automatizados, identificar falhas de validação e sugerir correções, que o grupo analisou antes de aplicar. Na modelagem, ajudou a conferir os diagramas de classes e seus relacionamentos contra a proposta do trabalho. Nas demais etapas, auxiliou na escrita do README e na organização do repositório no GitHub, na criação do roteiro, das gravações e da edição do vídeo de demonstração, na atualização da proposta e na preparação do material de apresentação e de entrevista.

---

## f) Como compilar e executar

Requisito: **JDK 8 ou superior**. O código não usa coleções dinâmicas nem bibliotecas externas.

### Windows (Prompt de Comando ou PowerShell)

```bash
cd "E:\Programas Intelij\TF"
javac -encoding UTF-8 -d out codigo\*.java
java -cp out Main
```

### Linux ou macOS

```bash
cd caminho/do/projeto
javac -encoding UTF-8 -d out codigo/*.java
java -cp out Main
```

O parâmetro `-encoding UTF-8` evita problemas com os acentos nos textos.

### Pelo IntelliJ IDEA

Abra a pasta do projeto, marque `src` como *Sources Root* se ainda não estiver, e execute a classe `Main` pelo botão **Run**.

### Exemplo de uso

```text
=== EstoqueFácil ===
1 - Cadastrar fornecedor
...
Escolha uma opção: 1
Código: 1
Nome: Distribuidora Central
Telefone: (11) 3333-4444
E-mail: contato@central.com.br
Cidade: São Paulo
Fornecedor cadastrado com sucesso!

Escolha uma opção: 2
Código do produto: 100
Nome: Caneta azul
Categoria: Papelaria
Preço: 2,50
Quantidade inicial: 20
Estoque mínimo: 10
Código do fornecedor: 1
Produto cadastrado com sucesso!

Escolha uma opção: 6
Código do produto: 100
Quantidade: 15
Motivo: Venda balcão
Data e hora (ex: 11/11/2026 10:30): 11/11/2026 10:30
Saída registrada!

Escolha uma opção: 8
Quantidade-alvo por produto: 30
Caneta azul: estoque 5 (mínimo 10), sugestão de compra: 25
```

---

## g) Divisão de tarefas

| Integrante | Responsabilidades |
|------------|-------------------|
| João vitor martins | Desenvolvimento das classes `Main` e `SistemaEstoque`. |
| José Lucas | Desenvolvimento das classes `Produto`, `Fornecedor` e `Movimentacao`. |

João vitor martins desenvolveu as classes `Main.java` (menu e leitura da interação com o usuário) e `SistemaEstoque.java` (regras e estruturas de dados). José Lucas desenvolveu as demais classes: `Produto.java`, `Fornecedor.java` e `Movimentacao.java`. As correções de validação registradas em `mudancas/correcoes.diff` também foram feitas por João vitor martins.

---

## h) Dificuldades encontradas e como foram superadas

A primeira dificuldade apareceu na leitura da entrada. O menu usava `nextInt()` seguido de `nextLine()` para consumir a quebra de linha, mas as leituras seguintes ainda podiam pegar um resto de linha, e uma letra digitada onde se esperava um número derrubava o programa com exceção. A correção, registrada em `mudancas/correcoes.diff`, centralizou a leitura em `lerInt` e `lerDouble`: cada entrada lê uma linha inteira, tenta converter e, se falhar, pede de novo. Isso também resolveu o caso do preço digitado com vírgula, já que `lerDouble` troca a vírgula por ponto antes de converter.

A segunda dificuldade foi de conferência. Ao comparar o código com a proposta, percebemos que a primeira versão não aplicava todas as validações previstas. O cadastro de fornecedor só checava o nome, sem olhar código, telefone, cidade ou o `@` do e-mail. Os cadastros de produto não checavam o código. Movimentações não exigiam data nem motivo. A correção acrescentou essas regras em `SistemaEstoque.java`, e mensagens de erro mais específicas em `Main.java`, para que o usuário saiba o que corrigir.

A terceira foi a própria coerência entre a matriz e os vetores. Como os totais ficam em `totais[i]` e o produto fica em `produtos[i]`, a posição de cada produto precisa ser a mesma nos dois lugares. Isso exigiu cuidado ao buscar produtos e ao registrar movimentações.

---

## i) Lições aprendidas

Este trabalho foi a primeira vez que usamos classes e objetos para resolver um problema inteiro, e não só exercícios isolados. Aprendemos na prática que a classe `SistemaEstoque` precisa ser a única a mexer nos vetores. Quando a `Main` ou outra classe tentava alterar um produto diretamente, o estoque e a matriz de totais saíam de sincronia. Mover essa responsabilidade para dentro de `SistemaEstoque` deixou o código mais fácil de entender e de testar.

O maior desafio foi montar um projeto mais complexo do que os exercícios da disciplina. Com quatro classes se relacionando, a parte difícil não foi escrever cada método, e sim decidir quem guarda cada dado. Por exemplo, `Produto` guarda uma referência ao `Fornecedor`, mas o fornecedor existe por conta própria. Já os vetores pertencem ao `SistemaEstoque`. Desenhar o diagrama de classes antes de programar ajudou a perceber essas diferenças, e foi a parte que mais nos obrigou a pensar antes de digitar.

Também aprendemos a construir métodos mais complexos, como a reposição inteligente e o registro de saída. Eles precisavam verificar várias condições antes de alterar qualquer dado, e a regra que aprendemos foi validar tudo primeiro e só depois modificar o estado. Quando a primeira versão fazia a alteração antes de conferir, uma saída recusada já podia ter mexido no histórico.

A primeira versão, porém, mostrou um erro de processo. Ela parecia completa quando rodávamos os caminhos felizes, mas as validações só foram conferidas de fato quando comparamos o código, linha por linha, com a lista de regras da proposta. Para o próximo trabalho, a lição prática é escrever um teste para cada regra antes de codificar, e não só no fim. O arquivo `test/SistemaEstoqueTest.java` surgiu dessa necessidade.

Outra lição veio da leitura de entrada. O resto de linha deixado por `nextInt()` derrubava o programa de um jeito que parecia aleatório. Isso mostrou que, em programas de terminal, a entrada do usuário é a parte mais frágil, e que ela merece uma função própria desde o começo, e não repetida em cada operação.

Por fim, o escopo foi uma escolha. Incluímos a edição de produtos e de fornecedores, e deixamos de fora busca por nome e ordenação para entregar a parte central bem feita, em vez de tudo pela metade.
---

## Estrutura de pastas

```
TF/
├── README.md
├── src/
│   ├── Main.java
│   ├── SistemaEstoque.java
│   ├── Produto.java
│   ├── Fornecedor.java
│   └── Movimentacao.java
├── test/
│   └── SistemaEstoqueTest.java   (testes sem bibliotecas externas)
├── diagramas/        (diagrama de classes em .drawio, .svg e .png)
├── video-prints/     (prints de código usados neste README)
└── mudancas/         (correcoes.diff: alterações feitas após a primeira versão)
```

Para rodar os testes:

```bash
javac -encoding UTF-8 -d out codigo/*.java test/SistemaEstoqueTest.java
java -cp out SistemaEstoqueTest
```

Resultado da última execução: **27 testes passaram, 0 falharam**.
