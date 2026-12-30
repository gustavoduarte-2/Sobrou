package br.com.sobrou.servico;

/** Erro que a pessoa pode entender e corrigir. */
public class RegraException extends RuntimeException {
    public RegraException(String mensagem) {
        super(mensagem);
    }
}
