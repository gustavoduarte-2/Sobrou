package br.com.sobrou.dados;

import br.com.sobrou.modelo.Lancamento;
import br.com.sobrou.modelo.Tipo;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class LancamentoDados {
    private static final String SELECIONAR = """
            select l.id, l.tipo, l.descricao, l.valor, l.data, l.conta_id, c.nome as conta,
                   l.categoria_id, k.nome as categoria, k.icone, k.cor,
                   exists (select 1 from pagamento_fixa p where p.lancamento_id = l.id) as fixa
            from lancamento l
            join conta c on c.id = l.conta_id
            join categoria k on k.id = l.categoria_id
            """;

    private final JdbcClient banco;

    public LancamentoDados(JdbcClient banco) {
        this.banco = banco;
    }

    public List<Lancamento> entre(LocalDate inicio, LocalDate fim) {
        return banco.sql(SELECIONAR + " where l.data between :inicio and :fim order by l.data desc, l.id desc")
                .param("inicio", inicio).param("fim", fim)
                .query(LancamentoDados::ler)
                .list();
    }

    public Optional<Lancamento> buscar(long id) {
        return banco.sql(SELECIONAR + " where l.id = :id")
                .param("id", id)
                .query(LancamentoDados::ler)
                .optional();
    }

    /** Soma de tudo até uma data (entradas menos gastos). */
    public BigDecimal resultadoAte(LocalDate data) {
        return banco.sql("""
                select coalesce(sum(case when tipo = 'ENTRADA' then valor else -valor end), 0)
                from lancamento where data <= :data
                """)
                .param("data", data)
                .query(BigDecimal.class)
                .single();
    }

    public long criar(Tipo tipo, String descricao, BigDecimal valor, LocalDate data, long contaId, long categoriaId) {
        var chave = new GeneratedKeyHolder();
        banco.sql("""
                insert into lancamento (tipo, descricao, valor, data, conta_id, categoria_id)
                values (:tipo, :descricao, :valor, :data, :conta, :categoria)
                """)
                .param("tipo", tipo.name()).param("descricao", descricao).param("valor", valor)
                .param("data", data).param("conta", contaId).param("categoria", categoriaId)
                .update(chave, "id");
        return chave.getKey().longValue();
    }

    public boolean atualizar(long id, Tipo tipo, String descricao, BigDecimal valor, LocalDate data,
                             long contaId, long categoriaId) {
        return banco.sql("""
                update lancamento set tipo = :tipo, descricao = :descricao, valor = :valor, data = :data,
                       conta_id = :conta, categoria_id = :categoria
                where id = :id
                """)
                .param("tipo", tipo.name()).param("descricao", descricao).param("valor", valor)
                .param("data", data).param("conta", contaId).param("categoria", categoriaId).param("id", id)
                .update() == 1;
    }

    public boolean apagar(long id) {
        return banco.sql("delete from lancamento where id = :id").param("id", id).update() == 1;
    }

    private static Lancamento ler(ResultSet rs, int linha) throws SQLException {
        return new Lancamento(rs.getLong("id"), Tipo.valueOf(rs.getString("tipo")), rs.getString("descricao"),
                rs.getBigDecimal("valor"), rs.getObject("data", LocalDate.class),
                rs.getLong("conta_id"), rs.getString("conta"), rs.getLong("categoria_id"),
                rs.getString("categoria"), rs.getString("icone"), rs.getString("cor"), rs.getBoolean("fixa"));
    }
}
