# Testes de produtos do ServeRest

Os testes de API usam Java 21, Rest Assured e TestNG. A classe `ProdutoApiTest` define **41 casos em 27 métodos** para as rotas de produtos, incluindo as variações dos DataProviders.

## Executar os testes

- Java 21 ou superior
- Maven

Os testes fazem requisições a `https://serverest.dev`.

Execute `mvn test` na raiz do projeto.

Os relatórios do Maven Surefire ficam em `target/surefire-reports/`.

## Cenários implementados

| Rota | Método TestNG | Cenário e resultado esperado no teste |
| --- | --- | --- |
| `GET /produtos` | `deveListarProdutosComSucesso` | Lista sem filtros. `200`, corpo JSON, `quantidade` de resultados maior ou igual a zero e `_id` diferente de `null` em cada item retornado. |
| `GET /produtos` | `retornarProdutoComParamsValidos` | Cinco casos com os filtros `_id`, `preco`, `nome`, `descricao` e `quantidade`. Valida `200` e que o campo `produtos` está presente e tem valor diferente de `null`. |
| `GET /produtos` | `deveLancarExceptionPrecoInvalido` | Filtro `preco=vindteedois`. `400` e `preco deve ser um número` no campo `preco`. |
| `GET /produtos` | `naoDeveCadastrarProdutoPrecoNegativo` | Filtro `preco=-22`. `400` e `preco deve ser um número positivo` no campo `preco`. |
| `GET /produtos` | `naoDeveBuscarProdutoPrecoInvalido` | Filtro `preco=22.5555`. `400` e `preco deve ser um inteiro` no campo `preco`. |
| `POST /produtos` | `deveCadastrarProdutoComSucesso` | Cadastra um produto válido como administrador. `201`, `_id` diferente de `null` e `Cadastro realizado com sucesso` em `message`. |
| `POST /produtos` | `naoDeveCadastrarProdutoComNomeDuplicado` | Cadastra um produto (`201`) e repete o mesmo corpo. `400` e `Já existe produto com esse nome` em `message`. |
| `POST /produtos` | `naoDeveCadastrarProdutoComValorInvalido` | Envia `preco` decimal. `400` e `preco deve ser um inteiro` no campo `preco`. |
| `POST /produtos` | `naoDeveCadastrarProdutoComNomeInvalido` | Envia `nome` numérico. `400` e `nome deve ser uma string` no campo `nome`. |
| `POST /produtos` | `naoDeveCadastrarProdutoComNomeVazio` | Envia `nome` somente com espaços. `400` e `nome não pode ficar em branco` no campo `nome`. |
| `POST /produtos` | `naoDeveCadastrarProdutoComCamposInvalidos` | Seis casos do DataProvider `camposObrigatoriosAusentes`. Espera `400` e a mensagem do campo informada nos dados do teste. |
| `GET /produtos/{_id}` | `deveBuscarProdutoPeloID` | Busca um produto cadastrado pelo ID. `200` com `_id`, `nome`, `preco`, `descricao` e `quantidade` correspondentes ao cadastro. |
| `GET /produtos/{_id}` | `naoDeveEncontrarProdutoIdInvalido` | Busca um ID inexistente com formato válido. `400` com `Produto não encontrado`. |
| `DELETE /produtos/{_id}` | `deveExcluirProdutoComSucesso` | Exclui um produto como administrador. `200` com `Registro excluído com sucesso`. |
| `DELETE /produtos/{_id}` | `deveInformarQueNenhumProdutoFoiExcluidoAoRepetirExclusao` | Exclui um produto e repete a operação com o mesmo ID. `200` com `Nenhum registro excluído` na segunda chamada. |
| `DELETE /produtos/{_id}` | `naoDeveExcluirProdutoComIdInvalido` | Tenta excluir com um ID fora do formato. `400`. |
| `DELETE /produtos/{_id}` | `naoDeveExcluirProdutoVinculadoACarrinho` | Tenta excluir um produto de um carrinho criado no teste. `400` com a mensagem de bloqueio e o ID do carrinho na lista `idCarrinhos`. |
| `DELETE /produtos/{_id}` | `naoDeveExcluirProdutoSemToken` | Tenta excluir sem `Authorization`. `401` e a mensagem de erro de token em `message`. |
| `DELETE /produtos/{_id}` | `naoDeveExcluirProdutoComUsuarioComum` | Tenta excluir com token válido de usuário comum. `403` com `Rota exclusiva para administradores`. |
| `PUT /produtos/{_id}` | `deveAtualizarProdutoComSucesso` | Altera os quatro campos de um produto existente como administrador. `200` com `Registro alterado com sucesso`. Um `GET` pelo mesmo ID confirma os dados atualizados. |
| `PUT /produtos/{_id}` | `deveCadastrarProdutoAoAtualizarComIdInexistente` | Envia um produto válido para um ID inexistente. `201` com `Cadastro realizado com sucesso` e um novo `_id`. Um `GET` pelo ID retornado confirma o cadastro. |
| `PUT /produtos/{_id}` | `naoDeveAtualizarProdutoComNomeDuplicado` | Tenta usar o nome de outro produto. `400` com `Já existe produto com esse nome`. Um `GET` confirma os dados originais. |
| `PUT /produtos/{_id}` | `naoDeveAtualizarProdutoComIdInvalido` | Envia dados válidos com um ID fora do formato. `400`. |
| `PUT /produtos/{_id}` | `naoDeveAtualizarProdutoComCamposNull` | Seis casos do mesmo DataProvider `camposObrigatoriosAusentes`, aplicados à atualização de um produto existente. Espera `400` e a mensagem do campo informada nos dados do teste. |
| `PUT /produtos/{_id}` | `naoDeveAtualizarProdutoComPrecoDecimal` | Envia `preco` decimal. `400` e `preco deve ser um inteiro` no campo `preco`. |
| `PUT /produtos/{_id}` | `naoDeveAtualizarProdutoSemToken` | Tenta atualizar sem `Authorization`. `401` e a mensagem de erro de token em `message`. |
| `PUT /produtos/{_id}` | `naoDeveAtualizarProdutoComoUsuarioComum` | Tenta atualizar com token válido de usuário comum. `403` com `Rota exclusiva para administradores`. |

