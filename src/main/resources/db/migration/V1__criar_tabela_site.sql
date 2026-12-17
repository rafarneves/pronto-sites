CREATE TABLE site (
  id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
  slug          VARCHAR(80)  NOT NULL UNIQUE,
  categoria     VARCHAR(20)  NOT NULL,
  status        VARCHAR(20)  NOT NULL,
  conteudo      JSONB        NOT NULL,
  criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
  atualizado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_site_status ON site (status);