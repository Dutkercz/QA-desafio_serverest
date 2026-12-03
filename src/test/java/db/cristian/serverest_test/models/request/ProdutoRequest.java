package db.cristian.serverest_test.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;

//Não envia, no JSON, campos que estiverem NULL
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProdutoRequest(
        String nome,
        Integer preco,
        String descricao,
        Integer quantidade) {
}
