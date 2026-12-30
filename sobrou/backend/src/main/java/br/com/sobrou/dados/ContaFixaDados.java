package br.com.sobrou.dados;

import br.com.sobrou.modelo.ContaFixa;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ContaFixaDados {
    private final JdbcClient banco;

    public ContaFixaDados(JdbcClient banco) {
        this.banco = banco;
    }

    public List<ContaFixa> doMes(YearMonth mes) {
        return banco.sql("""
                select f.id, f.nome, f.valor, f.dia_vencimento, f.conta_id, f.categoria_id, k.icone, k.cor,
                       p.lancamento_id is not null as paga
                from conta_fixa f
                join categoria k on k.id = f.categoria_id
                left join pagamento_fixa p on p.conta_fixa_id = f.id and p.mes = :mes
                order by f.dia_vencimento, f.id
                """)
                .param("mes", mes.toString())
                .query((rs, i) -> {
                    int dia = rs.getInt("dia_vencimento");
                    // dia 31 em um mês de 30 dias vence no último dia
                    var vencimento = mes.atDay(Math.min(dia, mes.lengthOfMonth()));
                    return new ContaFixa(rs.getLong("id"), rs.getString("nome"), rs.getBigDecimal("valor"), dia,
                            rs.getLong("conta_id"), rs.getLong("categoria_id"), rs.getString("icone"),
                            rs.getString("cor"), vencimento, rs.getBoolean("paga"));
                })
                .list();
    }

    public void criar(String nome, BigDecimal valor, int dia, long contaId, long categoriaId) {
        banco.sql("""
                insert into conta_fixa (nome, valor, dia_vencimento, conta_id, categoria_id)
                values (:nome, :valor, :dia, :conta, :categoria)
                """)
                .param("nome", nome).param("valor", valor).param("dia", dia)
                .param("conta", contaId).param("categoria", categoriaId)
                .update();
    }

    public void registrarPagamento(long contaFixaId, YearMonth mes, long lancamentoId) {
        banco.sql("insert into pagamento_fixa (conta_fixa_id, mes, lancamento_id) values (:fixa, :mes, :lancamento)")
                .param("fixa", contaFixaId).param("mes", mes.toString()).param("lancamento", lancamentoId)
                .update();
    }

    public boolean apagar(long id) {
        return banco.sql("delete from conta_fixa where id = :id").param("id", id).update() == 1;
    }
}
