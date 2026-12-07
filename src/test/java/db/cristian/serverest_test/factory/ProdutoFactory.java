package db.cristian.serverest_test.factory;

import db.cristian.serverest_test.models.request.ProdutoRequest;
import org.testng.annotations.DataProvider;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProdutoFactory {

    @DataProvider(name = "camposObrigatoriosAusentes")
    public Object[][] camposObrigatoriosAusentes(){
        var nameValido = "P_qa_db_" + LocalDateTime.now();

        return new Object[][] {
                {new ProdutoRequest(null, 50, "Descricao", 10),
                 "nome", "nome é obrigatório"},
                {new ProdutoRequest(nameValido, null, "Descricao", 10),
                 "preco", "preco é obrigatório"},
                {new ProdutoRequest(nameValido, 50, null, 10),
                 "descricao", "descricao é obrigatório"},
                {new ProdutoRequest(nameValido, 50, "Descricao", null),
                 "quantidade","quantidade é obrigatório"},
                {new ProdutoRequest(nameValido, 50, "Descricao", -10),
                 "quantidade","quantidade deve ser maior ou igual a 0"},
                {new ProdutoRequest(nameValido, 50, " ", 10),
                 "descricao","descricao não pode ficar em branco"},
        };
    }

    @DataProvider(name = "validProductRequest")
    public Object[][] validProductRequest(){
        return new Object[][] {{produtoValido()}};
    }

    public static ProdutoRequest produtoValido() {
        return new ProdutoRequest("P_qa_db_" + UUID.randomUUID(),
                                  99,
                                  "Produto_test",
                                  50);
    }
}
