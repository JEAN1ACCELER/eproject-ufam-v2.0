# Requisitos e modelagem — E-Project UFAM

Documento acadêmico da disciplina **Engenharia de Software B**. Os itens abaixo descrevem o comportamento encontrado no aplicativo Android atual; não representam funcionalidades futuras nem um sistema institucional em produção.

> Neste documento, “diagrama de frequência” foi interpretado como **diagrama de sequência**, por representar a ordem das mensagens trocadas durante um fluxo.

## Requisitos funcionais

| ID | Requisito | Critério observável | Componentes principais |
|---|---|---|---|
| RF01 | Criar conta | Validar nome, e-mail, senha e confirmação; aceitar Termos e Política; CPF e CNS são opcionais, mas validados quando informados. E-mail e identificadores não podem ser duplicados. | `AuthScreens`, `AuthService`, `UserDao` |
| RF02 | Autenticar usuário | Permitir login com e-mail e senha; informar erro de validação ou credenciais inválidas sem revelar se o e-mail existe. | `AuthScreens`, `AuthService`, `PasswordHasher` |
| RF03 | Acessar demonstração | Disponibilizar o acesso demonstrativo oferecido pela tela de login. | `LoginScreen`, `EProjectViewModel`, `AuthService` |
| RF04 | Manter e encerrar sessão | Persistir o identificador do usuário autenticado e permitir encerrar a sessão. | `SessionManager`, `DataStore` |
| RF05 | Consultar painel | Apresentar resumo dos projetos, tarefas, prazos e notificações disponíveis para a conta. | `DashboardScreen`, `EProjectViewModel` |
| RF06 | Gerenciar projetos | Criar, consultar, editar e excluir projetos com título, descrição, categoria, situação, orientação e prazo opcional. | `ProjectService`, `ProjectDao`, `ProjectEntity` |
| RF07 | Pesquisar projetos | Pesquisar por título, descrição ou orientador; filtrar por situação/categoria e ordenar por recentes, prazo ou título. | `ProjectsScreen` |
| RF08 | Gerenciar tarefas | Criar, consultar, editar, atualizar situação e excluir tarefas vinculadas a um projeto existente e acessível. | `TaskService`, `TaskDao`, `TaskEntity` |
| RF09 | Filtrar tarefas | Pesquisar texto e filtrar por situação, projeto, responsável e prazo (atrasadas, próximos sete dias, futuras ou todas). | `TasksScreen` |
| RF10 | Acompanhar editais | Consultar e pesquisar editais, marcar acompanhamento, relacioná-los a projetos e cadastrar editais pela interface. | `EditaisScreen`, `EditalService`, `EditalDao` |
| RF11 | Gerenciar documentos de projeto | Anexar metadados de documento, consultar, excluir, abrir e compartilhar documentos associados a um projeto. | `ProjectDetailScreen`, `DocumentReportService`, `DocumentDao` |
| RF12 | Gerar documentos PDF | Gerar relatório de andamento ou declaração do projeto, incluindo informações relacionadas disponíveis no aplicativo. | `DocumentReportService`, `PdfDocument` |
| RF13 | Registrar presença | Registrar e consultar presenças em reuniões relacionadas a projetos. | `AttendanceService`, `AttendanceDao` |
| RF14 | Consultar notificações | Consultar notificações da conta e marcar uma notificação ou todas como lidas. | `NotificationsScreen`, `NotificationService`, `NotificationDao` |
| RF15 | Manter perfil e senha | Atualizar nome e departamento e alterar a senha mediante validação da senha atual. | `ProfileSettingsScreen`, `AuthService`, `UserDao` |
| RF16 | Personalizar interface | Definir preferência de tema claro/escuro e modo de foco; manter as preferências no dispositivo. | `ProfileSettingsScreen`, `SessionManager` |
| RF17 | Gerenciar papéis | Permitir ao perfil Administrador consultar usuários e alterar seus papéis. | `ProfileSettingsScreen`, `AdminService`, `UserDao` |

## Requisitos não funcionais

