package br.com.pronto.sites.ia;

import br.com.pronto.sites.site.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * O que o bot do WhatsApp vai coletar do cliente.
 * Os campos de texto livre (descricao, diferenciais, precos...) vêm nas palavras do cliente,
 * inclusive a transcrição de áudios. Por isso têm limite de tamanho: texto grande custa token.
 */
public record BriefingSite(
        @NotNull Categoria categoria,
        @NotBlank @Size(max = 80) String nomeNegocio,
        @NotBlank @Size(max = 60) String cidade,
        @Size(max = 60) String bairro,
        @NotBlank
        @Pattern(regexp = "\\d{12,13}", message = "use só dígitos, com 55 + DDD + número")
        String whatsapp,
        @Size(max = 60) String instagram,
        @Size(max = 160) String endereco,
        @NotBlank @Size(max = 80) String horario,
        boolean atende24h,
        @NotBlank @Size(max = 1200) String descricao,      // o que o negócio faz
        @Size(max = 800) String diferenciais,              // por que escolher este negócio
        @Size(max = 800) String precos,                    // preços que o cliente informou
        @Size(max = 600) String planos,                    // pacotes/planos, se houver
        @Size(max = 300) String bairrosAtendidos,
        @Size(max = 40) String tom,                        // ex.: "simpático e direto"
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "use #RRGGBB") String corPrimaria,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "use #RRGGBB") String corSecundaria
) {}
