package br.com.pronto.sites.ia;

import br.com.pronto.sites.site.Site;
import br.com.pronto.sites.site.SiteContent;
import br.com.pronto.sites.site.SiteCriadoResponse;
import br.com.pronto.sites.site.SiteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/sites")
public class GerarSiteController {

    private final GeradorConteudoService gerador;
    private final SiteService siteService;
    private final String baseUrl;

    public GerarSiteController(GeradorConteudoService gerador,
                               SiteService siteService,
                               @Value("${app.base-url}") String baseUrl) {
        this.gerador = gerador;
        this.siteService = siteService;
        this.baseUrl = baseUrl;
    }

    /** Briefing -> IA escreve o conteúdo -> salva como prévia -> devolve o link. */
    @PostMapping("/gerar")
    public ResponseEntity<SiteCriadoResponse> gerar(@Valid @RequestBody BriefingSite briefing) {
        SiteContent conteudo = gerador.gerar(briefing);
        Site site = siteService.criar(conteudo);

        String previewUrl = baseUrl + "/preview/" + site.id();
        return ResponseEntity
                .created(URI.create(previewUrl))
                .body(new SiteCriadoResponse(site.id(), site.slug(), previewUrl));
    }
}
