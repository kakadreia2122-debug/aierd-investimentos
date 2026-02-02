INSERT INTO categorias (name, slug, description) VALUES
  ('Investimentos Premium', 'investimentos-premium', 'Seleção de produtos premium para crescimento.'),
  ('Proteção Patrimonial', 'protecao-patrimonial', 'Soluções para proteger seu patrimônio.'),
  ('Consultoria Estratégica', 'consultoria-estrategica', 'Apoio especializado para decisões financeiras.'),
  ('Produtos Digitais', 'produtos-digitais', 'Ferramentas digitais para alta performance.');

INSERT INTO produtos (name, slug, description, price, image_url, categoria_id, active, created_at) VALUES
  ('Carteira Alpha', 'carteira-alpha', 'Portfólio exclusivo com foco em renda variável e diversificação inteligente.', 1290.00, '/img/product-2.svg', 1, true, NOW()),
  ('Seguro Prime', 'seguro-prime', 'Cobertura premium para proteger seu legado financeiro com flexibilidade.', 890.00, '/img/product-3.svg', 2, true, NOW()),
  ('Consultoria Pro', 'consultoria-pro', 'Sessões estratégicas com especialistas em investimentos e expansão.', 1750.00, '/img/product-4.svg', 3, true, NOW()),
  ('Plano Growth', 'plano-growth', 'Plano digital com ferramentas de análise e performance contínua.', 590.00, '/img/product-5.svg', 4, true, NOW()),
  ('Clube Elite', 'clube-elite', 'Acesso a conteúdos exclusivos e networking com investidores.', 990.00, '/img/product-6.svg', 1, true, NOW()),
  ('Aierd Premium', 'aierd-premium', 'Pacote completo com soluções integradas para alta rentabilidade.', 2190.00, '/img/product-1.svg', 1, true, NOW());
