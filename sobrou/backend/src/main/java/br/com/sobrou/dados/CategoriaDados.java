package br.com.sobrou.dados;

import br.com.sobrou.modelo.Categoria;
import br.com.sobrou.modelo.Tipo;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class CategoriaDados {
    private final JdbcClient banco;

    public CategoriaDados(JdbcClient banco) {
        this.banco = banco;
    }

    public List<Categoria> listar() {
        return banco.sql("select * from categoria order by id")
                .query((rs, i) -> new Categoria(rs.getLong("id"), rs.getString("nome"),
                        Tipo.valueOf(rs.getString("tipo")), rs.getString("icone"), rs.getString("cor"),
                        rs.getString("palavras"), rs.getBigDecimal("limite_mensal")))
                .list();
    }

    public Optional<Categoria> buscar(long id) {
        return listar().stream().filter(c -> c.id() == id).findFirst();
    }

    public boolean definirLimite(long id, BigDecimal limite) {
        return banco.sql("update categoria set limite_mensal = :limite where id = :id and tipo = 'GASTO'")
                .param("limite", limite, java.sql.Types.NUMERIC).param("id", id)
                .update() == 1;
    }
}
