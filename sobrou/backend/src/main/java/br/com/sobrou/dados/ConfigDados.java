package br.com.sobrou.dados;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ConfigDados {
    private final JdbcClient banco;

    public ConfigDados(JdbcClient banco) {
        this.banco = banco;
    }

    public Optional<String> ler(String chave) {
        return banco.sql("select valor from configuracao where chave = :chave")
                .param("chave", chave).query(String.class).optional();
    }

    public void gravar(String chave, String valor) {
        int alterados = banco.sql("update configuracao set valor = :valor where chave = :chave")
                .param("valor", valor).param("chave", chave).update();
        if (alterados == 0) {
            banco.sql("insert into configuracao (chave, valor) values (:chave, :valor)")
                    .param("chave", chave).param("valor", valor).update();
        }
    }

    /** Quanto a pessoa quer guardar por mês (fica fora do "pode gastar"). */
    public BigDecimal meta() {
        return ler("meta").map(BigDecimal::new).orElse(BigDecimal.ZERO);
    }

    public void apagarTudo() {
        for (String tabela : new String[] {"pagamento_fixa", "lancamento", "conta_fixa", "conta", "configuracao"}) {
            banco.sql("delete from " + tabela).update();
        }
        banco.sql("update categoria set limite_mensal = null").update();
    }
}
