package db.cristian.serverest_test.tests;

import db.cristian.serverest_test.config.BaseApiTestSetup;
import db.cristian.serverest_test.factory.ProdutoFactory;
import db.cristian.serverest_test.models.request.ProdutoRequest;
import io.restassured.http.ContentType;
import org.springframework.context.annotation.Description;
import org.testng.annotations.Test;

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

    @Test
    @Description("Deve lançar exceção quando for passado um valor inválido no query param 'preco' ")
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

    @Test
    @Description("Deve lançar exceção quando for passado um valor negativo no query param 'preco' ")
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

    @Test(dataProvider = "validProductRequest", dataProviderClass = ProdutoFactory.class)
    public void deveCadastrarProdutoComSucesso(ProdutoRequest produtoRequest){
        given()
                .spec(authSpec)
                .body(produtoRequest)
        .when()
                .post("/produtos")
        .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("_id", is(notNullValue()))
                .body("message", is("Cadastro realizado com sucesso"))
                .extract().path("_id");
    }

    @Test(dataProvider = "camposObrigatoriosAusentes", dataProviderClass = ProdutoFactory.class)
    @Description("Testa todos os campos de POST para produtos, enviando um NULL e esperando um status code 400")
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

}
