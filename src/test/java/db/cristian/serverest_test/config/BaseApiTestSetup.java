package db.cristian.serverest_test.config;

import db.cristian.serverest_test.factory.UsuarioFactory;
import db.cristian.serverest_test.models.request.LoginRequest;
import db.cristian.serverest_test.models.request.UsuarioRequest;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public abstract class BaseApiTestSetup {

    protected static RequestSpecification authSpec;
    protected static RequestSpecification publicSpec;

    private String userId;

    @BeforeSuite
    public void setup() {
        RestAssured.baseURI = "https://serverest.dev";

        //informar que vai enviar e receber JSON, usada quando não precisa de token
        publicSpec = new RequestSpecBuilder().setContentType(ContentType.JSON).setAccept(ContentType.JSON).build();

        var usuario = UsuarioFactory.usuarioAdmin();

        //cadastra usuario com os parametros acima, guarda o ID pra excluir depois dos testes rodarem
        this.userId = cadastrarUsuario(usuario);

        // realiza login e guarda o token
        String token = autenticarUsuario(new LoginRequest(usuario.email(), usuario.password()));

        //usa quando precisa de authentication
        authSpec = new RequestSpecBuilder().addRequestSpecification(publicSpec)
                                           .addHeader("Authorization", token)
                                           .build();
    }

    @AfterSuite
    public void afterClass() {
        if (this.userId != null) {
            excluirUsuario(this.userId);
        }
    }

    protected String cadastrarUsuario(UsuarioRequest usuario) {
        return given().spec(publicSpec)
                .body(usuario)
            .when()
                .post("/usuarios")
            .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("_id", is(notNullValue()))
                .extract().path("_id");
    }

    protected String autenticarUsuario(LoginRequest login) {
        return given().spec(publicSpec)
                .body(login)
            .when()
                  .post("/login")
            .then()
                .log().all()
                .statusCode(200)
                .body("authorization", not(blankOrNullString()))
                .extract().path("authorization");
    }

    protected void excluirUsuario(String id) {
        given()
                .pathParam("_id", id)
        .when()
                .delete("/usuarios/{_id}")
        .then().log().ifValidationFails()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));
    }
}
