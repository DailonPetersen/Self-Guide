# Backend de teste: Porto Alegre

Passos manuais para preparar o Supabase e o emulador antes do smoke do fluxo ponta a ponta no Android. Nada aqui é aplicado automaticamente.

Projeto: `pyfqdfyujlufzuxnzhve` (`https://pyfqdfyujlufzuxnzhve.supabase.co`).

## 1. Migrations

Confira o que já existe (SQL Editor do painel):

```sql
SELECT to_regclass('public.ponto_turistico') AS tabelas,
       to_regprocedure('public.buscar_pontos_proximos(uuid,double precision,double precision,character varying)') AS rpc;

SELECT id, public FROM storage.buckets WHERE id = 'audios';
```

Aplique só o que faltar, colando o arquivo de `supabase/migrations/` no SQL Editor, nesta ordem:

| Falta | Arquivo |
|---|---|
| Extensões | `0001_enable_extensions.sql` |
| Tabelas (`tabelas` nulo) | `20260619235111_database_schema_final.sql` (não pode rodar sobre tabelas existentes) |
| RLS e grants (só em banco novo) | `20260619235443_rls_storage_policies.sql` |
| Bucket `audios` | `20260619235556_storage_buckets.sql` |
| Função de busca (`rpc` nulo; se já existe, ver abaixo) | `20260619235635_buscar_pontos_proximos_rpc.sql` |

Em um banco novo, não use `supabase db push`: pela ordem dos nomes, `20250710000002_trigger_reportes_alertas.sql` roda antes de as tabelas existirem. As demais migrations não são necessárias para este fluxo.

Se `ALTER TABLE storage.objects ENABLE ROW LEVEL SECURITY` falhar por falta de permissão, remova essa linha (no Supabase hospedado o RLS de `storage.objects` já vem ligado).

### Se a função de busca já existia

Confira o que ela devolve:

```sql
SELECT pg_get_function_result('public.buscar_pontos_proximos(uuid,double precision,double precision,character varying)'::regprocedure);
```

O app espera exatamente estas 24 colunas: `id`, `nome`, `latitude`, `longitude`, `raio_gatilho_metros`, `categoria_principal`, `place_id`, `content_hash`, `status`, `idioma`, `titulo_local`, `roteiro_rapido`, `roteiro_completo`, `audio_url_rapido`, `audio_url_completo`, `imagem_url`, `horarios_funcionamento`, `custo_ingresso`, `categorias`, `fonte_url`, `distancia_metros`, `rank`, `is_premium`, `is_ativo`. Compare também os tipos com o `RETURNS TABLE` de `20260619235635_buscar_pontos_proximos_rpc.sql`.

Se estiver igual, não faça nada.

Se divergir, colar a migration por cima falha quando o tipo de retorno mudou (`cannot change return type of existing function`). Só nesse caso, remova a função antes, como passo manual:

> **Aviso:** o `DROP FUNCTION` apaga a definição atual da função e as permissões (`GRANT`) dadas a ela. Não apaga tabelas nem dados. Até a migration rodar, a busca fica indisponível. Se a versão no banco tiver alterações que não estão no repo, elas se perdem.

1. Guarde a definição e as permissões atuais (copie os resultados para fora do painel):

   ```sql
   SELECT pg_get_functiondef('public.buscar_pontos_proximos(uuid,double precision,double precision,character varying)'::regprocedure);

   SELECT grantee, privilege_type
   FROM information_schema.routine_privileges
   WHERE routine_schema = 'public' AND routine_name = 'buscar_pontos_proximos';
   ```

2. Remova a função. Não acrescente `CASCADE`: se o comando acusar objetos dependentes, pare e avalie antes.

   ```sql
   DROP FUNCTION public.buscar_pontos_proximos(uuid,double precision,double precision,character varying);
   ```

3. Em seguida, cole `20260619235635_buscar_pontos_proximos_rpc.sql` inteiro e execute. Ele recria a função e termina com o `REVOKE ... FROM PUBLIC` e o `GRANT EXECUTE ... TO authenticated, service_role`.

