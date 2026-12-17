package br.com.pronto.sites.preview;

import br.com.pronto.sites.site.Site;
import br.com.pronto.sites.site.SiteContent;
import br.com.pronto.sites.site.SiteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

@RestController
public class PreviewController {

    private static final MediaType HTML_UTF8 = MediaType.parseMediaType("text/html;charset=UTF-8");
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    private final SiteService service;
    private final RenderizadorSite renderizador;
    private final String whatsappPronto;
    private final int diasValidade;

    public PreviewController(SiteService service,
                             RenderizadorSite renderizador,
                             @Value("${app.whatsapp}") String whatsappPronto,
                             @Value("${app.previa.dias-validade:7}") int diasValidade) {
        this.service = service;
        this.renderizador = renderizador;
        this.whatsappPronto = whatsappPronto;
        this.diasValidade = diasValidade;
    }

    @GetMapping("/preview/{id}")
    public ResponseEntity<String> preview(@PathVariable UUID id) {
        Site site = service.buscar(id);

        OffsetDateTime expira = site.criadoEm().plusDays(diasValidade);
        if (OffsetDateTime.now().isAfter(expira)) {
            throw new ResponseStatusException(HttpStatus.GONE, "Esta prévia expirou");
        }

        SiteContent.Tema tema = site.conteudo().tema();
        String pasta = site.categoria().pasta();          // "servicos/care"

        Map<String, Object> variaveis = Map.of(
                "previa", true,
                "assets", "/sites/" + pasta + "/",
                "img", "/ilustracoes/" + pasta + "/",
                "imgQuery", "?p=" + enc(tema.corPrimaria()) + "&s=" + enc(tema.corSecundaria()),
                "expiraEm", expira.atZoneSameInstant(FUSO).format(DIA_MES),
                "aprovarLink", whatsappPronto("Olá! Aprovei a prévia do meu site (" + site.slug() + ")."),
                "ajusteLink", whatsappPronto("Olá! Quero ajustar a prévia do meu site (" + site.slug() + "): ")
        );

        String html = renderizador.renderizar(site, variaveis);

        return ResponseEntity.ok()
                .contentType(HTML_UTF8)
                .header("X-Robots-Tag", "noindex, nofollow")   // buscadores não indexam a prévia
                .cacheControl(CacheControl.noStore())          // navegador não guarda cópia
                .body(html);
    }

    private String whatsappPronto(String texto) {
        return "https://wa.me/" + whatsappPronto + "?text=" + enc(texto).replace("+", "%20");
    }

    private static String enc(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
