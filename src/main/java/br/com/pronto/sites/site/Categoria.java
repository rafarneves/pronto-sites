package br.com.pronto.sites.site;

public enum Categoria {

    // template Thymeleaf                pasta dos arquivos (static/sites/... e /ilustracoes/...)
    SERVICOS("sites/servicos/care/index", "servicos/care"),
    SAUDE(null, null),
    TURISMO(null, null);

    private final String template;
    private final String pasta;

    Categoria(String template, String pasta) {
        this.template = template;
        this.pasta = pasta;
    }

    public String template() {
        return template;
    }

    public String pasta() {
        return pasta;
    }

    public boolean temTemplate() {
        return template != null;
    }
}