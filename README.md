# SobraZero

Aplicação Android para gerir a despensa e reduzir o desperdício alimentar. Os produtos são registados pelo código de barras ou à mão, a aplicação avisa quando a validade está a acabar e sugere receitas com o que há em casa.

Projeto Coletivo de Programação de Dispositivos Móveis, Universidade da Beira Interior, 2026/2027.

**Grupo 7**

| Nome | Número |
|---|---|
| João Loja | 53594 |
| Tomás Fonseca | 54549 |
| Tomás Silva | 54761 |
| Ivan Bonifácio | 53628 |

- Relatório: [`docs/Relatorio.pdf`](docs/Relatorio.pdf)
- Versão avaliada: [v1.0](https://github.com/jvasco19/Trabalho-PDM/releases/tag/v1.0)

## Funcionalidades

- Leitura do código de barras com a câmara e preenchimento automático pela Open Food Facts
- Registo manual de produtos com quantidade e data de validade
- Despensa ordenada por validade, com os produtos fora do prazo a cinzento
- Notificação diária dos produtos perto do fim da validade
- Receitas oficiais e receitas criadas pelos utilizadores, públicas ou privadas, com foto e gostos
- Sugestão de receitas a partir dos ingredientes da despensa
- Conta com email e palavra-passe e cópia da despensa na nuvem

## Estrutura do repositório

| Pasta | Conteúdo |
|---|---|
| `app/` | Código da aplicação (Kotlin e XML, arquitetura MVVM) |
| `app/src/main/java/com/example/sobrazero/ui` | Fragments e ViewModels de cada ecrã |
| `app/src/main/java/com/example/sobrazero/data` | Modelos, base de dados Room e repositórios |
| `app/src/main/java/com/example/sobrazero/notifications` | Aviso diário de validade (WorkManager) |
| `docs/` | Relatório do projeto |

## Requisitos e versões

| Componente | Versão |
|---|---|
| Android Studio | versão recente com suporte ao Android Gradle |
| JDK | o que vem com o Android Studio |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| compileSdk / targetSdk | 37 |
| minSdk | 29 (Android 10) |

Principais dependências, todas definidas em `gradle/libs.versions.toml` e descarregadas pelo Gradle.

| Biblioteca | Versão |
|---|---|
| Room | 2.8.5 |
| Lifecycle | 2.9.4 |
| Navigation | 2.9.5 |
| Retrofit + Gson | 3.0.0 |
| CameraX | 1.6.2 |
| ML Kit Barcode Scanning | 17.3.0 |
| WorkManager | 2.11.2 |
| Firebase BoM | 34.14.1 |
| Material Components | 1.14.0 |

Permissões pedidas pela aplicação: Internet, câmara e notificações.

## Configuração

O ficheiro `app/google-services.json` liga a aplicação ao projeto Firebase e **não está no repositório**.

## Execução

1. Abrir a pasta do projeto no Android Studio.
2. Confirmar que o `app/google-services.json` está no sítio.
3. Esperar pela sincronização do Gradle (**Sync Project with Gradle Files**).
4. Escolher um dispositivo ou emulador com Android 10 ou superior e clicar em **Run**.

Na primeira abertura, criar uma conta no ecrã de registo.

## Dados externos

- **Open Food Facts** (https://world.openfoodfacts.org). API pública usada só para pré-preencher o formulário depois de ler um código de barras. Não precisa de chave.
- **Firebase** (Authentication e Cloud Firestore). As credenciais ficam fora do repositório, como descrito em [Configuração](#configuração).

## Declaração de IA

Foi usado o Claude Code para auxílio na implementação de código ao longo do projeto.