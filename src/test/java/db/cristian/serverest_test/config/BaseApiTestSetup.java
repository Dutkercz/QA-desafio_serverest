package db.cristian.serverest_test.config;

import db.cristian.serverest_test.models.request.LoginRequest;
import db.cristian.serverest_test.models.request.UsuarioRequest;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

public abstract class BaseApiTestSetup {

    protected static RequestSpecification authSpec;
    protected static RequestSpecification publicSpec;

    private String userId;

    @BeforeSuite
    public void setup() {
        RestAssured.baseURI = "https://serverest.dev";

        //informar que vai enviar e receber JSON, usada quando não precisa de token
        publicSpec = new RequestSpecBuilder().setContentType(ContentType.JSON).setAccept(ContentType.JSON).build();

        String emailUnico = "dev_qa." + UUID.randomUUID() + "@qa.db.com.br";
        String senha = "teste";
        var usuario = new UsuarioRequest("DEV_QA", emailUnico, senha, "true");

        //cadastra usuario com os parametros acima, guarda o ID pra excluir depois dos testes rodarem
        this.userId = given()
                            .spec(publicSpec)
                            .body(usuario)
                        .when()
                            .post("/usuarios")
                        .then()
                            .log().ifValidationFails()
                            .statusCode(201).extract().path("_id");

        // realiza login e guarda o token
        var login = new LoginRequest(emailUnico, senha);
        String token = given()
                            .spec(publicSpec)
                            .body(login)
                        .when()
                            .post("/login")
                        .then().statusCode(200).extract().path("authorization");

        //usa quando precisa de authentication
        authSpec = new RequestSpecBuilder().addRequestSpecification(publicSpec)
                                           .addHeader("Authorization", token)
                                           .build();
    }

    //limpa o usuario que cadastrei, eu acho.
    @AfterSuite
    public void afterClass(){
        given()
                .pathParams("_id", this.userId)
                .when()
                .delete("/usuarios/{_id}")
                .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));
    }
}
