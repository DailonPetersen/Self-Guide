-- Seed de teste: 12 pontos no centro de Porto Alegre (idioma pt-BR).
-- Roteiro de aplicação: supabase/README.md.
--
-- Textos e coordenadas são dados de teste: coordenadas aproximadas, textos curtos,
-- sem revisão editorial.
--
-- Pode rodar mais de uma vez: usa IDs fixos (5eed0000-...), não apaga nada e só
-- altera as linhas do próprio seed. As linhas de `contexto` são apenas inseridas
-- (nunca atualizadas), porque o trigger de UPDATE dessa tabela grava a coluna
-- `data_atualizacao`, que ela não tem.
--
-- URLs de áudio: audios/{ponto_id}/{idioma}/{versao}.mp3, versões `rapido` e `completo`.
-- Se o projeto Supabase for outro, troque o endereço em `base_url` abaixo.

BEGIN;

CREATE TEMP TABLE seed_poa (
    id UUID PRIMARY KEY,
    contexto_id UUID NOT NULL,
    nome TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    categoria TEXT NOT NULL,
    roteiro_rapido TEXT NOT NULL,
    roteiro_completo TEXT NOT NULL
) ON COMMIT DROP;

INSERT INTO seed_poa (id, contexto_id, nome, latitude, longitude, categoria, roteiro_rapido, roteiro_completo)
VALUES
(
    '5eed0000-0000-4000-8000-000000000001', '5eed0000-0000-4000-8000-000000010001',
    'Paço Municipal', -30.02855, -51.22835, 'Arquitetura',
    'Este é o Paço Municipal, a antiga sede da Prefeitura de Porto Alegre, inaugurada em 1901.',
    'Você está diante do Paço Municipal, inaugurado em 1901 para sediar a Prefeitura de Porto Alegre. A fachada reúne esculturas e ornamentos característicos do período. Em frente fica a fonte Talavera de la Reina, presente da comunidade espanhola à cidade.'
),
(
    '5eed0000-0000-4000-8000-000000000002', '5eed0000-0000-4000-8000-000000010002',
    'Museu de Arte do Rio Grande do Sul', -30.02925, -51.23165, 'Museu',
    'O MARGS, na Praça da Alfândega, é o principal museu de arte do Rio Grande do Sul.',
    'O Museu de Arte do Rio Grande do Sul, conhecido como MARGS, foi criado em 1954. Ele ocupa um edifício histórico na Praça da Alfândega, construído para abrigar a antiga Delegacia Fiscal. Seu acervo dá destaque à produção de artistas gaúchos.'
),
(
    '5eed0000-0000-4000-8000-000000000003', '5eed0000-0000-4000-8000-000000010003',
    'Theatro São Pedro', -30.03195, -51.23045, 'Teatro',
    'O Theatro São Pedro, inaugurado em 1858, é o teatro mais tradicional de Porto Alegre.',
    'O Theatro São Pedro foi inaugurado em 1858, junto à Praça da Matriz. Passou por um longo período de restauração e reabriu nos anos 1980. Sua sala em formato de ferradura recebe espetáculos de teatro, música e dança.'
),
(
    '5eed0000-0000-4000-8000-000000000004', '5eed0000-0000-4000-8000-000000010004',
    'Mercado Público', -30.02755, -51.22805, 'Mercado',
    'O Mercado Público, inaugurado em 1869, é um dos pontos de encontro mais conhecidos da cidade.',
    'Inaugurado em 1869, o Mercado Público de Porto Alegre atravessou enchentes e incêndios e continua em funcionamento. Em suas bancas há erva-mate, especiarias, carnes e peixes, além de bares e restaurantes tradicionais no centro histórico.'
),
(
    '5eed0000-0000-4000-8000-000000000005', '5eed0000-0000-4000-8000-000000010005',
    'Casa de Cultura Mario Quintana', -30.03100, -51.23335, 'Cultura',
    'Este prédio rosado foi o Hotel Majestic, onde morou o poeta Mario Quintana. Hoje é um centro cultural.',
    'A Casa de Cultura Mario Quintana funciona no antigo Hotel Majestic, na Rua dos Andradas. O poeta Mario Quintana viveu em um de seus quartos por muitos anos. O edifício, com passarelas que ligam os dois blocos, abriga salas de cinema, teatro, exposições e bibliotecas.'
),
(
    '5eed0000-0000-4000-8000-000000000006', '5eed0000-0000-4000-8000-000000010006',
    'Catedral Metropolitana', -30.03375, -51.23030, 'Igreja',
    'A Catedral Metropolitana, na Praça da Matriz, se destaca pela grande cúpula.',
    'A Catedral Metropolitana de Porto Alegre começou a ser erguida nos anos 1920, no lugar da antiga igreja matriz. A obra se estendeu por décadas. A cúpula é visível de várias partes da cidade, e a fachada tem grandes mosaicos.'
),
(
    '5eed0000-0000-4000-8000-000000000007', '5eed0000-0000-4000-8000-000000010007',
    'Viaduto Otávio Rocha', -30.03290, -51.22665, 'Arquitetura',
    'O Viaduto Otávio Rocha, sobre a Avenida Borges de Medeiros, é um marco dos anos 1930.',
    'Inaugurado em 1932, o Viaduto Otávio Rocha permitiu a passagem da Avenida Borges de Medeiros sob a Rua Duque de Caxias. Suas escadarias, arcos e esculturas fazem dele um dos cartões-postais do centro.'
),
(
    '5eed0000-0000-4000-8000-000000000008', '5eed0000-0000-4000-8000-000000010008',
    'Igreja Nossa Senhora das Dores', -30.03230, -51.23545, 'Igreja',
    'A Igreja das Dores, com sua longa escadaria, está entre os templos mais antigos de Porto Alegre.',
    'A construção da Igreja Nossa Senhora das Dores começou no início do século XIX e levou quase cem anos para terminar. A escadaria que sobe a partir da Rua dos Andradas e as duas torres são suas marcas mais conhecidas.'
),
(
    '5eed0000-0000-4000-8000-000000000009', '5eed0000-0000-4000-8000-000000010009',
    'Santa Casa de Misericórdia', -30.03075, -51.22095, 'História',
    'A Santa Casa é o hospital mais antigo de Porto Alegre, criado no início do século XIX.',
    'A Santa Casa de Misericórdia de Porto Alegre surgiu no início do século XIX para atender doentes e pessoas sem recursos. Com o tempo, tornou-se um complexo hospitalar que também preserva um centro histórico e cultural.'
),
(
    '5eed0000-0000-4000-8000-000000000010', '5eed0000-0000-4000-8000-000000010010',
    'Ponte de Pedra', -30.03930, -51.22900, 'História',
    'A Ponte de Pedra, no Largo dos Açorianos, é do século XIX.',
    'A Ponte de Pedra foi construída no século XIX sobre o antigo curso do Arroio Dilúvio, ligando o centro à região sul. Com a mudança do leito do arroio, ela permaneceu como monumento no Largo dos Açorianos.'
),
(
    '5eed0000-0000-4000-8000-000000000011', '5eed0000-0000-4000-8000-000000010011',
    'Usina do Gasômetro', -30.03425, -51.24140, 'Cultura',
    'A antiga Usina do Gasômetro, à beira do Guaíba, é um dos símbolos de Porto Alegre.',
    'A Usina do Gasômetro foi uma usina termelétrica inaugurada em 1928. Sua alta chaminé foi erguida na década seguinte. Desativada nos anos 1970, a usina foi transformada em centro cultural, e a orla ao redor é um lugar tradicional para ver o pôr do sol no Guaíba.'
),
(
    '5eed0000-0000-4000-8000-000000000012', '5eed0000-0000-4000-8000-000000010012',
    'Parque Farroupilha (Redenção)', -30.03680, -51.21800, 'Parque',
    'O Parque Farroupilha, a Redenção, é o parque mais popular de Porto Alegre.',
    'Conhecido como Redenção, o Parque Farroupilha recebeu esse nome em 1935, no centenário da Revolução Farroupilha. Reúne lago, jardins e monumentos, e aos fins de semana atrai moradores e visitantes para as feiras no entorno.'
);