| ID | Requisito | Evidência / limite atual |
|---|---|---|
| RNF01 | Persistência local | O banco SQLite é gerenciado pelo Room (`eproject_ufam.db`). A versão atual não implementa sincronização com servidor. |
| RNF02 | Compatibilidade Android | `minSdk = 24`; o projeto compila para Android SDK 36, com nível menor 1 configurado no Gradle. |
| RNF03 | Proteção de credenciais | Senhas são derivadas com PBKDF2-HMAC-SHA256, 120.000 iterações, salt aleatório de 16 bytes e chave de 256 bits. A comparação do hash usa `MessageDigest.isEqual`. |
| RNF04 | Minimização de dados sensíveis | O DTO de usuário não transporta salt nem hash; CPF e CNS são mascarados na representação segura. |
| RNF05 | Integridade dos dados | Room define unicidade para e-mail, CPF e CNS; tarefas, documentos e presenças têm vínculo com projeto e exclusão em cascata. A credencial referencia o e-mail do usuário. |
| RNF06 | Validação de entrada | Cadastro valida formato de e-mail, senha mínima de oito caracteres com letras e números, confirmação, aceite de termos e documentos nacionais quando fornecidos. |
| RNF07 | Limite de anexos | O serviço rejeita anexos acima de 25 MiB. |
| RNF08 | Responsividade das operações | Operações de serviço que acessam o banco ou arquivos são executadas em `Dispatchers.IO`; dados observáveis são expostos por `Flow`/`StateFlow`. |
| RNF09 | Distribuição segura de arquivos | A abertura/compartilhamento do PDF gerado usa Android `FileProvider`, não um caminho de arquivo público direto. |
| RNF10 | Segurança e escopo | Aplicativo acadêmico com armazenamento local; não deve ser tratado como serviço institucional nem usado para dados pessoais reais sem revisão e controles de produção. |

## Diagrama de sequência

Fluxo de autenticação local para um login válido. Em caso de erro de validação ou credenciais incorretas, a tela recebe o erro e a sessão não é iniciada.

```mermaid
sequenceDiagram
    actor Pessoa
    participant Tela as LoginScreen
    participant VM as EProjectViewModel
    participant Auth as AuthService
    participant Val as InputValidators
    participant DAO as UserDao
    participant Hash as PasswordHasher
    participant Sessao as SessionManager

    Pessoa->>Tela: informa e-mail e senha
    Tela->>VM: login(email, senha)
    VM->>Auth: login(email, senha)
    Auth->>Val: validar e-mail e tamanho mínimo
    Val-->>Auth: resultado da validação
    alt dados inválidos
        Auth-->>VM: AuthResult.ValidationError
        VM-->>Tela: exibir erros nos campos
    else dados válidos
        Auth->>DAO: findCredentialByEmail(email)
        Auth->>DAO: findByEmail(email)
        DAO-->>Auth: credencial e usuário
        Auth->>Hash: verifyPassword(senha, salt, hash)
        Hash-->>Auth: válido ou inválido
        alt credenciais válidas
            Auth-->>VM: AuthResult.Success(UserResponseDto)
            VM->>Sessao: saveSession(user.id)
            Sessao-->>VM: sessão persistida
            VM-->>Tela: estado autenticado
        else usuário ou senha inválidos
            Auth-->>VM: AuthResult.Failure(mensagem genérica)
            VM-->>Tela: exibir erro de autenticação
        end
    end
```

## Diagramas de atividades

### Cadastro e autenticação

```mermaid
flowchart TD
    inicio([Início]) --> sessao{Existe sessão válida?}
    sessao -- Sim --> painel[Exibir painel]
    sessao -- Não --> login[Tela de acesso]
    login --> escolha{Ação escolhida}
    escolha -- Entrar --> credenciais[Informar e-mail e senha]
    credenciais --> validacao{Dados válidos?}
    validacao -- Não --> erroLogin[Exibir erro de validação]
    erroLogin --> login
    validacao -- Sim --> autenticar{Credenciais conferem?}
    autenticar -- Não --> erroCredencial[Exibir mensagem genérica]
    erroCredencial --> login
    autenticar -- Sim --> persistirSessao[Persistir ID da sessão]
    persistirSessao --> painel
    escolha -- Criar conta --> cadastro[Preencher dados e aceitar termos]
    cadastro --> validarCadastro{Cadastro válido e sem duplicidade?}
    validarCadastro -- Não --> erroCadastro[Apresentar erros]
    erroCadastro --> cadastro
    validarCadastro -- Sim --> gravarConta[Salvar usuário e credencial derivada]
    gravarConta --> persistirSessao
    escolha -- Demonstração --> contaDemo[Preparar/acessar conta demonstrativa]
    contaDemo --> persistirSessao
    painel --> fim([Fim])
```

