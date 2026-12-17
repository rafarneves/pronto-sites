package br.com.pronto.sites.site;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Site(
        UUID id,
        String slug,
        Categoria categoria,
        SiteStatus status,
        SiteContent conteudo,
        OffsetDateTime criadoEm
) {}