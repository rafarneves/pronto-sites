package br.com.pronto.sites.site;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public record SiteContent(
        @NotNull Categoria categoria,
        @NotNull @Valid Negocio negocio,
        @NotNull @Valid Hero hero,
        @NotEmpty @Size(max = 8) List<@Valid Servico> servicos,
        @Size(max = 4) List<@Valid Diferencial> diferenciais,
        @Size(max = 20) List<@NotBlank String> bairrosAtendidos,
        @Size(max = 600) String sobre,
        @Size(max = 8) List<@Valid Pergunta> faq,
        @Size(max = 3) List<@Valid Plano> planos,           // opcional
        @Size(max = 4) List<@Valid Numero> numeros,          // opcional, só dados reais
        @Size(max = 6) List<@Valid Depoimento> depoimentos,  // opcional, só dados reais
        @NotNull @Valid Tema tema
) {

    // Listas nulas viram vazias: o template só testa se está vazia.
    public SiteContent {
        diferenciais = diferenciais == null ? List.of() : diferenciais;
        bairrosAtendidos = bairrosAtendidos == null ? List.of() : bairrosAtendidos;
        faq = faq == null ? List.of() : faq;
        planos = planos == null ? List.of() : planos;
        numeros = numeros == null ? List.of() : numeros;
        depoimentos = depoimentos == null ? List.of() : depoimentos;
    }

    public record Negocio(
            @NotBlank @Size(max = 80) String nome,
            @NotBlank @Size(max = 60) String cidade,
            @Size(max = 60) String bairro,
            @NotBlank
            @Pattern(regexp = "\\d{12,13}", message = "use só dígitos, com 55 + DDD + número")
            String whatsapp,
            @Size(max = 60) String instagram,
            @Size(max = 160) String endereco,
            @NotBlank @Size(max = 80) String horario,
            boolean atende24h
    ) {
        public String whatsappLink() {
            return whatsappLink("Olá! Vim pelo site da " + nome + " e gostaria de um orçamento.");
        }

        public String whatsappLink(String texto) {
            String textoCodificado = URLEncoder.encode(texto, StandardCharsets.UTF_8).replace("+", "%20");
            return "https://wa.me/" + whatsapp + "?text=" + textoCodificado;
        }

        /** "5584999999999" -> "(84) 99999-9999" */
        public String telefoneFormatado() {
            String n = whatsapp.startsWith("55") ? whatsapp.substring(2) : whatsapp;
            if (n.length() == 11) {
                return "(" + n.substring(0, 2) + ") " + n.substring(2, 7) + "-" + n.substring(7);
            }
            if (n.length() == 10) {
                return "(" + n.substring(0, 2) + ") " + n.substring(2, 6) + "-" + n.substring(6);
            }
            return whatsapp;
        }

        public String telefoneLink() {
            return "tel:+" + whatsapp;
        }

        /** "Lagoa Nova · Natal", ou só "Natal" se não houver bairro */
        public String localizacao() {
            return (bairro == null || bairro.isBlank()) ? cidade : bairro + " · " + cidade;
        }
    }

    public record Hero(
            @NotBlank @Size(max = 90) String titulo,
            @NotBlank @Size(max = 220) String subtitulo,
            @NotBlank @Size(max = 40) String cta
    ) {}

    public record Servico(
            @NotBlank @Size(max = 60) String nome,
            @NotBlank @Size(max = 220) String descricao,
            @Size(max = 20) String precoAPartirDe        // opcional, ex.: "R$ 80"
    ) {}

    public enum Icone {
        CASA, CALENDARIO, ESCUDO, EQUIPE, RELOGIO, FERRAMENTA, ESTRELA, PRECO;

        /** id do ícone no template: CASA -> "casa" (usado em #i-casa) */
        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public record Diferencial(
            @NotBlank @Size(max = 60) String titulo,
            @NotBlank @Size(max = 220) String descricao,
            Icone icone
    ) {
        public Diferencial {
            icone = icone == null ? Icone.ESTRELA : icone;
        }
    }

    public record Pergunta(
            @NotBlank @Size(max = 120) String pergunta,
            @NotBlank @Size(max = 400) String resposta
    ) {}

    public record Plano(
            @NotBlank @Size(max = 30) String nome,
            @NotBlank @Size(max = 15) String preco,          // ex.: "R$ 149"
            @Size(max = 30) String periodicidade,            // ex.: "/visita"
            @Size(max = 160) String descricao,
            @Size(max = 6) List<@NotBlank String> itens,
            boolean destaque
    ) {
        public Plano {
            itens = itens == null ? List.of() : itens;
        }
    }

    public record Numero(
            @NotBlank @Size(max = 10) String valor,          // ex.: "500+"
            @NotBlank @Size(max = 30) String rotulo          // ex.: "Clientes atendidos"
    ) {}

    public record Depoimento(
            @NotBlank @Size(max = 40) String nome,
            @NotBlank @Size(max = 400) String texto,
            @Min(1) @Max(5) int nota
    ) {}

    public record Tema(
            // primária: faixas, títulos e ícones | secundária: botões e destaques (use uma cor clara e viva)
            @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "cor no formato #RRGGBB")
            String corPrimaria,
            @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "cor no formato #RRGGBB")
            String corSecundaria
    ) {}
}