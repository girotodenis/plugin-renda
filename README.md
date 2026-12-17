# plugin-renda

Plugin **Renda** (`renda-plugin`) do NexusMod — controle financeiro pessoal
simplificado, usado como exemplo de persistência via `UnitOfWork` (SQLite) e
de gráficos desenhados com Swing/Java2D. Publicado de forma independente via
**GitHub Pages**.

## Funcionalidades

- **Início (Dashboard)**: saldo total em conta, total investido, patrimônio
  total, resumo do mês atual (entradas x saídas), gráfico de barras dos últimos
  6 meses e rosca de investimentos por instituição.
- **Extrato**: lançamentos em ordem cronológica com indicador verde/vermelho,
  filtros por mês, tipo (entrada/saída) e banco, além de edição e exclusão.
- **Carteira e Bancos**: cadastro/edição/exclusão de instituições financeiras,
  visão agrupada por banco/corretora, investimentos por ativo com atualização
  rápida de valor e gráfico de distribuição por ativo.

Valores monetários usam `BigDecimal` no domínio e são persistidos como
centavos inteiros (`INTEGER`) no SQLite para evitar erros de arredondamento.
As tabelas do plugin (`renda_conta`, `renda_transacao`, `renda_investimento`)
são criadas automaticamente pelo próprio plugin em `db/app.db`.

## Telemetria e auditoria

O plugin produz sinais pelo `TelemetryPort` exposto em `PluginServices` usando
as anotações de `nexusmod-api`:

- **Métricas**: `@Telemetria` nos métodos de `ContaService`,
  `TransacaoService`, `InvestimentoService` e `DashboardService` gera timers
  `<recurso>.operacao`, contadores `<recurso>.operacoes` (`result=success|failure`)
  e gauges `contas`, `transacoes` e `investimentos`.
- **Auditoria** (categoria `RENDA`): `@Auditoria` registra as operações
  `salvarConta`, `excluirConta`, `salvarTransacao`, `excluirTransacao`,
  `salvarInvestimento`, `atualizarValorInvestimento` e `excluirInvestimento`.
  Parâmetros `@AuditoriaInput` e o resultado do método entram nos metadados; o
  `id` do resultado vira o alvo do registro. Exceções viram `FAILURE`/`ERROR`
  por padrão (configurável na anotação). O ciclo de vida emite `INICIAR` e
  `ENCERRAR`.
- Os serviços são expostos por interfaces (`ContaOperacoes`,
  `TransacaoOperacoes`, `InvestimentoOperacoes`, `DashboardOperacoes`) e
  envolvidos por `services.telemetry().envolver(...)` em `RendaActivator`.

Para consumir esses sinais nos demos, instale o `plugin-demo-telemetria` e o
`plugin-demo-auditoria`; a categoria `RENDA` está na allowlist do demo de
auditoria.

- Repositório: https://github.com/girotodenis/plugin-renda
- Página do plugin (GitHub Pages): https://girotodenis.github.io/plugin-renda/
- JAR publicado: `https://girotodenis.github.io/plugin-renda/releases/renda-plugin-<versao>.jar`

## Requisitos

- **Java 25+**
- **Maven 3.9+**
- Acesso aos módulos base do NexusMod (`nexusmod-api` versão `1.0.0` e
  `nexusmod-presentation`/`nexusmod-infrastructure` usados pelos testes) no
  repositório Maven local. Na primeira vez (ou após mudanças na base):

```bash
git clone https://github.com/girotodenis/NexusMod.git
cd NexusMod
mvn -B -pl nexusmod-presentation,nexusmod-infrastructure -am install -DskipTests
```

## Compilar localmente

```bash
mvn -B -DskipTests package
```

O JAR é gerado em `target/plugin-renda-<versao>.jar`.

A versão tem uma única fonte de verdade: `<version>` no `pom.xml`. O Maven faz
o filtering de `src/main/resources/plugin.properties`, substituindo
`plugin.version=${project.version}` pela versão do POM dentro de
`target/classes/plugin.properties` e do JAR gerado.

## Configurar o GitHub Pages (uma vez)

1. No repositório `girotodenis/plugin-renda`, abra **Settings → Pages**.
2. Em **Build and deployment → Source**, selecione **GitHub Actions**.
3. Não é necessário escolher branch/pasta: o workflow
   [`.github/workflows/publicar-pages.yml`](.github/workflows/publicar-pages.yml)
   faz build, gera o diretório `site/` e publica via `actions/deploy-pages`.
4. O repositório precisa ser público (ou o Pages habilitado no plano
   correspondente) e o GitHub precisa permitir os escopos do workflow
   (`contents: read`, `pages: write`, `id-token: write`).

Depois do primeiro deploy, a URL fica disponível em:

```text
https://girotodenis.github.io/plugin-renda/
```

## Como publicar uma nova versão

O workflow é disparado ao enviar uma tag `v*` e publica o plugin no GitHub
Pages.

