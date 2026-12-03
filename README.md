# E-Project UFAM

Aplicativo Android para apoiar a organização e o acompanhamento de projetos acadêmicos de pesquisa, extensão, ensino e inovação. O sistema reúne projetos, tarefas, editais e recursos de apoio em uma interface móvel.

Este repositório é o trabalho acadêmico da disciplina **Engenharia de Software B**. O E-Project é um protótipo desenvolvido para fins educacionais e não é um sistema oficial da UFAM.

## Integrantes

- Jean Carlos
- Ricky Brendon
- Brayner
- Gustavo
- Luzineia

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

## Diagramas

Os diagramas abaixo representam os modelos Room, serviços e ações disponíveis no aplicativo. Os dados são persistidos localmente.

Para requisitos funcionais e não funcionais, diagramas adicionais de sequência e atividades, modelo ER e rastreabilidade entre requisitos e dados, consulte [Requisitos e modelagem](./docs/REQUISITOS_E_MODELAGEM.md).

As seções acadêmicas **3. Diagramas UML**, **4. Arquitetura**, **5. Padrões de Projeto** e **6. Prototipação das Telas** estão documentadas em [UML, arquitetura, padrões e prototipação](./docs/UML_ARQUITETURA_PADROES.md). As imagens usadas na seção 6 estão versionadas em `docs/images/prototipos/`.

### Diagrama de classes

```mermaid
classDiagram
    direction TB

    class UserEntity {
        +Long id
        +String name
        +String email
        +UserRole role
        +String department
    }
    class PasswordCredentialEntity {
        +String email
        +String saltHex
        +String passwordHashHex
    }
    class ProjectEntity {
        +Long id
        +Long ownerId
        +String title
        +ProjectCategory category
        +ProjectStatus status
        +Long targetDeadline
    }
    class TaskEntity {
        +Long id
        +Long projectId
        +String title
        +TaskStatus status
        +TaskPriority priority
        +Long dueDate
    }
    class EditalEntity {
        +Long id
        +String code
        +String title
        +EditalStatus status
        +Boolean isFollowed
        +Long linkedProjectId
    }
    class ProjectDocumentEntity {
        +Long id
        +Long projectId
        +Long authorId
        +String fileName
        +DocumentType docType
        +String uriString
    }
    class MeetingAttendanceEntity {
        +Long id
        +Long projectId
        +Long userId
        +String participantName
        +String meetingTopic
        +Long meetingDate
    }
    class AppNotificationEntity {
        +Long id
        +Long userId
        +String title
        +NotificationCategory category
        +Boolean isRead
    }
    class UserResponseDto {
        +Long id
        +String name
        +String email
        +UserRole role
    }
    class EProjectDatabase {
        +userDao()
        +projectDao()
        +taskDao()
        +editalDao()
        +documentDao()
        +attendanceDao()
        +notificationDao()
    }
    class EProjectViewModel
    class AuthService
    class ProjectService
    class TaskService
    class EditalService
    class DocumentReportService
    class AttendanceService
    class NotificationService
    class AdminService
    class UserDao {
        <<DAO>>
    }
    class ProjectDao {
        <<DAO>>
    }
    class TaskDao {
        <<DAO>>
    }
    class EditalDao {
        <<DAO>>
    }
    class DocumentDao {
        <<DAO>>
    }
    class AttendanceDao {
        <<DAO>>
    }
    class NotificationDao {
        <<DAO>>
    }
    class UserRole {
        <<enumeration>>
        ORIENTADOR
        ORIENTANDO
        COORDENADOR
        ADMINISTRADOR
    }
    class ProjectStatus {
        <<enumeration>>
        PLANEJADO
        EM_ANDAMENTO
        CONCLUIDO
        SUSPENSO
        CANCELADO
    }
    class ProjectCategory {
        <<enumeration>>
        PESQUISA
        EXTENSAO
        ENSINO
        INOVACAO
    }
    class TaskStatus {
        <<enumeration>>
        PENDENTE
        EM_ANDAMENTO
        CONCLUIDA
        CANCELADA
    }
    class TaskPriority {
        <<enumeration>>
        ALTA
        MEDIA
        BAIXA
    }
    class EditalStatus {
        <<enumeration>>
        ABERTO
        EM_BREVE
        ENCERRADO
    }
    class DocumentType {
        <<enumeration>>
        PROJETO_PDF
        RELATORIO_PARCIAL
        ATA_REUNIAO
        DECLARACAO
        OUTRO
    }
    class NotificationCategory {
        <<enumeration>>
        PRAZO
        PROJETO
        TAREFA
        EDITAL
        SISTEMA
    }

    UserEntity "1" --> "1" PasswordCredentialEntity : credencial por email
    UserEntity "1" --> "0..*" ProjectEntity : ownerId
    ProjectEntity "1" *-- "0..*" TaskEntity : projectId
    ProjectEntity "1" *-- "0..*" ProjectDocumentEntity : projectId
    ProjectEntity "1" *-- "0..*" MeetingAttendanceEntity : projectId
    EditalEntity "0..*" --> "0..1" ProjectEntity : linkedProjectId
    UserEntity "1" ..> "0..*" AppNotificationEntity : userId
    UserEntity ..> UserResponseDto : mapeamento seguro
    UserEntity ..> UserRole
    ProjectEntity ..> ProjectStatus
    TaskEntity ..> TaskStatus

    EProjectViewModel --> AuthService
    EProjectViewModel --> ProjectService
    EProjectViewModel --> TaskService
    EProjectViewModel --> EditalService
    EProjectViewModel --> DocumentReportService
    EProjectViewModel --> AttendanceService
    EProjectViewModel --> NotificationService
    EProjectViewModel --> AdminService
    EProjectViewModel --> EProjectDatabase

    AuthService --> UserDao
    AuthService --> NotificationDao
    ProjectService --> ProjectDao
    ProjectService --> NotificationDao
    TaskService --> TaskDao
    TaskService --> ProjectDao
    EditalService --> EditalDao
    DocumentReportService --> DocumentDao
    DocumentReportService --> NotificationDao
    AttendanceService --> AttendanceDao
    NotificationService --> NotificationDao
    AdminService --> UserDao
    EProjectDatabase ..> UserDao : fornece
    EProjectDatabase ..> ProjectDao : fornece
    EProjectDatabase ..> TaskDao : fornece
    EProjectDatabase ..> EditalDao : fornece
    EProjectDatabase ..> DocumentDao : fornece
    EProjectDatabase ..> AttendanceDao : fornece
    EProjectDatabase ..> NotificationDao : fornece
```

