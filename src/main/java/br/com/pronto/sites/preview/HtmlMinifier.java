package br.com.pronto.sites.preview;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minificador de HTML simples e seguro:
 * remove comentários e junta espaços em branco repetidos,
 * sem mexer no conteúdo de <script>, <pre> e <textarea>.
 */
public final class HtmlMinifier {

    // blocos cujo conteúdo não pode ser alterado (ou só levemente, no caso do <style>)
    private static final Pattern BLOCOS = Pattern.compile("(?is)<(script|style|pre|textarea)\\b.*?</\\1\\s*>");
    private static final Pattern COMENTARIOS = Pattern.compile("(?s)<!--(?!\\[if).*?-->");
    private static final Pattern COMENTARIOS_CSS = Pattern.compile("(?s)/\\*.*?\\*/");
    private static final Pattern ESPACOS = Pattern.compile("\\s+");

    private HtmlMinifier() {
    }

    public static String minificar(String html) {
        StringBuilder saida = new StringBuilder(html.length());
        Matcher bloco = BLOCOS.matcher(html);
        int fimAnterior = 0;
        while (bloco.find()) {
            saida.append(compactar(html.substring(fimAnterior, bloco.start())));
            saida.append(compactarBloco(bloco.group(), bloco.group(1)));
            fimAnterior = bloco.end();
        }
        saida.append(compactar(html.substring(fimAnterior)));
        return saida.toString().trim();
    }

    private static String compactar(String trecho) {
        String semComentarios = COMENTARIOS.matcher(trecho).replaceAll("");
        return ESPACOS.matcher(semComentarios).replaceAll(" ");
    }

    private static String compactarBloco(String bloco, String tag) {
        if (tag.equalsIgnoreCase("style")) {
            // CSS não tem comentário de linha, então dá para juntar tudo com segurança
            String semComentarios = COMENTARIOS_CSS.matcher(bloco).replaceAll("");
            return ESPACOS.matcher(semComentarios).replaceAll(" ");
        }
        // <script>, <pre> e <textarea> ficam intactos (um "//" no JS quebraria se a linha fosse juntada)
        return bloco;
    }
}
