package db.cristian.serverest_test.factory;

import db.cristian.serverest_test.models.request.UsuarioRequest;

import java.util.UUID;

public class UsuarioFactory {

    public static UsuarioRequest usuarioAdmin() {
        String emailUnico = "dev_qa." + UUID.randomUUID() + "@qa.db.com.br";
        String senha = "teste";
        return new UsuarioRequest("DEV_QA", emailUnico, senha, "true");
    }

    public static UsuarioRequest usuarioComum() {
        String email = "dev_qa." + UUID.randomUUID() + "@qa.db.com.br";
        String senha = "teste";
        return new UsuarioRequest("DEV_QA", email, senha, "false");
    }


}
