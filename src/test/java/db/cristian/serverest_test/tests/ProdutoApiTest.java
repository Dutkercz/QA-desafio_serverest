package db.cristian.serverest_test.tests;

import db.cristian.serverest_test.config.BaseApiTestSetup;
import db.cristian.serverest_test.factory.ProdutoFactory;
import db.cristian.serverest_test.factory.UsuarioFactory;
import db.cristian.serverest_test.models.request.LoginRequest;
import db.cristian.serverest_test.models.request.ProdutoRequest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.*;

public class ProdutoApiTest extends BaseApiTestSetup {

    @Test
    public void deveListarProdutosComSucesso(){
        given()
                .spec(publicSpec)
        .when()
                .get("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("quantidade", greaterThanOrEqualTo(0))
                .body("produtos._id", everyItem(notNullValue()));
    }

    @DataProvider(name = "validParams")
    public Object[][] validParams (){
        var produto = new ProdutoRequest("P_qa_db_" + UUID.randomUUID(),
                                         99,
                                         "Produto_test",
                                         50);
        String id = cadastrarProduto(produto);
        return new Object[][] {
            {"_id", id},
            {"preco", produto.preco()},
            {"nome", produto.nome()},
            {"descricao", produto.descricao()},
            {"quantidade", produto.quantidade()}
        };
    }

    @Test(description = "Deve lançar exceção quando for passado um valor inválido no query param 'preco' ",
    dataProvider = "validParams")
    public void retornarProdutoComParamsValidos(String param, Object valor){

        given()
            .spec(publicSpec)
            .queryParam(param, valor)
        .when()
            .get("/produtos")
        .then()
            .log().ifValidationFails()
            .statusCode(200)
            .log().all()
            .body("produtos", is(notNullValue()));
    }

    @Test(description = "Deve lançar exceção quando for passado um valor inválido no query param 'preco' ")
    public void deveLancarExceptionPrecoInvalido(){
        given()
                .spec(publicSpec)
                .queryParam("preco", "vindteedois")
        .when()
                .get("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .log().all()
                .body("preco", equalTo("preco deve ser um número"));
    }

    @Test(description = "Deve lançar exceção quando for passado um valor negativo no query param 'preco' ")
    public void naoDeveCadastrarProdutoPrecoNegativo(){
        given()
                .spec(publicSpec)
                .queryParam("preco", -22)
        .when()
                .get("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .log().all()
                .body("preco", equalTo("preco deve ser um número positivo"));
    }

    @Test(description = "Deve lançar exceção quando for passado um valor com casas decimais no query param 'preco' ")
    public void naoDeveCadastrarProdutoPreco(){
        given()
                .spec(publicSpec)
                .queryParam("preco", 22.5555)
        .when()
                .get("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .log().all()
                .body("preco", equalTo("preco deve ser um inteiro"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveCadastrarProdutoComSucesso(ProdutoRequest produtoRequest){
        //resrerva o ID do produto salvo com sucesso
        given()
                .spec(authSpec)
                .body(produtoRequest)
        .when()
                .post("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("_id", is(notNullValue()))
                .body("message", is("Cadastro realizado com sucesso"));
    }

    @Test(description = "Deve lançar exception de produto com nome já cadastrado",
            dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveCadastrarProdutoComNomeDuplicado(ProdutoRequest produtoRequest){
        //cadastro de um item com nome Xxx..
        given()
                .spec(authSpec)
                .body(produtoRequest)
        .when()
                .post("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(201);

        //tentantdo cadastrar novamente com o mesmo nome Xxx..
        given()
                .spec(authSpec)
                .body(produtoRequest)
        .when()
                .post("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("message", is("Já existe produto com esse nome"));
    }

    @Test(description = "Deve lançar exception de produto com preco invalido")
    public void naoDeveCadastrarProdutoComValorInvalido(){
        given()
            .spec(authSpec)
            .body("""
                {
                  "nome":"Produto_qa_04/12/26:10:22:33",
                  "descricao":"Produto_qa_04/12/26:10:22:33",
                  "quantidade":"2",
                  "preco": 22.55555555
                }
                """)
        .when()
            .post("/produtos")
        .then()
            .log().ifValidationFails()
            .statusCode(400)
            .body("preco", is("preco deve ser um inteiro"));;
    }

    @Test
    public void naoDeveCadastrarProdutoComNomeInvalido(){
        given()
                .spec(authSpec)
                .body("""
                    {
                      "nome": 22,
                      "descricao":"Produto_qa_04/12/26:10:24:33",
                      "quantidade":"2",
                      "preco": 22
                    }
                    """)
                .when()
                .post("/produtos")
                .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("nome", is("nome deve ser uma string"));;
    }


    @Test(description = "Deve lançar exception de produto com nome vazio")
    public void naoDeveCadastrarProdutoComNomeVazio(){
        given()
                .spec(authSpec)
                .body("""
                    {
                      "nome": "     ",
                      "descricao":"Produto_qa_04/12/26:10:24:33",
                      "quantidade":"2",
                      "preco": 22
                    }
                    """)
                .when()
                .post("/produtos")
                .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("nome", is("nome não pode ficar em branco"));;
    }

    @Test(dataProvider = "camposObrigatoriosAusentes", dataProviderClass = ProdutoFactory.class,
        description = "Testa todos os campos de POST para produtos, enviando um NULL e esperando um status code 400")
    public void naoDeveCadastrarProdutoComCamposNull(ProdutoRequest payload, String campoComErro, String expectedMessage){
        given()
                .spec(authSpec)
                .body(payload)
        .when()
                .post("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body(campoComErro, is(expectedMessage));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass =  ProdutoFactory.class)
    public void deveBuscarProdutoPeloID(ProdutoRequest request){
        String id = given()
                .spec(authSpec)
                .body(request)
        .when()
               .post("/produtos")
        .then()
                .log().ifValidationFails()
                .extract()
                .path("_id");

        given()
                .spec(authSpec)
                .pathParam("_id", id)
        .when()
                .get("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("_id", is(id))
                .body("nome", is(request.nome()))
                .body("preco", is(request.preco()))
                .body("descricao", is(request.descricao()))
                .body("quantidade", is(request.quantidade()));
    }

    @Test
    public void naoDeveEncontrarProdutoIdInvalido(){
        String idInvalido = "15ab3c3d4fr61y23";

        given()
                .spec(authSpec)
                .pathParam("_id", idInvalido)
        .when()
                .get("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("message",is("Produto não encontrado"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveExcluirProdutoComSucesso(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        given()
                .spec(authSpec)
                .pathParam("_id", id)
        .when()
                .delete("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveInformarQueNenhumProdutoFoiExcluidoAoRepetirExclusao(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        given()
                .spec(authSpec)
                .pathParam("_id", id)
                .when()
                .delete("/produtos/{_id}")
                .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));

        //repetindo a exclusão do mesmo produto
        given()
                .spec(authSpec)
                .pathParam("_id", id)
                .when()
                .delete("/produtos/{_id}")
                .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("message", is("Nenhum registro excluído"));
    }

    @Test()
    public void naoDeveExcluirProdutoComIdInvalido() {
        given()
                .spec(authSpec)
                .pathParam("_id", "idInvalido") // não tem size = 16
        .when()
                .delete("/produtos/{_id}")
        .then()
                .log().all()
                .statusCode(400);
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveExcluirProdutoVinculadoACarrinho(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        //criando um carrinho com o item cadastrado
        String carrinhoId = given()
                .spec(authSpec)
                .body(Map.of("produtos", List.of(Map.of("idProduto", id, "quantidade", 1))))
        .when()
                .post("/carrinhos")
        .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("_id", is(notNullValue()))
                .extract().path("_id");

        //tenta excluir o produto
        given()
                .spec(authSpec)
                .pathParam("_id", id)
        .when()
                .delete("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("message", is("Não é permitido excluir produto que faz parte de carrinho"))
                .body("idCarrinhos", hasItem(carrinhoId));

        //exluir o carrinho
        given()
            .spec(authSpec)
        .when()
            .delete("/carrinhos/cancelar-compra")
        .then()
            .log().ifValidationFails()
            .statusCode(200)
            .body("message", is(
                    "Registro excluído com sucesso. Estoque dos produtos reabastecido"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveExcluirProdutoSemToken(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        given().spec(publicSpec)
               .pathParam("_id", id)
        .when()
               .delete("/produtos/{_id}")
        .then()
               .log().ifValidationFails()
               .statusCode(401)
               .body("message",
                  is("Token de acesso ausente, inválido, expirado ou usuário do token não existe mais"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveExcluirProdutoComUsuarioComum(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        var usuarioComum = UsuarioFactory.usuarioComum();
        cadastrarUsuario(usuarioComum);

        String token = autenticarUsuario(new LoginRequest(usuarioComum.email(), usuarioComum.password()));

        given()
                .spec(publicSpec)
                .header("Authorization", token)
                .pathParam("_id", id)
        .when()
                .delete("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(403)
                .body("message", is("Rota exclusiva para administradores"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveAtualizarProdutoComSucesso(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);
        var produtoAtualizado = new ProdutoRequest(produto.nome() + "_atualizado",
                                                   120, "Descrição atualizada",
                                                   75);

        given()
                .spec(authSpec)
                .pathParam("_id", id)
                .body(produtoAtualizado)
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("message", is("Registro alterado com sucesso"));

        validarProdutoPeloId(id, produtoAtualizado);
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveCadastrarProdutoAoAtualizarComIdInexistente(ProdutoRequest produto) {
        String idInexistente = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        String idCadastrado = given()
                .spec(authSpec)
                .pathParam("_id", idInexistente)
                .body(produto)
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("message", is("Cadastro realizado com sucesso"))
                .body("_id", allOf(matchesPattern("[a-zA-Z0-9]{16}"), not(is(idInexistente))))
                .extract().path("_id");

        validarProdutoPeloId(idCadastrado, produto);
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveAtualizarProdutoComNomeDuplicado(ProdutoRequest produto) {
        cadastrarProduto(produto); //cadastra um produto de NOME Xyz
        var produtoOriginal = new ProdutoRequest(produto.nome() + "_original",
                                                 120,
                                                 "Descrição original", 75);
        String id = cadastrarProduto(produtoOriginal);

        given()
                .spec(authSpec)
                .pathParam("_id", id)
                .body(produto) //tenta atualizar o produto original, como o NOME do produto Xyz
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("message", is("Já existe produto com esse nome"));

        validarProdutoPeloId(id, produtoOriginal);
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveAtualizarProdutoComIdInvalido(ProdutoRequest produto) {
        given()
                .spec(authSpec)
                .pathParam("_id", "idInvalido")
                .body(produto)
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(400);
    }

    @Test(dataProvider = "camposObrigatoriosAusentes", dataProviderClass = ProdutoFactory.class)
    public void naoDeveAtualizarProdutoComCamposNull(ProdutoRequest payload, String campoComErro, String expectedMessage) {
        String id = cadastrarProduto(ProdutoFactory.produtoValido());

        given()
                .spec(authSpec)
                .pathParam("_id", id)
                .body(payload)
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body(campoComErro, is(expectedMessage));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveAtualizarProdutoComPrecoDecimal(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        given()
                .spec(authSpec)
                .pathParam("_id", id)
                .body(Map.of("nome", produto.nome(), "preco", 22.55,
                        "descricao", produto.descricao(), "quantidade", produto.quantidade()))
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("preco", is("preco deve ser um inteiro"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveAtualizarProdutoSemToken(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);

        given()
                .spec(publicSpec)
                .pathParam("_id", id)
                .body(produto)
        .when()
                .put("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(401)
                .body("message",
                        is("Token de acesso ausente, inválido, expirado ou usuário do token não existe mais"));
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void naoDeveAtualizarProdutoComoUsuarioComum(ProdutoRequest produto) {
        String id = cadastrarProduto(produto);
        var usuarioComum = UsuarioFactory.usuarioComum();
        String usuarioId = cadastrarUsuario(usuarioComum);

        try {
            String token = autenticarUsuario(new LoginRequest(usuarioComum.email(), usuarioComum.password()));

            given()
                    .spec(publicSpec)
                    .header("Authorization", token)
                    .pathParam("_id", id)
                    .body(produto)
            .when()
                    .put("/produtos/{_id}")
            .then()
                    .log().ifValidationFails()
                    .statusCode(403)
                    .body("message", is("Rota exclusiva para administradores"));
        } finally {
            excluirUsuario(usuarioId);
        }
    }

    private void validarProdutoPeloId(String id, ProdutoRequest produto) {
        given()
                .spec(publicSpec)
                .pathParam("_id", id)
        .when()
                .get("/produtos/{_id}")
        .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("_id", is(id))
                .body("nome", is(produto.nome()))
                .body("preco", is(produto.preco()))
                .body("descricao", is(produto.descricao()))
                .body("quantidade", is(produto.quantidade()));
    }

    private String cadastrarProduto(ProdutoRequest produto) {
        return given()
                .spec(authSpec)
                .body(produto)
            .when()
                .post("/produtos")
            .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("_id", is(notNullValue()))
                .extract().path("_id");
    }
}