1. **Atualize a versão** no `pom.xml`:

   ```xml
   <version>2.1.0</version>
   ```

   Use SemVer (`MAJOR.MINOR.PATCH`). A tag deve ser exatamente `v` + essa
   versão. Não edite `plugin.version` no `plugin.properties` (ele usa
   `${project.version}`). Se a nova versão exigir uma versão mínima do
   NexusMod, ajuste `plugin.minAppVersion` em `plugin.properties`.

2. **Faça commit e push** da alteração na branch `main`:

   ```bash
   git add pom.xml src/main/resources/plugin.properties
   git commit -m "Bump plugin version to 2.1.0"
   git push origin main
   ```

3. **Crie e envie a tag** correspondente. Prefira tag anotada para que a
   mensagem seja publicada em `<notes>` no `plugin.xml`:

   ```bash
   git tag -a v2.1.0 -m "Descrição da mudança."
   git push origin v2.1.0
   ```

4. O workflow irá automaticamente:
   - instalar os módulos base do NexusMod (`nexusmod-presentation`,
     `nexusmod-infrastructure` e dependências, incluindo `nexusmod-api`);
   - compilar o plugin e gerar `target/plugin-renda-<versao>.jar`;
   - validar que a versão gerada em `target/classes/plugin.properties` é igual
     à tag;
   - gerar `site/index.html`, `site/plugin.xml`, `site/SHA256SUMS.txt` e
     `site/releases/renda-plugin-<versao>.jar`;
   - publicar `site/` no GitHub Pages.

   O `site/plugin.xml` contém todos os metadados da versão publicada:
   `version`, `downloadUrl`, `sha256`, `sizeBytes`, `minAppVersion`, `notes`
   (mensagem da tag) e `publishedAt`.

5. Confira os arquivos publicados:

   ```text
   https://girotodenis.github.io/plugin-renda/
   https://girotodenis.github.io/plugin-renda/plugin.xml
   https://girotodenis.github.io/plugin-renda/SHA256SUMS.txt
   https://girotodenis.github.io/plugin-renda/releases/renda-plugin-2.1.0.jar
   ```

> Cada versão é imutável: não reutilize nem sobrescreva uma tag/JAR já
> publicado. Para corrigir algo, publique uma nova versão.

## Gerar o site localmente (opcional)

```bash
mvn -B -DskipTests package
python3 scripts/gerar-site.py \
  --jar target/plugin-renda-2.1.0.jar \
  --properties target/classes/plugin.properties \
  --version 2.1.0 \
  --notes "Descrição da mudança." \
  --output site
```

O diretório `site/` é ignorado pelo Git. Em cada deploy o GitHub Pages
publica o site gerado para a tag atual (o JAR fica em
`releases/renda-plugin-<versao>.jar`); o rollback para versões anteriores no
NexusMod usa o backup local do app.

## Catálogo XML

O catálogo central do NexusMod guarda apenas os dados de descoberta do
plugin (`id`, nome, descrição e URL). Os metadados da versão publicada ficam
no `plugin.xml` do próprio repositório do plugin, gerado pelo workflow:

```xml
<plugin id="renda-plugin">
  <name>Renda</name>
  <description>Controle financeiro pessoal - exemplo de banco SQLite (UnitOfWork) e graficos</description>
  <url>https://girotodenis.github.io/plugin-renda/</url>
</plugin>
```

O app consulta `https://girotodenis.github.io/plugin-renda/plugin.xml` para
obter `version`, `downloadUrl`, `sha256`, `sizeBytes`, `minAppVersion`,
`notes` e `publishedAt`. Por isso, depois que o plugin já está cadastrado no
catálogo, **publicar uma nova versão não exige alterar o catálogo central**:
basta enviar a nova tag do plugin.

Se precisar ajustar nome, descrição ou URL no catálogo central, use o script
do repositório de catálogo:

```bash
python3 scripts/atualizar-catalogo.py \
  --id renda-plugin \
  --name "Renda" \
  --description "Controle financeiro pessoal - exemplo de banco SQLite (UnitOfWork) e graficos" \
  --url https://girotodenis.github.io/plugin-renda/
```

A URL do catálogo XML fica configurável em **Configurações → Plugins** no
NexusMod.

## Estrutura do repositório

```text
plugin-renda/
├── .github/workflows/publicar-pages.yml   # build + deploy no GitHub Pages
├── scripts/gerar-site.py                  # gera site/, plugin.xml e SHA256SUMS.txt
├── src/main/java/com/dsg/nexusmod/renda/
│   ├── RendaActivator.java                # Plugin PF4J + extensão ScreenProvider
│   ├── domain/                            # Conta, Transacao, Investimento, Moeda, ResumoFinanceiro
│   ├── application/                       # Ports, interfaces instrumentadas, serviços e RendaTelemetria
│   ├── infrastructure/                    # Repositórios SQLite via UnitOfWork e RendaSchema
│   └── presentation/                      # Controllers, diálogos, painéis e gráficos Java2D
├── src/main/resources/plugin.properties   # descritor (inclui homepage e minAppVersion)
├── src/test/java/...                      # testes de persistência, dashboard, gráficos e extensão
├── pom.xml                                # build standalone (Java 25)
└── README.md
```