### Cadastro de projeto e tarefa

```mermaid
flowchart TD
    inicio([Início]) --> projetos[Consultar projetos]
    projetos --> novoProjeto[Preencher dados do projeto]
    novoProjeto --> validarProjeto{Título e descrição válidos?}
    validarProjeto -- Não --> erroProjeto[Informar erro e manter formulário]
    erroProjeto --> novoProjeto
    validarProjeto -- Sim --> salvarProjeto[Salvar projeto no Room]
    salvarProjeto --> notificarProjeto[Registrar notificação do projeto]
    notificarProjeto --> tarefa{Adicionar tarefa?}
    tarefa -- Não --> fim([Fim])
    tarefa -- Sim --> preencherTarefa[Informar tarefa, responsável e prazo]
    preencherTarefa --> validarAcesso{Projeto existe e é acessível?}
    validarAcesso -- Não --> erroAcesso[Informar vínculo inválido ou acesso negado]
    erroAcesso --> projetos
    validarAcesso -- Sim --> validarTarefa{Título e prazo válidos?}
    validarTarefa -- Não --> erroTarefa[Informar erro]
    erroTarefa --> preencherTarefa
    validarTarefa -- Sim --> salvarTarefa[Salvar tarefa vinculada ao projeto]
    salvarTarefa --> notificarTarefa[Registrar notificação da tarefa]
    notificarTarefa --> fim
```

### Anexar documento ou gerar relatório

```mermaid
flowchart TD
    inicio([Início]) --> detalhe[Abrir detalhes de um projeto]
    detalhe --> acao{Ação}
    acao -- Anexar --> selecionar[Selecionar arquivo e tipo]
    selecionar --> validarArquivo{Arquivo válido e até 25 MiB?}
    validarArquivo -- Não --> erroArquivo[Exibir motivo da rejeição]
    erroArquivo --> selecionar
    validarArquivo -- Sim --> metadados[Salvar metadados no Room]
    metadados --> fim([Fim])
    acao -- Relatório/declaração --> compor[Compor PDF com dados do projeto]
    compor --> salvarPdf[Salvar PDF e metadados localmente]
    salvarPdf --> abrir[Disponibilizar para abrir/compartilhar]
    abrir --> fim
```

## Correspondência entre requisitos e modelo de dados

### Entidades e armazenamento

O banco Room `eproject_ufam.db` contém as tabelas abaixo. As preferências e o identificador da sessão ficam no DataStore e não são tabelas Room.

| Entidade Room | Tabela | Responsabilidade | Requisitos relacionados |
|---|---|---|---|
| `UserEntity` | `users` | Perfil, papel, departamento, aceites e identificadores pessoais. | RF01–RF05, RF15, RF17 |
| `PasswordCredentialEntity` | `passwords` | Salt e hash derivados; referencia usuário pelo e-mail. | RF01, RF02, RF15 |
| `ProjectEntity` | `projects` | Dados do projeto, proprietário, categoria, situação e prazo. | RF05–RF08, RF10–RF13 |
| `TaskEntity` | `tasks` | Tarefa e vínculo obrigatório com projeto, situação, responsável e prazo. | RF05, RF08, RF09, RF11 |
| `EditalEntity` | `editais` | Código, origem, prazos, situação, acompanhamento e vínculo opcional a projeto. | RF05, RF10 |
| `ProjectDocumentEntity` | `documents` | Metadados e URI de documento associado ao projeto. | RF11, RF12 |
| `MeetingAttendanceEntity` | `attendances` | Registro de presença e pauta de reunião associada ao projeto. | RF05, RF12 |
| `AppNotificationEntity` | `notifications` | Mensagem, categoria, usuário destinatário e situação de leitura. | RF05, RF14 |
| `SessionManager` / DataStore | `eproject_prefs` | ID de sessão e preferências de tema e foco. | RF04, RF16 |

