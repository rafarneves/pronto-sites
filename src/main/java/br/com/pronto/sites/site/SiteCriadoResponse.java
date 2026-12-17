package br.com.pronto.sites.site;

import java.util.UUID;

public record SiteCriadoResponse(UUID id, String slug, String previewUrl) {}