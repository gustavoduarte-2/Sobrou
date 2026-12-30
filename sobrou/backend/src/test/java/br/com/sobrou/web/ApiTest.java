package br.com.sobrou.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = {"sobrou.hoje=2027-01-12", "sobrou.demo=false"})
@AutoConfigureMockMvc
class ApiTest {

    @Autowired
    private MockMvc api;

    @BeforeEach
    void limpar() throws Exception {
        api.perform(delete("/api/dados").header("X-Sobrou", "1")).andExpect(status().isNoContent());
    }

    private ResultActions enviar(String url, String json) throws Exception {
        return api.perform(post(url).header("X-Sobrou", "1").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long contaId() throws Exception {
        String json = api.perform(get("/api/contas")).andReturn().getResponse().getContentAsString();
        return Long.parseLong(json.replaceFirst(".*?\"id\":(\\d+).*", "$1"));
    }

    private String lancamento(String tipo, String valor, String data, int categoria) throws Exception {
        return """
                {"tipo":"%s","descricao":"Teste","valor":%s,"data":"%s","contaId":%d,"categoriaId":%d}
                """.formatted(tipo, valor, data, contaId(), categoria);
    }

    @Test
    void lancarMudaOSaldoEACotaDoDia() throws Exception {
        enviar("/api/lancamentos", lancamento("ENTRADA", "600", "2027-01-05", 11)).andExpect(status().isCreated());
        enviar("/api/lancamentos", lancamento("GASTO", "20", "2027-01-12", 1)).andExpect(status().isCreated());

        api.perform(get("/api/resumo"))
                .andExpect(jsonPath("$.saldo").value(580.00))
                .andExpect(jsonPath("$.folga.diasRestantes").value(20))
                .andExpect(jsonPath("$.folga.cotaDoDia").value(30.00))
                .andExpect(jsonPath("$.folga.restaHoje").value(10.00));
    }

    @Test
    void contaFixaSaiDoLivreESoPodeSerPagaUmaVez() throws Exception {
        enviar("/api/lancamentos", lancamento("ENTRADA", "600", "2027-01-05", 11));
        enviar("/api/fixas", """
                {"nome":"Internet","valor":100,"diaVencimento":15,"contaId":%d,"categoriaId":5}
                """.formatted(contaId())).andExpect(status().isCreated());
        api.perform(get("/api/resumo")).andExpect(jsonPath("$.folga.livre").value(500.00));

        String fixas = api.perform(get("/api/fixas")).andReturn().getResponse().getContentAsString();
        String url = "/api/fixas/" + fixas.replaceFirst(".*?\"id\":(\\d+).*", "$1") + "/pagar";
        enviar(url, "").andExpect(status().isNoContent());
        enviar(url, "").andExpect(status().isBadRequest());

        api.perform(get("/api/resumo"))
                .andExpect(jsonPath("$.saldo").value(500.00))
                .andExpect(jsonPath("$.folga.livre").value(500.00))
                .andExpect(jsonPath("$.folga.gastoHoje").value(0));
    }

    @Test
    void recusaDadosErrados() throws Exception {
        enviar("/api/lancamentos", lancamento("GASTO", "-5", "2027-01-12", 1)).andExpect(status().isBadRequest());
        enviar("/api/lancamentos", lancamento("GASTO", "5", "2027-01-13", 1))
                .andExpect(jsonPath("$.erro").value("A data não pode ser no futuro."));
        enviar("/api/lancamentos", lancamento("GASTO", "5", "2027-01-12", 11)).andExpect(status().isBadRequest());
    }

    @Test
    void alteracaoSemOCabecalhoERecusada() throws Exception {
        api.perform(delete("/api/dados")).andExpect(status().isForbidden());
    }

    @Test
    void csvNaoViraFormula() throws Exception {
        enviar("/api/lancamentos", lancamento("GASTO", "5", "2027-01-12", 1).replace("Teste", "=1+1"));
        api.perform(get("/api/lancamentos.csv"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"'=1+1\"")));
    }
}
