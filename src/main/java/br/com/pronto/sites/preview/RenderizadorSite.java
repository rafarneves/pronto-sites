package br.com.pronto.sites.preview;

import br.com.pronto.sites.site.Site;
import org.springframework.stereotype.Component;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;
import java.util.Map;

/**
 * Renderiza o template do site para uma String de HTML já minificada.
 * Usado pela prévia agora e, depois, pela publicação estática (que grava o resultado em arquivo).
 */
@Component
public class RenderizadorSite {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final ITemplateEngine templateEngine;

    public RenderizadorSite(ITemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String renderizar(Site site, Map<String, Object> variaveis) {
        Context contexto = new Context(PT_BR);
        contexto.setVariable("site", site);
        contexto.setVariable("c", site.conteudo());
        contexto.setVariables(variaveis);

        String html = templateEngine.process(site.categoria().template(), contexto);
        return HtmlMinifier.minificar(html);
    }
}
