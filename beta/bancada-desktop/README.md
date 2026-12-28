# Bancada (nome provisório)

Projeto Android com três APKs, gerados por um único código-fonte:

| Variante | Application ID | Para quem |
|---|---|---|
| `universal` | `com.exemplo.bancada.universal` | Qualquer aparelho com Android 11 ou superior |
| `a32` | `com.exemplo.bancada.a32` | Galaxy A32 4G e 5G |
| `a05` | `com.exemplo.bancada.a05` | Galaxy A05, A05s e A05 Core |

As três variantes podem ser instaladas no mesmo aparelho ao mesmo tempo, porque têm IDs diferentes.

## Estrutura

```
app/src/main/        código e recursos comuns às três variantes
app/src/universal/     DeviceConfig.kt da variante universal
app/src/a32/         DeviceConfig.kt do Galaxy A32
app/src/a05/         DeviceConfig.kt do Galaxy A05
.github/workflows/   build automático no GitHub Actions
```

Cada `DeviceConfig.kt` define os valores que mudam por aparelho (limite de janelas, tamanho mínimo, modo de memória reduzida). Os valores atuais são pontos de partida e não foram testados em aparelho real.

## Gerar os APKs pelo GitHub

1. Crie um repositório vazio no GitHub e envie esta pasta para ele.
2. Abra a aba **Actions**. A cada push na `main`, o workflow compila os três APKs de debug.
3. Ao final de cada execução, baixe os APKs na seção **Artifacts**.

## Gerar versões de release (assinadas)

Quando quiser uma versão para distribuição, crie uma chave de assinatura (uma única vez, no seu computador):

```
keytool -genkeypair -v -keystore release.jks -alias bancada -keyalg RSA -keysize 2048 -validity 10000
```

Guarde o arquivo `release.jks` em local seguro e nunca o envie ao repositório. Depois, cadastre estes secrets em **Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64`: conteúdo do `release.jks` em base64 (`base64 -w0 release.jks` no Linux, ou `[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.jks"))` no PowerShell)
- `KEYSTORE_PASSWORD`: senha da keystore
- `KEY_ALIAS`: `bancada`
- `KEY_PASSWORD`: senha da chave

Para disparar o release, crie uma tag de versão:

```
git tag v0.1.0
git push origin v0.1.0
```

## Compilar localmente (opcional)

Com o Android Studio instalado, abra a pasta do projeto e escolha a variante em **Build Variants**. Ou pelo terminal, depois de rodar `gradle wrapper --gradle-version 8.9` uma vez:

```
./gradlew assembleUniversalDebug assembleA32Debug assembleA05Debug
```

## Status

- [x] Estrutura do projeto com três variantes
- [x] Workflow de build debug e release
- [x] Tela inicial que mostra o perfil do aparelho e se janelas livres estão disponíveis
- [ ] Ativação do modo desktop via Shizuku ou ADB
- [ ] Barra de tarefas e gerenciamento de janelas
- [ ] Calibração dos valores de cada `DeviceConfig` em aparelho real
- [ ] Suporte a monitor externo (depende do hardware de cada aparelho)

## Antes de publicar

- Troque o nome `Bancada` e o pacote `com.exemplo.bancada` por valores definitivos. Não use marcas de terceiros no nome, no ícone ou no texto.
- Desenhe o ícone do zero, sem reaproveitar ícones de outros sistemas.