INSERT INTO ponto_turistico (
    id, nome, geom, geog, raio_gatilho_metros, categoria_principal,
    place_id, status, content_hash, ativo
)
SELECT
    s.id,
    s.nome,
    ST_SetSRID(ST_MakePoint(s.longitude, s.latitude), 4326),
    ST_SetSRID(ST_MakePoint(s.longitude, s.latitude), 4326)::geography,
    50,
    s.categoria,
    NULL, -- sem Place ID real: as auditorias não consultam o Google para estes pontos
    'ativo',
    encode(sha256(convert_to(s.roteiro_rapido || s.roteiro_completo, 'UTF8')), 'hex'),
    TRUE
FROM seed_poa s
ON CONFLICT (id) DO UPDATE SET
    nome = EXCLUDED.nome,
    geom = EXCLUDED.geom,
    geog = EXCLUDED.geog,
    raio_gatilho_metros = EXCLUDED.raio_gatilho_metros,
    categoria_principal = EXCLUDED.categoria_principal,
    status = EXCLUDED.status,
    content_hash = EXCLUDED.content_hash,
    ativo = EXCLUDED.ativo;

WITH config AS (
    SELECT 'https://pyfqdfyujlufzuxnzhve.supabase.co/storage/v1/object/public/audios/' AS base_url
)
INSERT INTO conteudo_midia (
    ponto_id, idioma, titulo_local, roteiro_rapido, roteiro_completo,
    audio_url_rapido, audio_url_completo
)
SELECT
    s.id,
    'pt-BR',
    s.nome,
    s.roteiro_rapido,
    s.roteiro_completo,
    config.base_url || s.id::text || '/pt-BR/rapido.mp3',
    config.base_url || s.id::text || '/pt-BR/completo.mp3'
FROM seed_poa s
CROSS JOIN config
ON CONFLICT (ponto_id, idioma) DO UPDATE SET
    titulo_local = EXCLUDED.titulo_local,
    roteiro_rapido = EXCLUDED.roteiro_rapido,
    roteiro_completo = EXCLUDED.roteiro_completo,
    audio_url_rapido = EXCLUDED.audio_url_rapido,
    audio_url_completo = EXCLUDED.audio_url_completo;

-- `contexto` não tem UNIQUE em ponto_id e a busca faz LEFT JOIN: uma segunda linha
-- duplicaria o ponto no resultado. Só insere se o ponto ainda não tem nenhuma.
INSERT INTO contexto (id, ponto_id, horarios_funcionamento, custo_ingresso, categorias)
SELECT
    s.contexto_id,
    s.id,
    'Dado de teste: consulte o local.',
    'Dado de teste: consulte o local.',
    ARRAY[s.categoria]
FROM seed_poa s
WHERE NOT EXISTS (SELECT 1 FROM contexto c WHERE c.ponto_id = s.id)
ON CONFLICT (id) DO NOTHING;

COMMIT;
