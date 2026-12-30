package br.com.sobrou.dados;

import br.com.sobrou.modelo.Conta;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ContaDados {
    private final JdbcClient banco;

    public ContaDados(JdbcClient banco) {
        this.banco = banco;
    }

    /** O saldo não fica gravado: é calculado somando os lançamentos. */
    public List<Conta> listar() {
        return banco.sql("""
                select c.id, c.nome, c.saldo_inicial,
                       c.saldo_inicial + coalesce(sum(case when l.tipo = 'ENTRADA' then l.valor else -l.valor end), 0) as saldo
                from conta c
                left join lancamento l on l.conta_id = c.id
                group by c.id, c.nome, c.saldo_inicial
                order by c.id
                """)
                .query((rs, i) -> new Conta(rs.getLong("id"), rs.getString("nome"),
                        rs.getBigDecimal("saldo_inicial"), rs.getBigDecimal("saldo")))
                .list();
    }

    public long criar(String nome, BigDecimal saldoInicial) {
        var chave = new GeneratedKeyHolder();
        banco.sql("insert into conta (nome, saldo_inicial) values (:nome, :saldo)")
                .param("nome", nome).param("saldo", saldoInicial)
                .update(chave, "id");
        return chave.getKey().longValue();
    }

    public boolean atualizar(long id, String nome, BigDecimal saldoInicial) {
        return banco.sql("update conta set nome = :nome, saldo_inicial = :saldo where id = :id")
                .param("nome", nome).param("saldo", saldoInicial).param("id", id)
                .update() == 1;
    }
}
