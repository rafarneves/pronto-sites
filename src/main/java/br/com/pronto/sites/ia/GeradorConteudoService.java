package br.com.pronto.sites.ia;

import br.com.pronto.sites.site.Categoria;
import br.com.pronto.sites.site.SiteContent;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GeradorConteudoService {

    private static final Logger log = LoggerFactory.getLogger(GeradorConteudoService.class);

    private final ChatClient chat;
    private final JsonMapper json;
    private final Validator validator;
    private final ResourceLoader recursos;
    private final int maxTentativas;
    private final boolean simulado;

    public GeradorConteudoService(ChatClient.Builder chatBuilder,
                                  JsonMapper json,
                                  Validator validator,
                                  ResourceLoader recursos,
                                  @Value("${app.ia.max-tentativas:2}") int maxTentativas,
                                  @Value("${app.ia.simulado:false}") boolean simulado) {
        this.chat = chatBuilder.build();
        this.json = json;
        this.validator = validator;
        this.recursos = recursos;
        this.maxTentativas = maxTentativas;
        this.simulado = simulado;
    }

    public SiteContent gerar(BriefingSite briefing) {
        // Falha ANTES de gastar token: categoria sem template não adianta gerar.
        if (!briefing.categoria().temTemplate()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ainda não existe template para a categoria " + briefing.categoria());
        }

        String sistema = carregarPrompt(briefing.categoria());

        if (simulado) {
            return gerarSimulado(sistema, briefing);
        }
        String pedido = ConteudoIaTratador.montarPedido(briefing);

        String respostaAnterior = null;
        String problemas = null;

        for (int tentativa = 1; tentativa <= maxTentativas; tentativa++) {
            String usuario = (tentativa == 1)
                    ? pedido
                    : ConteudoIaTratador.montarPedidoCorrecao(pedido, respostaAnterior, problemas);

            respostaAnterior = chamarIa(sistema, usuario);

            try {
                SiteContent doModelo = json.readValue(
                        ConteudoIaTratador.extrairJson(respostaAnterior), SiteContent.class);
                SiteContent conteudo = ConteudoIaTratador.aplicarFatos(doModelo, briefing);

                Set<ConstraintViolation<SiteContent>> violacoes = validator.validate(conteudo);
                if (violacoes.isEmpty()) {
                    log.info("IA gerou o conteúdo de '{}' na tentativa {}",
                            briefing.nomeNegocio(), tentativa);
                    return conteudo;
                }
                problemas = descrever(violacoes);
            } catch (JacksonException e) {
                problemas = "O JSON é inválido ou não segue o formato: " + resumir(e.getMessage());
            }

            log.warn("Tentativa {}/{} fora do contrato para '{}': {}",
                    tentativa, maxTentativas, briefing.nomeNegocio(), problemas);
        }

        throw new GeracaoIaException(
                "A IA não devolveu um conteúdo válido após " + maxTentativas + " tentativas", null);
    }

    private String chamarIa(String sistema, String usuario) {
        try {
            // Mensagens montadas à mão, e não .system("...")/.user("..."): esses métodos tratam
            // as chaves { } como variáveis de template e quebrariam com JSON ou texto do cliente.
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage(sistema),
                    new UserMessage(usuario)));
            ChatResponse resposta = chat.prompt(prompt).call().chatResponse();
            registrarUso(resposta);
            String texto = resposta == null || resposta.getResult() == null
                    ? null
                    : resposta.getResult().getOutput().getText();
            return texto == null ? "" : texto;
        } catch (RuntimeException e) {
            log.error("Falha ao chamar a API da IA", e);
            throw new GeracaoIaException("Falha ao chamar a IA. Veja o log do servidor.", e);
        }
    }

    /**
     * Modo de testes: NÃO chama a IA (custo zero). Usa o JSON de exemplo do próprio prompt
     * e aplica os fatos do briefing por cima (nome, WhatsApp, cores...). Os textos ficam os do exemplo.
     */
    private SiteContent gerarSimulado(String sistema, BriefingSite briefing) {
        int inicio = sistema.indexOf("## Exemplo do formato");
        if (inicio < 0) {
            throw new IllegalStateException("O prompt não tem a seção '## Exemplo do formato'");
        }
        SiteContent exemplo = json.readValue(
                ConteudoIaTratador.extrairJson(sistema.substring(inicio)), SiteContent.class);
        SiteContent conteudo = ConteudoIaTratador.aplicarFatos(exemplo, briefing);

        Set<ConstraintViolation<SiteContent>> violacoes = validator.validate(conteudo);
        if (!violacoes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Modo simulado gerou conteúdo inválido:\n" + descrever(violacoes));
        }
        log.warn("MODO SIMULADO: conteúdo de '{}' gerado sem chamar a IA", briefing.nomeNegocio());
        return conteudo;
    }

    private String carregarPrompt(Categoria categoria) {
        String caminho = "classpath:prompts/" + categoria.name().toLowerCase(Locale.ROOT) + ".txt";
        Resource recurso = recursos.getResource(caminho);
        if (!recurso.exists()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não há prompt para a categoria " + categoria);
        }
        try {
            return recurso.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String descrever(Set<ConstraintViolation<SiteContent>> violacoes) {
        return violacoes.stream()
                .map(v -> "- " + v.getPropertyPath() + ": " + v.getMessage())
                .sorted()
                .limit(10)
                .collect(Collectors.joining("\n"));
    }

    private static String resumir(String texto) {
        if (texto == null) {
            return "(sem detalhes)";
        }
        String linha = texto.lines().findFirst().orElse(texto);
        return linha.length() > 300 ? linha.substring(0, 300) + "..." : linha;
    }

    private void registrarUso(ChatResponse resposta) {
        if (resposta == null) {
            return;
        }
        var uso = resposta.getMetadata().getUsage();
        log.info("IA: entrada={} tokens, saída={} tokens",
                uso.getPromptTokens(), uso.getCompletionTokens());
    }
}
