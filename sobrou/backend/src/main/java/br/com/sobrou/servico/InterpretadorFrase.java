package br.com.sobrou.servico;

import br.com.sobrou.modelo.Categoria;
import br.com.sobrou.modelo.Conta;
import br.com.sobrou.modelo.Tipo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Transforma "gastei 25,90 no mercado ontem" em um lançamento.
 * Só usa regras (sem inteligência artificial): o resultado é sempre o mesmo
 * e a pessoa confere antes de salvar.
 */
public final class InterpretadorFrase {

    public record Rascunho(Tipo tipo, String descricao, BigDecimal valor, LocalDate data,
                           Long contaId, Long categoriaId, List<String> avisos) {}

    private static final Set<String> VERBOS_ENTRADA = Set.of("recebi", "ganhei", "entrou", "caiu", "vendi");
    private static final Set<String> VERBOS_GASTO = Set.of("gastei", "paguei", "comprei", "torrei", "gasto");
    private static final Set<String> SOBRAS = Set.of("no", "na", "nos", "nas", "de", "do", "da", "com", "em",
            "o", "a", "os", "as", "um", "uma", "pra", "para", "por", "pelo", "pela", "reais", "real", "conto",
            "contos", "r$", "e", "foi");

    private static final Pattern VALOR = Pattern.compile("(r\\$)?(\\d{1,3}(?:\\.\\d{3})+|\\d+)(?:[.,](\\d{1,2}))?");
    private static final Pattern DATA = Pattern.compile("(\\d{1,2})/(\\d{1,2})(?:/(\\d{4}))?");

    private InterpretadorFrase() {}

    public static Rascunho interpretar(String frase, LocalDate hoje, List<Categoria> categorias, List<Conta> contas) {
        String[] palavras = frase.strip().split("\\s+");
        String[] simples = new String[palavras.length];
        for (int i = 0; i < palavras.length; i++) {
            simples[i] = simplificar(palavras[i]);
        }
        boolean[] usada = new boolean[palavras.length];
        List<String> avisos = new ArrayList<>();

        Tipo tipo = null;
        for (int i = 0; i < simples.length; i++) {
            if (VERBOS_ENTRADA.contains(simples[i])) {
                tipo = Tipo.ENTRADA;
                usada[i] = true;
            } else if (VERBOS_GASTO.contains(simples[i])) {
                tipo = Tipo.GASTO;
                usada[i] = true;
            }
        }

        LocalDate data = lerData(simples, usada, hoje, avisos);
        BigDecimal valor = lerValor(simples, usada);
        if (valor == null) {
            avisos.add("Não achei o valor. Escreva, por exemplo, 25,90.");
        }

        Long contaId = null;
        for (Conta conta : contas) {
            int posicao = posicao(simples, usada, simplificar(conta.nome()));
            if (posicao >= 0) {
                contaId = conta.id();
                int tamanho = simplificar(conta.nome()).split(" ").length;
                for (int i = posicao; i < posicao + tamanho; i++) {
                    usada[i] = true;
                }
                if (posicao > 0 && SOBRAS.contains(simples[posicao - 1])) {
                    usada[posicao - 1] = true;
                }
                break;
            }
        }
        if (contaId == null && !contas.isEmpty()) {
            contaId = contas.get(0).id();
        }

        Categoria categoria = acharCategoria(categorias, simples, tipo);
        if (tipo == null) {
            tipo = categoria != null ? categoria.tipo() : Tipo.GASTO;
        }
        if (categoria == null) {
            Tipo tipoFinal = tipo;
            categoria = categorias.stream()
                    .filter(c -> c.tipo() == tipoFinal && c.nome().startsWith("Outr"))
                    .findFirst().orElse(null);
            avisos.add("Não reconheci a categoria. Escolha antes de salvar.");
        }

        String descricao = montarDescricao(palavras, simples, usada);
        if (descricao.isEmpty() && categoria != null) {
            descricao = categoria.nome();
        }
        if (descricao.length() > 80) {
            descricao = descricao.substring(0, 80);
        }
        return new Rascunho(tipo, descricao, valor, data, contaId,
                categoria == null ? null : categoria.id(), avisos);
    }

