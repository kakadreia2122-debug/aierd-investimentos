MERGE INTO categorias (slug, name, description) KEY(slug) VALUES
  ('investimentos-premium', 'Investimentos Premium', 'Selecao de produtos premium para crescimento.'),
  ('protecao-patrimonial', 'Protecao Patrimonial', 'Solucoes para proteger seu patrimonio.'),
  ('consultoria-estrategica', 'Consultoria Estrategica', 'Apoio especializado para decisoes financeiras.'),
  ('produtos-digitais', 'Produtos Digitais', 'Ferramentas digitais para alta performance.');

MERGE INTO produtos (slug, name, description, price, image_url, categoria_id, active, created_at) KEY(slug) VALUES
  ('carteira-alpha', 'Carteira Alpha', 'Portfolio exclusivo com foco em renda variavel e diversificacao inteligente.', 1290.00, '/img/product-2.svg', (SELECT id FROM categorias WHERE slug='investimentos-premium'), true, CURRENT_TIMESTAMP()),
  ('seguro-prime', 'Seguro Prime', 'Cobertura premium para proteger seu legado financeiro com flexibilidade.', 890.00, '/img/product-3.svg', (SELECT id FROM categorias WHERE slug='protecao-patrimonial'), true, CURRENT_TIMESTAMP()),
  ('consultoria-pro', 'Consultoria Pro', 'Sessoes estrategicas com especialistas em investimentos e expansao.', 1750.00, '/img/product-4.svg', (SELECT id FROM categorias WHERE slug='consultoria-estrategica'), true, CURRENT_TIMESTAMP()),
  ('plano-growth', 'Plano Growth', 'Plano digital com ferramentas de analise e performance continua.', 590.00, '/img/product-5.svg', (SELECT id FROM categorias WHERE slug='produtos-digitais'), true, CURRENT_TIMESTAMP()),
  ('clube-elite', 'Clube Elite', 'Acesso a conteudos exclusivos e networking com investidores.', 990.00, '/img/product-6.svg', (SELECT id FROM categorias WHERE slug='investimentos-premium'), true, CURRENT_TIMESTAMP()),
  ('aierd-premium', 'Aierd Premium', 'Pacote completo com solucoes integradas para alta rentabilidade.', 2190.00, '/img/product-1.svg', (SELECT id FROM categorias WHERE slug='investimentos-premium'), true, CURRENT_TIMESTAMP());