### Diagrama ER do armazenamento local

```mermaid
erDiagram
    USER ||--|| PASSWORD_CREDENTIAL : "email"
    USER ||--o{ PROJECT : "ownerId"
    PROJECT ||--o{ TASK : "projectId"
    PROJECT ||--o{ PROJECT_DOCUMENT : "projectId"
    PROJECT ||--o{ MEETING_ATTENDANCE : "projectId"
    PROJECT o|--o{ EDITAL : "linkedProjectId (associação lógica)"
    USER ||..o{ APP_NOTIFICATION : "userId (associação lógica)"

    USER {
        Long id PK
        String email UK
        String name
        UserRole role
        String department
    }
    PASSWORD_CREDENTIAL {
        String email PK, FK
        String saltHex
        String passwordHashHex
    }
    PROJECT {
        Long id PK
        Long ownerId FK
        String title
        ProjectCategory category
        ProjectStatus status
        Long targetDeadline
    }
    TASK {
        Long id PK
        Long projectId FK
        String title
        TaskStatus status
        TaskPriority priority
        Long dueDate
    }
    EDITAL {
        Long id PK
        String code
        String title
        EditalStatus status
        Boolean isFollowed
        Long linkedProjectId
    }
    PROJECT_DOCUMENT {
        Long id PK
        Long projectId FK
        Long authorId
        String fileName
        DocumentType docType
        String uriString
    }
    MEETING_ATTENDANCE {
        Long id PK
        Long projectId FK
        Long userId
        String participantName
        String meetingTopic
        Long meetingDate
    }
    APP_NOTIFICATION {
        Long id PK
        Long userId
        String title
        NotificationCategory category
        Boolean isRead
    }
```

**Observações de integridade:** `ownerId` de projeto, `projectId` de tarefa/documento/presença e `email` da credencial são chaves estrangeiras definidas no Room. A exclusão do projeto remove em cascata tarefas, documentos e presenças. `linkedProjectId` em edital e `userId` em notificação/presença são campos de associação lógica no esquema atual, sem chave estrangeira declarada. O modelo não contém tabelas próprias para participantes de projeto; o responsável pela tarefa e o participante da presença são registrados como nomes.

## Rastreabilidade entre requisitos, dados e serviços

| Requisitos | Dados lidos/gravados | Serviço ou camada responsável |
|---|---|---|
| RF01–RF04, RF15 | `users`, `passwords`, DataStore | `AuthService`, `SessionManager` |
| RF05 | `projects`, `tasks`, `editais`, `notifications` | `EProjectViewModel`, DAOs observáveis |
| RF06–RF07 | `users`, `projects` | `ProjectService`, `ProjectDao` |
| RF08–RF09 | `projects`, `tasks` | `TaskService`, `TaskDao`, filtros de `TasksScreen` |
| RF10 | `editais`, `projects` | `EditalService`, `EditalDao` |
| RF11–RF12 | `projects`, `tasks`, `documents`, `attendances` | `DocumentReportService`, `DocumentDao` |
| RF13 | `projects`, `attendances` | `AttendanceService`, `AttendanceDao` |
| RF14 | `notifications` | `NotificationService`, `NotificationDao` |
| RF16 | DataStore (`dark_mode`, `focus_mode`) | `SessionManager`, tema Compose |
| RF17 | `users` | `AdminService`, `UserDao` |

## Limitações do escopo atual

- Não há API remota nem sincronização de dados entre dispositivos.
- A associação de edital com projeto é armazenada como ID, sem chave estrangeira Room.
- Presenças e notificações guardam IDs de usuário sem chave estrangeira para `users`.
- O gerenciamento de usuários é local ao aplicativo e não equivale a uma administração institucional.
- As telas e dados de demonstração servem para avaliação acadêmica; não substituem fluxos oficiais da UFAM.
