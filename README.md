<div align="center">

# Pronto Sites

**Sites profissionais para pequenos negócios, gerados a partir de uma conversa no WhatsApp.**

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4.2](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-templates-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Status](https://img.shields.io/badge/status-em_desenvolvimento-orange?style=flat-square)

</div>

---

## Sobre

O **Pronto Sites** transforma os dados de um negócio local (nome, serviços, cidade, WhatsApp, horários) em um site pronto, moderno e feito para celular.

A ideia central: **a IA escreve o conteúdo, os templates cuidam do visual.** O conteúdo é sempre um JSON validado (`SiteContent`), que é "derramado" em templates Thymeleaf desenhados à mão. Assim o layout nunca quebra, o resultado não tem cara de site genérico gerado por IA e o custo por site é de centavos.

### Fluxo do produto

```
Cliente chama no WhatsApp
        │
        ▼
Bot coleta os dados (texto e áudio)
        │
        ▼
IA escreve o conteúdo  ──►  JSON (SiteContent)  ──►  validação
        │
        ▼
Template Thymeleaf  ──►  prévia com link temporário
        │
        ▼
Cliente aprova  ──►  pagamento via Pix  ──►  site publicado (HTML, CSS e JS estáticos)
```

## Status

| Etapa | Situação |
|---|---|
| Base Spring Boot, banco e migrações | Pronto |
| Contrato de conteúdo (`SiteContent`) com validação | Pronto |
| Template de **Serviços** (Care): prévia, ilustrações recoloridas, minificação | Pronto |
| Prévia com expiração, `noindex` e proteção contra cópia casual | Pronto |
| Geração de conteúdo com IA (Spring AI + Claude) | Pronto |
| Imagens enviadas pelo cliente | Planejado |
| Publicação estática | Planejado |
| Bot do WhatsApp e pagamento via Pix | Planejado |
| Painel administrativo (Angular) | Planejado |

## Stack

- **Backend:** Java 21, Spring Boot 4.2, Spring MVC, Thymeleaf
- **Dados:** PostgreSQL 17, Flyway, `JdbcClient`, conteúdo guardado em `jsonb`
- **IA:** Spring AI 2.1 com Claude (Anthropic), saída em JSON validada e com nova tentativa automática
- **Validação:** Jakarta Validation
- **Assets:** CSS e JS minificados com esbuild
- **Infra de desenvolvimento:** Docker Compose (o Spring Boot sobe o Postgres sozinho)

## Pré-requisitos

- JDK 21
- Docker (Docker Desktop no Windows)
- Node.js, apenas para minificar CSS e JS dos templates
- Uma chave da API da Anthropic, para a geração com IA

## Como rodar

```bash
# 1. Dependências dos assets (só na primeira vez)
npm install

# 2. Subir a aplicação (o Postgres sobe junto, via Docker Compose)
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

A aplicação fica em `http://localhost:8080`. O banco roda na porta **5433** do seu computador, para não conflitar com um Postgres local.

Pelo IntelliJ, basta executar a classe `ProntoSitesApplication`.

### CSS e JS dos templates

O template carrega as versões `.min` dos arquivos. Depois de editar um `style.css` ou `main.js`, gere-as de novo:

```bash
npm run minify   # gera uma vez
npm run watch    # recompila sozinho a cada salvamento
```

O HTML é minificado automaticamente a cada prévia.

## Configuração

Em `src/main/resources/application.yaml`:

| Propriedade | Para que serve |
|---|---|
| `app.base-url` | Endereço usado para montar o link da prévia |
| `app.whatsapp` | Número que recebe os botões "Aprovar" e "Pedir ajuste" da prévia |
| `app.previa.dias-validade` | Quantos dias a prévia fica no ar antes de responder `410 Gone` |
| `app.ia.max-tentativas` | Quantas vezes pedir à IA um conteúdo válido antes de desistir |
| `spring.ai.anthropic.chat.model` | Modelo da Claude usado para escrever o conteúdo |

A chave da Anthropic é lida da variável de ambiente `ANTHROPIC_API_KEY`. Nunca coloque a chave no código ou no Git.

## API

| Método | Rota | O que faz |
|---|---|---|
| `POST` | `/api/sites` | Cria um site a partir de um `SiteContent` em JSON e devolve o `previewUrl` |
| `POST` | `/api/sites/gerar` | Recebe um briefing do negócio, a IA escreve o conteúdo e devolve o `previewUrl` |
| `GET` | `/preview/{id}` | Renderiza a prévia do site |
| `GET` | `/ilustracoes/{categoria}/{variante}/{arquivo}` | Serve uma ilustração recolorida com as cores do cliente |

Exemplo, usando o conteúdo de exemplo do repositório:

```bash
curl -X POST http://localhost:8080/api/sites \
  -H "Content-Type: application/json" \
  -d @exemplos/servicos-gelo-ar.json
```

A resposta traz o `id`, o `slug` e o `previewUrl`. Abra o link no navegador para ver o site.

Para gerar o conteúdo com IA a partir de um briefing:

```bash
curl -X POST http://localhost:8080/api/sites/gerar \
  -H "Content-Type: application/json" \
  -d @exemplos/briefing-casa-nova.json
```

## Estrutura do projeto

```
src/main/java/br/com/pronto/sites/
├── site/        Domínio: SiteContent, Categoria, repositório JDBC, service e API
├── ia/          Briefing, prompt e geração do conteúdo com a Claude
├── erro/        Respostas de erro padronizadas, com os campos inválidos
└── preview/     Renderização da prévia, minificação de HTML e ilustrações

src/main/resources/
├── db/migration/                  Migrações do Flyway
├── prompts/                       Prompt do sistema de cada categoria (servicos.txt)
├── templates/
│   ├── fragments/previa.html      Faixa flutuante da prévia
│   └── sites/servicos/care/       Template Thymeleaf da categoria Serviços
└── static/sites/servicos/care/    CSS, JS e ilustrações do template

exemplos/                          JSONs de exemplo para testar a API
```

O projeto usa organização por funcionalidade (*package-by-feature*).

## Como funcionam os templates

Cada categoria de negócio tem a sua pasta de template. O arquivo `Categoria.java` liga a categoria ao template e à pasta de assets. As ilustrações são SVGs com duas cores variáveis, que o servidor troca pelas cores escolhidas para cada cliente, então o mesmo template gera sites com identidades diferentes.

Os templates são HTML válido mesmo sem o Spring: dá para abrir o `index.html` direto no navegador para desenhar e ajustar o visual.

## Roadmap

1. Imagens enviadas pelo cliente (logo e fotos), redimensionadas e convertidas
2. Publicação estática dos sites aprovados
3. Bot do WhatsApp e cobrança via Pix
4. Novas categorias de template (saúde, turismo e outras) e variações visuais
5. Painel administrativo em Angular

## Licenças

As ilustrações do template de Serviços vêm do [unDraw](https://undraw.co/) e seguem a licença descrita em `src/main/resources/static/sites/servicos/care/img/LICENSE-undraw.txt`.
