# E-Project UFAM

Aplicativo Android para apoiar a organização e o acompanhamento de projetos acadêmicos de pesquisa, extensão, ensino e inovação. O sistema reúne projetos, tarefas, editais e recursos de apoio em uma interface móvel.

Este repositório é o trabalho acadêmico da disciplina **Engenharia de Software B**. O E-Project é um protótipo desenvolvido para fins educacionais e não é um sistema oficial da UFAM.

## Integrantes

- Jean Carlos
- Ricky
- Brayner
- Gustavo

## Objetivos

- Aplicar conceitos de Engenharia de Software na análise, organização e implementação de um sistema.
- Facilitar o acompanhamento de projetos acadêmicos, atividades e prazos.
- Centralizar, no aplicativo, informações e recursos úteis para equipes de projetos.

## Funcionalidades

- Cadastro, login e acesso demonstrativo.
- Painel inicial com informações resumidas.
- Cadastro e acompanhamento de projetos e tarefas.
- Consulta e acompanhamento de editais.
- Organização de documentos e geração de relatório de projeto em PDF.
- Registro de presença em reuniões.
- Notificações, perfil e preferências de aparência e modo de foco.

## Tecnologias

- Kotlin
- Android SDK e Jetpack Compose
- Room para persistência local com SQLite
- AndroidX Navigation, Lifecycle e Kotlin Coroutines
- Gradle e Gradle Version Catalog

## Organização do código

```text
app/src/main/java/com/example/
├── data/
│   ├── local/       # Banco Room, entidades, DAOs e sessão
│   └── service/     # Serviços de autenticação e operações do app
├── domain/          # Modelos e regras de domínio
├── ui/
│   ├── components/  # Componentes reutilizáveis
│   ├── screens/     # Telas do aplicativo
│   ├── theme/       # Tema e estilos
│   └── viewmodel/   # Estado e ações da interface
└── MainActivity.kt  # Entrada e navegação do aplicativo
```

## Requisitos

- JDK 17.
- Android Studio ou Android SDK configurado.
- Android SDK Platform 36 e Build-Tools 36.0.0.
- Windows: use o `gradlew.bat` incluído; não é necessário instalar Gradle globalmente.

## Executar

Abra o projeto no Android Studio, aguarde a sincronização do Gradle e execute a configuração `app` em um emulador ou dispositivo Android.

No PowerShell, na pasta do projeto:

```powershell
.\gradlew.bat assembleDebug
```

O APK de depuração será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Testes

Para executar os testes unitários:

```powershell
.\gradlew.bat testDebugUnitTest
```

No Windows, o teste com Robolectric requer um diretório de usuário sem espaços. Antes de executar os testes, crie-o se ainda não existir:

```powershell
New-Item -ItemType Directory -Force C:\RobolectricHome
```

## Persistência e escopo

Os dados do aplicativo são armazenados localmente no dispositivo usando Room/SQLite. Esta versão acadêmica não oferece sincronização com servidor nem integração oficial com sistemas institucionais. Evite utilizar dados pessoais reais.
