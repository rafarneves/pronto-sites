package br.com.pronto.sites.ia;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** A IA falhou ou devolveu algo fora do contrato mesmo após as tentativas. Vira HTTP 502. */
public class GeracaoIaException extends ResponseStatusException {

    public GeracaoIaException(String mensagem, Throwable causa) {
        super(HttpStatus.BAD_GATEWAY, mensagem, causa);
    }
}