### Diagrama de casos de uso

```mermaid
flowchart LR
    visitante["Visitante"]
    usuario["Usuário autenticado"]
    orientador["Orientador / Docente"]
    orientando["Orientando / Bolsista"]
    coordenador["Coordenador"]
    administrador["Administrador"]

    subgraph app["E-Project UFAM"]
        cadastro(["Criar conta"])
        login(["Entrar"])
        demo(["Acessar demonstração"])
        painel(["Consultar painel"])
        projetos(["Criar e acompanhar projetos"])
        tarefas(["Criar, consultar e atualizar tarefas"])
        editais(["Consultar e acompanhar editais"])
        documentos(["Anexar documentos e gerar relatório PDF"])
        presenca(["Registrar presença em reunião"])
        notificacoes(["Consultar notificações"])
        perfil(["Atualizar perfil e preferências"])
        sair(["Encerrar sessão"])
        usuarios(["Consultar usuários e gerenciar papéis"])
        visaoGeral(["Consultar visão geral dos projetos"])
    end

    visitante --> cadastro
    visitante --> login
    visitante --> demo

    usuario --> painel
    usuario --> projetos
    usuario --> tarefas
    usuario --> editais
    usuario --> documentos
    usuario --> presenca
    usuario --> notificacoes
    usuario --> perfil
    usuario --> sair

    orientador -. especialização .-> usuario
    orientando -. especialização .-> usuario
    coordenador -. especialização .-> usuario
    administrador -. especialização .-> usuario

    coordenador --> visaoGeral
    administrador --> visaoGeral
    administrador --> usuarios
```

O acesso a projetos e tarefas é limitado conforme o perfil e a propriedade do projeto. Coordenadores e administradores podem consultar uma visão mais ampla; a gestão de papéis é restrita ao administrador.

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

## Download do APK

[Baixar E-Project.apk](https://github.com/JEAN1ACCELER/eproject-ufam-v2.0/raw/refs/heads/main/downloads/E-Project.apk) · [Arquivo no repositório](./downloads/E-Project.apk)

- Versão: 1.0 (`com.eproject.ufam`), compilada do código atual.
- Este é um APK de depuração assinado com chave debug, indicado para demonstração e testes; não é uma versão de produção da Play Store.
- SHA-256: `49C52E93E33C6E6FF1A84C88576CA90B814D1A1D6E2C1FDF18E012E2C3A834EE`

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