4. Rode de novo a consulta de permissões do item 1. `authenticated` e `service_role` precisam aparecer com `EXECUTE`, e `PUBLIC` não. Se antes havia outra permissão de que você precisa, conceda de novo com `GRANT EXECUTE`.

## 2. Seed

Cole `supabase/seed_porto_alegre.sql` inteiro no SQL Editor e execute. Pode rodar de novo sem duplicar; nada é apagado. Linhas de `contexto` já existentes não são atualizadas.

Confira com a busca, a partir do ponto de referência usado no emulador:

```sql
SELECT rank, nome, distancia_metros, is_premium, is_ativo,
       audio_url_rapido IS NOT NULL AS tem_audio
FROM buscar_pontos_proximos(
    '00000000-0000-4000-8000-000000000001', -30.02990, -51.22950, 'pt-BR');
```

Esperado: 12 linhas (distâncias aproximadas, em ordem crescente), `is_premium` verdadeiro só em 11 e 12, `is_ativo` verdadeiro em todas.

| rank | Ponto | Distância (aprox.) |
|---|---|---|
| 1 | Paço Municipal | 216 m |
| 2 | Museu de Arte do Rio Grande do Sul | 254 m |
| 3 | Theatro São Pedro | 284 m |
| 4 | Mercado Público | 343 m |
| 5 | Casa de Cultura Mario Quintana | 451 m |
| 6 | Viaduto Otávio Rocha | 499 m |
| 7 | Catedral Metropolitana | 503 m |
| 8 | Igreja Nossa Senhora das Dores | 731 m |
| 9 | Santa Casa de Misericórdia | 958 m |
| 10 | Ponte de Pedra | 1210 m |
| 11 (cadeado) | Usina do Gasômetro | 1438 m |
| 12 (cadeado) | Parque Farroupilha (Redenção) | 1558 m |

O cadeado vem de `rank > 10`, e o `rank` é a ordem de distância: partindo de outra posição, os pontos bloqueados mudam. As distâncias da busca usam EPSG:3857 e ficam cerca de 15% acima da distância real.

Se aparecerem pontos que não são do seed, o banco já tem outros pontos com `ativo = TRUE` e `status = 'ativo'`; eles entram na mesma lista e mudam os ranks.

Cada ponto precisa de no máximo uma linha em `contexto` (mais de uma duplica o ponto na lista). Deve voltar vazio:

```sql
SELECT ponto_id, count(*) FROM contexto GROUP BY ponto_id HAVING count(*) > 1;
```

## 3. Publicar a Edge Function

Na raiz do repo:

```powershell
npx supabase login
npx supabase functions deploy buscar-pontos-proximos --project-ref pyfqdfyujlufzuxnzhve
```

Mantenha a verificação de JWT padrão. A função usa `SUPABASE_URL` e `SUPABASE_SERVICE_ROLE_KEY`, que o Supabase já injeta.

Teste (a chave é digitada na hora, não a grave em arquivo versionado):

```powershell
$key = Read-Host "anon key"
$body = @{ usuario_id = "00000000-0000-4000-8000-000000000001"; latitude = -30.02990; longitude = -51.22950; idioma = "pt-BR" } | ConvertTo-Json
(Invoke-RestMethod -Method Post -Uri "https://pyfqdfyujlufzuxnzhve.supabase.co/functions/v1/buscar-pontos-proximos" -Headers @{ Authorization = "Bearer $key" } -ContentType "application/json" -Body $body) | Format-Table rank, nome, distancia_metros, is_premium
```

- `401`: use a chave `anon` no formato JWT (começa com `eyJ`). A chave `sb_publishable_...` não passa na verificação de JWT.
- `500` com `permission denied for table ...`: falta o grant para o papel da função. Rode `GRANT SELECT ON ponto_turistico, conteudo_midia, contexto, historico_usuario TO service_role;`.

Atenção: a função só confere se há um header `Authorization` além da verificação do gateway, e aceita qualquer `usuario_id`. Corrigir antes de ter usuários reais.

