package br.com.pronto.sites.site;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

@Service
public class SiteService {

    private final SiteRepository repository;

    public SiteService(SiteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Site criar(SiteContent conteudo) {
        if (!conteudo.categoria().temTemplate()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ainda não existe template para a categoria " + conteudo.categoria());
        }
        String slug = gerarSlug(conteudo.negocio().nome());
        UUID id = repository.inserir(slug, conteudo);
        return buscar(id);
    }

    @Transactional(readOnly = true)
    public Site buscar(UUID id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Site não encontrado"));
    }

    /** "Gelo Ar Climatização" -> "gelo-ar-climatizacao-3f9a" */
    static String gerarSlug(String nome) {
        String semAcento = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String base = semAcento.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
        if (base.length() > 60) {
            base = base.substring(0, 60).replaceAll("-+$", "");
        }
        String sufixo = UUID.randomUUID().toString().substring(0, 4);
        return base + "-" + sufixo;
    }
}