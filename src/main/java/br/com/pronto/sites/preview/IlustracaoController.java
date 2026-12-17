package br.com.pronto.sites.preview;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Entrega as ilustrações SVG do template já com as cores do cliente.
 * Ex.: /ilustracoes/servicos/care/hero.svg?p=%230EA5E9&s=%23FACC15
 * troca o azul original (#0392fa) pela primária e o amarelo (#ffe614) pela secundária.
 */
@RestController
public class IlustracaoController {

    private static final String AZUL_ORIGINAL = "#0392fa";
    private static final String AMARELO_ORIGINAL = "#ffe614";
    private static final Pattern PASTA = Pattern.compile("[a-z0-9-]+");
    private static final Pattern ARQUIVO = Pattern.compile("[a-z0-9-]+\\.svg");
    private static final Pattern COR = Pattern.compile("#[0-9A-Fa-f]{6}");

    // guarda o SVG original em memória depois da primeira leitura
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    @GetMapping(value = "/ilustracoes/{categoria}/{variante}/{arquivo}", produces = "image/svg+xml")
    public ResponseEntity<String> ilustracao(@PathVariable String categoria,
                                             @PathVariable String variante,
                                             @PathVariable String arquivo,
                                             @RequestParam(defaultValue = AZUL_ORIGINAL) String p,
                                             @RequestParam(defaultValue = AMARELO_ORIGINAL) String s) {
        // validação rígida: impede ler arquivos fora da pasta e injetar conteúdo no SVG
        if (!PASTA.matcher(categoria).matches() || !PASTA.matcher(variante).matches()
                || !ARQUIVO.matcher(arquivo).matches()
                || !COR.matcher(p).matches() || !COR.matcher(s).matches()) {
            return ResponseEntity.badRequest().build();
        }

        String caminho = "static/sites/" + categoria + "/" + variante + "/img/" + arquivo;
        String original = cache.computeIfAbsent(caminho, IlustracaoController::ler);
        if (original == null) {
            return ResponseEntity.notFound().build();
        }

        String svg = original
                .replaceAll("(?i)" + AZUL_ORIGINAL, p)
                .replaceAll("(?i)" + AMARELO_ORIGINAL, s);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)))
                .body(svg);
    }

    private static String ler(String caminho) {
        ClassPathResource recurso = new ClassPathResource(caminho);
        if (!recurso.exists()) {
            return null;   // computeIfAbsent não guarda null: 404
        }
        try (InputStream in = recurso.getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