## 4. Áudios

O bucket `audios` precisa ser público (migration do passo 1, ou painel: Storage, New bucket, nome `audios`, Public). Caminho de cada arquivo:

```
audios/{ponto_id}/pt-BR/rapido.mp3
audios/{ponto_id}/pt-BR/completo.mp3
```

Os `ponto_id` vão de `5eed0000-0000-4000-8000-000000000001` a `...000000000012` (24 arquivos). O repo não tem MP3: use dois arquivos de teste seus, com conteúdo diferente para distinguir as versões. Para montar as pastas, ajuste os dois caminhos de origem:

```powershell
$rapido = "C:\caminho\rapido.mp3"
$completo = "C:\caminho\completo.mp3"
$out = "$env:TEMP\audios-seed"
1..12 | ForEach-Object {
    $dir = Join-Path $out ("5eed0000-0000-4000-8000-{0:d12}\pt-BR" -f $_)
    New-Item -ItemType Directory -Force $dir | Out-Null
    Copy-Item $rapido (Join-Path $dir "rapido.mp3")
    Copy-Item $completo (Join-Path $dir "completo.mp3")
}
explorer $out
```

No painel, abra o bucket `audios` e arraste as 12 pastas para a raiz dele. Confira abrindo no navegador (deve tocar):

`https://pyfqdfyujlufzuxnzhve.supabase.co/storage/v1/object/public/audios/5eed0000-0000-4000-8000-000000000001/pt-BR/rapido.mp3`

## 5. Chaves em `local.properties`

Na raiz do repo (arquivo fora do git), sem aspas:

```
SUPABASE_ANON_KEY=<chave anon em formato JWT>
GOOGLE_PLACES_API_KEY=<chave do Google>
```

`SUPABASE_URL` é opcional (o padrão é o projeto acima). Nunca coloque a `service_role` aqui. Depois de mudar, gere o app de novo.

No Google Cloud, habilite a **Places API** legada: o app chama `maps.googleapis.com/maps/api/place/...`, que a "Places API (New)" não atende. Se a legada não aparecer na biblioteca, tente a página direta do serviço `places-backend.googleapis.com` (`https://console.cloud.google.com/apis/library/places-backend.googleapis.com`). Restrinja a chave por API. Não restrinja por app Android nesta etapa: as chamadas são HTTP diretas, sem os cabeçalhos que essa restrição exige, e seriam recusadas.

## 6. Emulador e coordenadas

Crie um AVD com imagem **Google Play** (Android 13 ou mais novo, para testar a permissão de notificação) e instale o build debug, na raiz do repo:

```powershell
.\gradlew.bat :androidApp:installDebug
```

Posição pelo painel do emulador (Extended controls, Location) ou por `adb`. No `adb` a ordem é **longitude, latitude**.

| Situação | Latitude | Longitude | `adb emu geo fix` |
|---|---|---|---|
| Referência: centro, fora de todas as cercas | -30.02990 | -51.22950 | `-51.22950 -30.02990` |
| Dentro do Paço Municipal | -30.02855 | -51.22835 | `-51.22835 -30.02855` |
| Dentro do Museu de Arte (MARGS) | -30.02925 | -51.23165 | `-51.23165 -30.02925` |
| Dentro do Theatro São Pedro | -30.03195 | -51.23045 | `-51.23045 -30.03195` |
| A mais de 1 km da referência (recalcula) | -30.03680 | -51.21800 | `-51.21800 -30.03680` |

Cada cerca tem raio de 50 m e elas não se sobrepõem. A última posição também fica dentro da cerca do Parque Farroupilha. Defina a posição de referência antes de abrir o app pela primeira vez. A lista muda de ordem se a busca partir de outra posição, inclusive ao escolher a cidade em vez do GPS.

## Refazer os testes

O usuário de teste (`00000000-0000-4000-8000-000000000001`, só no build debug) não precisa de nenhuma linha no banco e o app não envia o histórico dele. Para desfazer um "Já consumi", limpe os dados do app.