## Dados de validação de POST e PUT

O DataProvider `camposObrigatoriosAusentes` fornece quatro casos que omitem individualmente `nome`, `preco`, `descricao` ou `quantidade`. Em cada um, o teste espera a mensagem `<campo> é obrigatório` no campo correspondente. `ProdutoRequest` usa `@JsonInclude(NON_NULL)`, então os valores `null` são omitidos do JSON. A entrada com `quantidade: -10` espera `400` e `quantidade deve ser maior ou igual a 0`. A última entrada envia `descricao: " "` e tem o resultado registrado abaixo. [DataProvider](src/test/java/db/cristian/serverest_test/factory/ProdutoFactory.java) · [Modelo da requisição](src/test/java/db/cristian/serverest_test/models/request/ProdutoRequest.java)

Os três testes de cadastro com JSON literal também enviam `quantidade` como texto (`"2"`) e validam o erro de `nome` ou `preco` indicado na tabela.

### Descrição com um único espaço

O cenário envia `new ProdutoRequest(nameValido, 50, " ", 10)` com um nome de teste válido. Os dois testes esperam `400` e `descricao não pode ficar em branco` no campo `descricao`.

| Rota | Resultado observado no ServeRest online |
| --- | --- |
| `POST /produtos` | `201`, com `Cadastro realizado com sucesso` e o `_id` do produto criado. |
| `PUT /produtos/{_id}` | `200`, com `Registro alterado com sucesso` para um produto existente. |

O Swagger define `descricao` como texto com `minLength: 1`. Um espaço conta como um caractere e satisfaz esse limite. [Esquema do ServeRest](https://serverest.dev/swagger.json?lang=pt-BR#:~:text=%22descricaoProduto1%22)

Na execução de 07/12/2026, 39 dos 41 casos de produtos passaram. As duas falhas ocorreram nessa entrada compartilhada, na comparação do status HTTP esperado com o retornado pela API.

## Preparação e limpeza dos dados

O `@BeforeSuite` cadastra um administrador temporário via `POST /usuarios` e faz `POST /login` para montar o cabeçalho `Authorization`. O `@AfterSuite` tenta remover esse administrador via `DELETE /usuarios/{_id}`. [Configuração da suíte](src/test/java/db/cristian/serverest_test/config/BaseApiTestSetup.java)
