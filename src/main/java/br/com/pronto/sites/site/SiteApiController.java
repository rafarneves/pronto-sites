package br.com.pronto.sites.site;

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
public class SiteApiController {

    private final SiteService service;
    private final String baseUrl;

    public SiteApiController(SiteService service, @Value("${app.base-url}") String baseUrl) {
        this.service = service;
        this.baseUrl = baseUrl;
    }

    @PostMapping
    public ResponseEntity<SiteCriadoResponse> criar(@Valid @RequestBody SiteContent conteudo) {
        Site site = service.criar(conteudo);
        String previewUrl = baseUrl + "/preview/" + site.id();
        return ResponseEntity
                .created(URI.create(previewUrl))
                .body(new SiteCriadoResponse(site.id(), site.slug(), previewUrl));
    }
}