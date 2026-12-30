package br.com.sobrou.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Como o app roda sem login, outro site aberto no navegador poderia tentar
 * enviar um formulário para o localhost. Toda alteração exige o cabeçalho
 * X-Sobrou, que um site de fora não consegue mandar (o navegador barra).
 */
@Component
public class ProtecaoFiltro extends OncePerRequestFilter {
    private static final Set<String> LEITURA = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        if (!LEITURA.contains(pedido.getMethod()) && pedido.getHeader("X-Sobrou") == null) {
            resposta.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        cadeia.doFilter(pedido, resposta);
    }
}
