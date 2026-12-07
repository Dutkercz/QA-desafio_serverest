package db.cristian.serverest_test.tests;

import db.cristian.serverest_test.config.BaseApiTestSetup;
import db.cristian.serverest_test.factory.ProdutoFactory;
import db.cristian.serverest_test.factory.UsuarioFactory;
import db.cristian.serverest_test.models.request.LoginRequest;
import db.cristian.serverest_test.models.request.ProdutoRequest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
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
    }

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveExcluirProdutoComSucesso(ProdutoRequest produto) {
        String id = cadastrarProdutoParaExclusao(produto);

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
        String id = cadastrarProdutoParaExclusao(produto);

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
        String id = cadastrarProdutoParaExclusao(produto);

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
        String id = cadastrarProdutoParaExclusao(produto);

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
    public void naoDeveExcluirProdutoComoUsuarioComum(ProdutoRequest produto) {
        String id = cadastrarProdutoParaExclusao(produto);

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

    private String cadastrarProdutoParaExclusao(ProdutoRequest produto) {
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