    private static LocalDate lerData(String[] simples, boolean[] usada, LocalDate hoje, List<String> avisos) {
        for (int i = 0; i < simples.length; i++) {
            switch (simples[i]) {
                case "hoje" -> { usada[i] = true; return hoje; }
                case "ontem" -> { usada[i] = true; return hoje.minusDays(1); }
                case "anteontem" -> { usada[i] = true; return hoje.minusDays(2); }
                default -> { }
            }
            try {
                if (simples[i].equals("dia") && i + 1 < simples.length && simples[i + 1].matches("\\d{1,2}")) {
                    int dia = Integer.parseInt(simples[i + 1]);
                    usada[i] = usada[i + 1] = true;
                    // "dia 25" quando hoje é dia 10 quer dizer 25 do mês passado
                    YearMonth mes = dia > hoje.getDayOfMonth() ? YearMonth.from(hoje).minusMonths(1) : YearMonth.from(hoje);
                    return mes.atDay(dia);
                }
                Matcher m = DATA.matcher(simples[i]);
                if (m.matches()) {
                    usada[i] = true;
                    int ano = m.group(3) == null ? hoje.getYear() : Integer.parseInt(m.group(3));
                    LocalDate data = LocalDate.of(ano, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
                    if (m.group(3) == null && data.isAfter(hoje)) {
                        data = data.minusYears(1);
                    }
                    return data;
                }
            } catch (DateTimeException e) {
                avisos.add("A data não existe. Usei a de hoje.");
                return hoje;
            }
        }
        return hoje;
    }

    /** Se houver mais de um número ("2 pizzas 60 reais"), prefere o que parece dinheiro. */
    private static BigDecimal lerValor(String[] simples, boolean[] usada) {
        BigDecimal escolhido = null;
        int melhorNota = -1;
        int posicao = -1;
        boolean milDepois = false;
        for (int i = 0; i < simples.length; i++) {
            if (usada[i]) {
                continue;
            }
            Matcher m = VALOR.matcher(simples[i]);
            if (!m.matches()) {
                continue;
            }
            BigDecimal numero = new BigDecimal(m.group(2).replace(".", "") + "." + (m.group(3) == null ? "0" : m.group(3)));
            boolean mil = i + 1 < simples.length && simples[i + 1].equals("mil");
            if (mil) {
                numero = numero.multiply(BigDecimal.valueOf(1000));
            }
            int depois = i + (mil ? 2 : 1);
            int nota = 0;
            if (m.group(1) != null || (i > 0 && simples[i - 1].equals("r$"))) {
                nota = 3;
            } else if (depois < simples.length && simples[depois].matches("reais|real|contos?")) {
                nota = 3;
            } else if (m.group(3) != null) {
                nota = 2;
            } else if (mil) {
                nota = 1;
            }
            if (nota >= melhorNota) {
                melhorNota = nota;
                escolhido = numero;
                posicao = i;
                milDepois = mil;
            }
        }
        if (escolhido == null || escolhido.signum() <= 0) {
            return null;
        }
        usada[posicao] = true;
        if (milDepois) {
            usada[posicao + 1] = true;
        }
        return escolhido.setScale(2, RoundingMode.HALF_UP);
    }

    private static Categoria acharCategoria(List<Categoria> categorias, String[] simples, Tipo tipo) {
        for (Categoria categoria : categorias) {
            if (tipo != null && categoria.tipo() != tipo) {
                continue;
            }
            for (String chave : categoria.palavras().split(",")) {
                String alvo = simplificar(chave);
                for (String palavra : simples) {
                    if (!alvo.isEmpty() && (palavra.equals(alvo) || palavra.equals(alvo + "s"))) {
                        return categoria;
                    }
                }
            }
        }
        return null;
    }

    private static int posicao(String[] simples, boolean[] usada, String nome) {
        String[] partes = nome.split(" ");
        for (int i = 0; i + partes.length <= simples.length; i++) {
            boolean igual = true;
            for (int j = 0; j < partes.length; j++) {
                igual &= !usada[i + j] && simples[i + j].equals(partes[j]);
            }
            if (igual) {
                return i;
            }
        }
        return -1;
    }

    private static String montarDescricao(String[] palavras, String[] simples, boolean[] usada) {
        List<Integer> sobrando = new ArrayList<>();
        for (int i = 0; i < palavras.length; i++) {
            if (!usada[i]) {
                sobrando.add(i);
            }
        }
        while (!sobrando.isEmpty() && SOBRAS.contains(simples[sobrando.get(0)])) {
            sobrando.remove(0);
        }
        while (!sobrando.isEmpty() && SOBRAS.contains(simples[sobrando.get(sobrando.size() - 1)])) {
            sobrando.remove(sobrando.size() - 1);
        }
        StringBuilder texto = new StringBuilder();
        for (int i : sobrando) {
            texto.append(texto.isEmpty() ? "" : " ").append(palavras[i]);
        }
        String descricao = texto.toString().replaceAll("[.,;!?]+$", "");
        return descricao.isEmpty() ? "" : descricao.substring(0, 1).toUpperCase(Locale.ROOT) + descricao.substring(1);
    }

    /** Minúsculas, sem acento e sem pontuação no fim. */
    static String simplificar(String texto) {
        String semAcento = Normalizer.normalize(texto.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("[.,;:!?]+$", "");
    }
}
