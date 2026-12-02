# 3. Diagramas UML

Este documento descreve os fluxos e a estrutura implementados no E-Project UFAM para o trabalho de Engenharia de Software B. O aplicativo é Android nativo, usa Kotlin e persiste os dados localmente. Os diagramas não representam uma API ou um backend remoto.

## 3.1. Diagramas de Casos de Uso

O diagrama a seguir apresenta as principais interações com o sistema. As ações de gerenciamento de projeto e tarefa dependem da autorização validada pelos serviços e da propriedade do projeto. Perfis Coordenador e Administrador consultam projetos em escopo amplo; a edição de projeto é permitida ao proprietário ou ao Administrador. A alteração de papel é exclusiva da interface de Administrador.

```mermaid
flowchart LR
    visitante["Ator: Visitante"]
    pessoa["Ator: Usuário autenticado"]
    orientador["Ator: Orientador / Docente"]
    orientando["Ator: Orientando / Bolsista"]
    coordenador["Ator: Coordenador"]
    administrador["Ator: Administrador"]

    subgraph eproject["Sistema E-Project UFAM"]
        ucCadastro(["Criar conta"])
        ucEntrar(["Autenticar-se"])
        ucDemo(["Acessar demonstração"])
        ucPainel(["Consultar painel"])
        ucProjetos(["Consultar e pesquisar projetos"])
        ucCriarProjeto(["Cadastrar projeto"])
        ucEditarProjeto(["Editar ou excluir projeto"])
        ucTarefas(["Gerenciar tarefas"])
        ucFiltrar(["Pesquisar e filtrar tarefas"])
        ucEditais(["Consultar e acompanhar editais"])
        ucCadastrarEdital(["Cadastrar edital"])
        ucVincularEdital(["Vincular edital a projeto"])
        ucFiltrarEditais(["Pesquisar e filtrar editais"])
        ucDocumentos(["Anexar e gerenciar documentos"])
        ucPdf(["Gerar relatório ou declaração PDF"])
        ucPresenca(["Registrar presença em reunião"])
        ucNotificacoes(["Consultar notificações"])
        ucPerfil(["Atualizar perfil e senha"])
        ucPreferencias(["Alterar tema e modo de foco"])
        ucSair(["Encerrar sessão"])
        ucUsuarios(["Consultar usuários e alterar papéis"])
    end

    visitante --> ucCadastro
    visitante --> ucEntrar
    visitante --> ucDemo

    pessoa --> ucPainel
    pessoa --> ucProjetos
    pessoa --> ucCriarProjeto
    pessoa --> ucTarefas
    pessoa --> ucFiltrar
    pessoa --> ucEditais
    pessoa --> ucCadastrarEdital
    pessoa --> ucVincularEdital
    pessoa --> ucFiltrarEditais
    pessoa --> ucDocumentos
    pessoa --> ucPdf
    pessoa --> ucPresenca
    pessoa --> ucNotificacoes
    pessoa --> ucPerfil
    pessoa --> ucPreferencias
    pessoa --> ucSair

    orientador -. "especializa" .-> pessoa
    orientando -. "especializa" .-> pessoa
    coordenador -. "especializa" .-> pessoa
    administrador -. "especializa" .-> pessoa

    pessoa --> ucEditarProjeto
    administrador --> ucUsuarios
```

## 3.2. Especificação dos Casos de Uso

### UC01 — Criar conta

| Campo | Especificação |
|---|---|
| Ator principal | Visitante |
| Objetivo | Registrar uma conta local para utilizar o aplicativo. |
| Pré-condições | Aplicativo aberto na tela de autenticação; visitante ainda não autenticado. |
| Gatilho | Visitante seleciona “Criar conta”. |
| Fluxo principal | 1. O sistema apresenta o formulário. 2. O visitante informa nome, e-mail, senha, confirmação e papel; CPF/CNS são opcionais. 3. Aceita Termos e Política de Privacidade. 4. O sistema valida os campos e verifica duplicidade de e-mail/CPF/CNS. 5. Deriva a credencial com salt e PBKDF2. 6. Persiste usuário e credencial em uma transação. 7. Cria a sessão e apresenta o estado autenticado. |
| Alternativas e exceções | A1. Dados inválidos: exibe erros por campo e mantém o formulário. A2. E-mail/CPF/CNS já cadastrado: informa conflito e não cria a conta. A3. Falha de persistência: apresenta falha de cadastro, sem iniciar sessão. |
| Pós-condições | Conta persistida localmente e sessão iniciada somente após sucesso. |
| Regras relacionadas | RF01, RF04; RNF03–RNF06. |

### UC02 — Autenticar usuário

| Campo | Especificação |
|---|---|
| Ator principal | Visitante com conta local. |
| Objetivo | Acessar a área autenticada do aplicativo. |
| Pré-condições | Conta previamente cadastrada no dispositivo. |
| Gatilho | Visitante informa e-mail e senha e seleciona “Entrar”. |
| Fluxo principal | 1. A tela envia as credenciais ao `EProjectViewModel`. 2. `AuthService` valida formato do e-mail e comprimento mínimo da senha. 3. Busca usuário e credencial no Room. 4. Verifica a senha contra hash e salt armazenados. 5. Retorna DTO seguro. 6. `SessionManager` persiste o ID do usuário. 7. A interface observa a sessão e apresenta o painel. |
| Alternativas e exceções | A1. Entrada inválida: exibe erros de validação. A2. Usuário inexistente ou senha incorreta: apresenta a mesma mensagem genérica. A3. Erro de leitura do banco: informa falha de autenticação. |
| Pós-condições | Em sucesso, sessão local ativa; em falha, permanece na tela de autenticação. |
| Regras relacionadas | RF02, RF04; RNF03, RNF04, RNF06. |

### UC03 — Gerenciar projeto

| Campo | Especificação |
|---|---|
| Ator principal | Usuário autenticado. |
| Objetivo | Criar e acompanhar um projeto acadêmico. |
| Pré-condições | Sessão local autenticada. |
| Gatilho | Usuário abre Projetos ou escolhe criar projeto no painel. |
| Fluxo principal | 1. O serviço carrega projetos de acordo com o papel: proprietário para Orientador/Orientando; visão ampla para Coordenador/Administrador. 2. Usuário pode pesquisar, filtrar e ordenar a lista. 3. Para criar, informa título, descrição, categoria, situação e dados opcionais. 4. O serviço valida título e descrição. 5. Cria o projeto com `ownerId` igual ao usuário autenticado. 6. Room persiste o projeto e o serviço registra uma notificação. 7. A lista observável é atualizada. |
| Alternativas e exceções | A1. Título ou descrição inválidos: serviço devolve erro. A2. Para editar/excluir, o sistema permite ao proprietário ou Administrador; outros recebem erro de permissão. A3. Falha de persistência: informa erro e não apresenta confirmação de sucesso. |
| Pós-condições | Projeto localmente persistido ou alterado; tarefas, documentos e presenças relacionadas são removidas em cascata quando o projeto é excluído. |
| Regras relacionadas | RF05–RF07; RNF01, RNF05, RNF08. |

### UC04 — Gerenciar tarefa

| Campo | Especificação |
|---|---|
| Ator principal | Usuário autenticado com acesso ao projeto. |
| Objetivo | Organizar uma atividade e seu prazo dentro de um projeto. |
| Pré-condições | Sessão ativa e projeto existente. |
| Gatilho | Usuário seleciona “Adicionar tarefa” no projeto ou na lista de tarefas. |
| Fluxo principal | 1. Usuário informa título, descrição, responsável, prioridade, situação e prazo. 2. `TaskService` localiza o projeto. 3. Valida acesso do usuário ao projeto, título e prazo. 4. Salva tarefa com `projectId`. 5. Registra notificação. 6. As listas observáveis são atualizadas; usuário pode pesquisar e filtrar tarefas. |
| Alternativas e exceções | A1. Projeto inexistente ou inacessível: rejeita a operação. A2. Título inválido ou prazo não positivo: devolve erro de validação. A3. Ao editar/remover, verifica propriedade do projeto ou papel Administrador; mudança de situação também admite Coordenador. |
| Pós-condições | Tarefa persistida e associada a um projeto válido. |
| Regras relacionadas | RF08, RF09; RNF05, RNF06, RNF08. |

### UC05 — Anexar documento ou gerar PDF

| Campo | Especificação |
|---|---|
| Ator principal | Usuário autenticado com acesso aos detalhes do projeto. |
| Objetivo | Manter documentos relacionados ao projeto ou produzir um relatório/declaração. |
| Pré-condições | Projeto existente e tela de detalhes aberta. |
| Gatilho | Usuário seleciona anexar documento, gerar relatório ou gerar declaração. |
| Fluxo principal | 1. Para anexar, seleciona um arquivo e informa tipo. 2. O sistema valida nome, URI e tamanho máximo de 25 MiB. 3. Persiste os metadados do documento e sua URI. 4. Para relatório, o serviço reúne projeto, tarefas e presenças disponíveis. 5. Gera PDF no armazenamento privado do app e registra seus metadados. 6. Disponibiliza a URI via `FileProvider` para abrir ou compartilhar. |
| Alternativas e exceções | A1. Arquivo inválido ou superior ao limite: operação recusada com mensagem. A2. Erro ao gravar arquivo/metadados: informa falha. A3. Sem aplicativo externo para abrir/compartilhar: informa que o arquivo permanece salvo localmente. |
| Pós-condições | Metadados do anexo ou PDF ficam associados ao projeto, se a operação concluir com sucesso. |
| Regras relacionadas | RF11, RF12; RNF07, RNF09. |

### UC06 — Administrar papéis

| Campo | Especificação |
|---|---|
| Ator principal | Administrador. |
| Objetivo | Consultar contas locais e atualizar o papel de uma conta. |
| Pré-condições | Sessão autenticada com papel `ADMINISTRADOR`. |
| Gatilho | Administrador abre a área de gerenciamento de papéis no perfil. |
| Fluxo principal | 1. ViewModel consulta `AdminService` apenas para o Administrador. 2. O serviço observa usuários e converte para DTO seguro. 3. Administrador escolhe um papel para uma conta. 4. `UserDao` atualiza o papel no Room. 5. Fluxo observável atualiza a tela. |
| Alternativas e exceções | A1. Usuário sem papel Administrador não recebe a lista de contas nem a ação de gerenciamento na interface. |
| Pós-condições | Papel da conta atualizado no banco local. |
| Regras relacionadas | RF17; RNF01, RNF04. |

### UC07 — Consultar, acompanhar e cadastrar edital

| Campo | Especificação |
|---|---|
| Ator principal | Usuário autenticado. |
| Objetivo | Encontrar oportunidades acadêmicas, acompanhar editais ou registrar um edital no catálogo local. |
| Pré-condições | Sessão autenticada e tela “Editais” aberta. |
| Gatilho | Usuário abre “Editais”, altera filtros, acompanha/vincula um edital ou seleciona o botão de cadastro. |
| Fluxo principal — consulta | 1. O sistema apresenta os editais locais ordenados pelo prazo. 2. Usuário pesquisa por título, código ou área e filtra por origem, situação ou acompanhados. 3. Pode alternar o acompanhamento de um edital ou associá-lo a um projeto disponível. |
| Fluxo alternativo — cadastro | 1. Usuário abre “Cadastrar edital”. 2. Informa código e título; seleciona origem e situação; informa área temática, prazo e resumo. 3. `EditalService` exige código com pelo menos 3 caracteres e título com pelo menos 5. 4. O serviço normaliza código/origem, aplica valores padrão aos campos opcionais e salva no Room. 5. A lista observável apresenta o edital. |
| Alternativas e exceções | A1. Código ou título abaixo do tamanho mínimo: não grava e informa validação. A2. Falha de banco: informa que não foi possível cadastrar. |
| Pós-condições | Acompanhamento/vínculo atualizado ou edital adicionado ao catálogo local. |
| Regras relacionadas | RF10; RNF01, RNF08. |

### UC08 — Consultar perfil e configurar preferências

| Campo | Especificação |
|---|---|
| Ator principal | Usuário autenticado. |
| Objetivo | Consultar dados e indicadores da conta, atualizar perfil/credencial e ajustar aparência. |
| Pré-condições | Sessão local ativa. |
| Gatilho | Usuário seleciona “Perfil”. |
| Fluxo principal | 1. O sistema apresenta nome, e-mail, papel, unidade, data de cadastro e totais de projetos/tarefas. 2. O usuário pode alterar nome/departamento ou iniciar a troca de senha informando senha atual, nova senha e confirmação. 3. Pode selecionar tema do sistema/claro/escuro e ativar/desativar o modo de foco de alto contraste. 4. O `SessionManager` persiste preferências no DataStore. |
| Alternativas e exceções | A1. Dados de perfil inválidos ou senha atual incorreta: apresenta erro. A2. Administrador também pode abrir gerenciamento de papéis (UC06). A3. Selecionar “Sair” encerra a sessão local. |
| Pós-condições | Alterações válidas persistidas; preferências aplicadas à interface; sessão encerrada se solicitado. |
| Regras relacionadas | RF04, RF15–RF17; RNF03, RNF04. |

## 3.3. Diagramas de Sequência

### Autenticação local

```mermaid
sequenceDiagram
    actor Visitante
    participant UI as LoginScreen
    participant VM as EProjectViewModel
    participant Auth as AuthService
    participant Val as InputValidators
    participant DAO as UserDao
    participant Hash as PasswordHasher
    participant Sessao as SessionManager

    Visitante->>UI: informa e-mail e senha
    UI->>VM: login(email, senha)
    VM->>Auth: login(email, senha)
    Auth->>Val: validar e-mail e tamanho da senha
    Val-->>Auth: resultado
    alt entrada inválida
        Auth-->>VM: ValidationError
        VM-->>UI: erros de campo
    else entrada válida
        Auth->>DAO: buscar credencial e usuário
        DAO-->>Auth: dados locais
        Auth->>Hash: verifyPassword(senha, salt, hash)
        Hash-->>Auth: válido ou inválido
        alt credenciais válidas
            Auth-->>VM: Success(UserResponseDto)
            VM->>Sessao: saveSession(user.id)
            Sessao-->>VM: sessão persistida
            VM-->>UI: atualizar estado para autenticado
        else usuário ausente ou senha incorreta
            Auth-->>VM: Failure(mensagem genérica)
            VM-->>UI: exibir mensagem de erro
        end
    end
```

### Cadastro de tarefa em projeto

```mermaid
sequenceDiagram
    actor Usuario
    participant UI as ProjectDetailScreen
    participant VM as EProjectViewModel
    participant Service as TaskService
    participant ProjectDAO as ProjectDao
    participant TaskDAO as TaskDao
    participant NotifDAO as NotificationDao

    Usuario->>UI: informa dados da tarefa
    UI->>VM: createTask(projectId, dados)
    VM->>Service: createTask(user, projectId, dados)
    Service->>ProjectDAO: findById(projectId)
    ProjectDAO-->>Service: projeto ou null
    Service->>Service: verificar acesso, título e prazo
    alt projeto ausente ou sem acesso
        Service-->>VM: OperationResult.Error
        VM-->>UI: apresentar motivo
    else dados válidos e acesso autorizado
        Service->>TaskDAO: insertTask(TaskEntity)
        TaskDAO-->>Service: taskId
        Service->>NotifDAO: insertNotification (quando configurado)
        Service-->>VM: OperationResult.Success
        VM-->>UI: confirmar criação
        TaskDAO-->>UI: Flow emite lista atualizada
    end
```

### Geração e compartilhamento de PDF

```mermaid
sequenceDiagram
    actor Usuario
    participant UI as ProjectDetailScreen
    participant VM as EProjectViewModel
    participant Service as DocumentReportService
    participant DAO as DocumentDao
    participant FS as Armazenamento privado
    participant FP as FileProvider
    participant AppExterna as Visualizador ou compartilhador Android

    Usuario->>UI: solicita relatório ou declaração
    UI->>VM: generatePdfReport(project, tipo)
    VM->>Service: generateProjectPdfReport(user, project, tarefas, presenças)
    Service->>FS: criar PDF no diretório privado
    FS-->>Service: arquivo gerado
    Service->>FP: obter URI compartilhável
    FP-->>Service: content URI
    Service->>DAO: inserir metadados do documento
    DAO-->>Service: documento persistido
    Service-->>VM: Success(documento)
    VM-->>UI: evento OpenDocumentUri ou ShareDocumentUri
    UI->>AppExterna: abrir/compartilhar URI com permissão de leitura
```

### Cadastro de edital

```mermaid
sequenceDiagram
    actor Usuario
    participant UI as EditaisScreen
    participant VM as EProjectViewModel
    participant Service as EditalService
    participant DAO as EditalDao

    Usuario->>UI: preenche código, título, origem, área, prazo, situação e resumo
    UI->>VM: createEdital(dados)
    VM->>Service: createEdital(dados)
    Service->>Service: validar código >= 3 e título >= 5
    alt dados inválidos
        Service-->>VM: OperationResult.Error
        VM-->>UI: apresentar mensagem de validação
    else dados válidos
        Service->>Service: normalizar código/origem e aplicar padrões opcionais
        Service->>DAO: insertEdital(EditalEntity)
        DAO-->>Service: editalId
        Service-->>VM: OperationResult.Success
        VM-->>UI: confirmar cadastro
        DAO-->>UI: Flow emite lista atualizada
    end
```

## 3.4. Diagramas de Atividades

### Cadastro e autenticação

```mermaid
flowchart TD
    inicio([Início]) --> sessao{Sessão persistida?}
    sessao -- Sim --> observar[Observar usuário no Room]
    observar --> valido{Usuário ainda existe?}
    valido -- Sim --> painel[Exibir área autenticada]
    valido -- Não --> limpar[Tratar como não autenticado]
    sessao -- Não --> login[Tela de autenticação]
    limpar --> login
    login --> acao{Escolher ação}
    acao -- Login --> cred[Informar e-mail e senha]
    cred --> validar{Entrada válida?}
    validar -- Não --> erro[Exibir erro de validação]
    erro --> login
    validar -- Sim --> verificar{Credenciais conferem?}
    verificar -- Não --> negado[Exibir mensagem genérica]
    negado --> login
    verificar -- Sim --> gravarSessao[Persistir ID da conta]
    gravarSessao --> painel
    acao -- Cadastro --> formulario[Preencher conta e aceitar termos]
    formulario --> validarConta{Dados válidos e únicos?}
    validarConta -- Não --> errosCadastro[Mostrar erros]
    errosCadastro --> formulario
    validarConta -- Sim --> hash[Derivar credencial]
    hash --> salvar[Salvar usuário e credencial em transação]
    salvar --> gravarSessao
    acao -- Demonstração --> demo[Acessar/preparar conta demonstrativa]
    demo --> gravarSessao
    painel --> fim([Fim])
```

### Criar projeto e tarefa

```mermaid
flowchart TD
    inicio([Início]) --> abrir[Autenticado: abrir projetos]
    abrir --> formularioProjeto[Preencher projeto]
    formularioProjeto --> validarProjeto{Título e descrição válidos?}
    validarProjeto -- Não --> erroProjeto[Exibir validação]
    erroProjeto --> formularioProjeto
    validarProjeto -- Sim --> criarProjeto[Persistir projeto com proprietário]
    criarProjeto --> notificarProjeto[Registrar notificação]
    notificarProjeto --> decisao{Criar tarefa agora?}
    decisao -- Não --> atualizarLista[Atualizar lista observável]
    decisao -- Sim --> formularioTarefa[Preencher tarefa e prazo]
    formularioTarefa --> buscarProjeto[Consultar projeto associado]
    buscarProjeto --> acesso{Projeto existe e usuário tem acesso?}
    acesso -- Não --> erroAcesso[Recusar operação e informar motivo]
    erroAcesso --> atualizarLista
    acesso -- Sim --> validarTarefa{Título e prazo válidos?}
    validarTarefa -- Não --> erroTarefa[Exibir validação]
    erroTarefa --> formularioTarefa
    validarTarefa -- Sim --> salvarTarefa[Persistir tarefa vinculada]
    salvarTarefa --> notificarTarefa[Registrar notificação]
    notificarTarefa --> atualizarLista
    atualizarLista --> fim([Fim])
```

### Gerar relatório ou declaração

```mermaid
flowchart TD
    inicio([Início]) --> projeto[Abrir detalhes do projeto]
    projeto --> selecionar{Escolher operação}
    selecionar -- Anexar --> selecionarArquivo[Selecionar arquivo e tipo]
    selecionarArquivo --> validarArquivo{Nome e URI válidos?}
    validarArquivo -- Não --> erroAnexo[Exibir erro]
    erroAnexo --> selecionarArquivo
    validarArquivo -- Sim --> limite{Tamanho até 25 MiB?}
    limite -- Não --> rejeitar[Recusar anexo]
    limite -- Sim --> persistirMeta[Persistir metadados do anexo]
    rejeitar --> fim([Fim])
    persistirMeta --> fim
    selecionar -- Gerar PDF --> reunir[Reunir projeto, tarefas e presenças]
    reunir --> gerar[Gerar arquivo no diretório privado]
    gerar --> gerarURI[Obter URI via FileProvider]
    gerarURI --> persistirPDF[Persistir metadados do PDF]
    persistirPDF --> disponibilizar[Emitir evento para abrir ou compartilhar]
    disponibilizar --> fim
```

### Acompanhar ou cadastrar edital

```mermaid
flowchart TD
    inicio([Início]) --> central[Abrir Central de Editais]
    central --> acao{Ação}
    acao -- Consultar --> pesquisar[Pesquisar por título, código ou área]
    pesquisar --> filtrar[Filtrar por origem, situação ou acompanhados]
    filtrar --> card[Selecionar edital]
    card --> opcao{Operação no edital}
    opcao -- Acompanhar --> alternar[Alternar estado acompanhado]
    opcao -- Associar --> escolher[Escolher projeto]
    escolher --> vincular[Persistir vínculo lógico com projeto]
    alternar --> lista[Atualizar lista observável]
    vincular --> lista
    acao -- Cadastrar --> formulario[Informar dados do edital]
    formulario -->     validar{Código com 3 caracteres ou mais e título com 5 ou mais?}
    validar -- Não --> erro[Exibir erro e manter formulário]
    erro --> formulario
    validar -- Sim --> normalizar[Normalizar e aplicar valores padrão]
    normalizar --> salvar[Salvar edital no Room]
    salvar --> lista
    lista --> fim([Fim])
```

## 3.5. Diagrama de Classes

O diagrama combina classes de domínio/persistência e as dependências principais entre ViewModel, serviços, DAOs e banco local. Os relacionamentos marcados como “lógicos” usam IDs simples, sem chave estrangeira Room no esquema atual.

```mermaid
classDiagram
    direction TB

    class UserEntity {
        +Long id
        +String name
        +String email
        +String cpf
        +String cns
        +UserRole role
        +String department
    }
    class PasswordCredentialEntity {
        +String email
        +String saltHex
        +String passwordHashHex
    }
    class UserResponseDto {
        +Long id
        +String name
        +String email
        +String cpfMasked
        +String cnsMasked
        +UserRole role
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
    class EProjectViewModel {
        +StateFlow sessionState
        +StateFlow projects
        +StateFlow tasks
        +login(email, password)
        +createProject(...)
        +createTask(...)
    }
    class AuthService
    class ProjectService
    class TaskService
    class EditalService
    class DocumentReportService
    class AttendanceService
    class NotificationService
    class AdminService
    class SessionManager
    class EProjectDatabase {
        +getInstance(context)
        +userDao()
        +projectDao()
        +taskDao()
        +editalDao()
        +documentDao()
        +attendanceDao()
        +notificationDao()
    }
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
    class TaskStatus {
        <<enumeration>>
        PENDENTE
        EM_ANDAMENTO
        CONCLUIDA
        CANCELADA
    }

    UserEntity "1" --> "1" PasswordCredentialEntity : FK email
    UserEntity "1" --> "0..*" ProjectEntity : FK ownerId
    ProjectEntity "1" *-- "0..*" TaskEntity : FK projectId
    ProjectEntity "1" *-- "0..*" ProjectDocumentEntity : FK projectId
    ProjectEntity "1" *-- "0..*" MeetingAttendanceEntity : FK projectId
    EditalEntity "0..*" --> "0..1" ProjectEntity : linkedProjectId logico
    UserEntity ..> AppNotificationEntity : userId logico
    UserEntity ..> UserResponseDto : conversao segura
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
    EProjectViewModel --> SessionManager

    AuthService --> UserDao
    AuthService --> NotificationDao
    ProjectService --> ProjectDao
    ProjectService --> NotificationDao
    TaskService --> ProjectDao
    TaskService --> TaskDao
    TaskService --> NotificationDao
    EditalService --> EditalDao
    DocumentReportService --> DocumentDao
    DocumentReportService --> NotificationDao
    AttendanceService --> AttendanceDao
    NotificationService --> NotificationDao
    AdminService --> UserDao
    EProjectDatabase ..> UserDao : cria
    EProjectDatabase ..> ProjectDao : cria
    EProjectDatabase ..> TaskDao : cria
    EProjectDatabase ..> EditalDao : cria
    EProjectDatabase ..> DocumentDao : cria
    EProjectDatabase ..> AttendanceDao : cria
    EProjectDatabase ..> NotificationDao : cria
```

# 4. Arquitetura

## 4.1. Estilo arquitetural

O aplicativo segue uma arquitetura Android em camadas, com **Jetpack Compose + MVVM** na apresentação e persistência local baseada em **Room/SQLite**. A lógica de aplicação é organizada em serviços de domínio/aplicação que coordenam validações, permissões e DAOs. Não há servidor, API REST ou sincronização remota nesta versão.

```mermaid
flowchart TB
    subgraph apresentacao["Apresentação — Jetpack Compose"]
        atividade["MainActivity / navegação"]
        telas["Telas e componentes Compose"]
    end

    subgraph estado["Apresentação e estado — MVVM"]
        vm["EProjectViewModel"]
        estadoFluxo["StateFlow / SharedFlow"]
    end

    subgraph aplicacao["Serviços da aplicação"]
        auth["AuthService"]
        projeto["ProjectService"]
        tarefa["TaskService"]
        workspace["Edital, documento, presença, notificação e admin services"]
        validacao["Validadores e PasswordHasher"]
    end

    subgraph persistencia["Persistência local"]
        daos["DAOs Room"]
        room["EProjectDatabase"]
        sqlite[("SQLite: eproject_ufam.db")]
        prefs["SessionManager / DataStore"]
    end

    sistema["Android OS: intents, SAF e FileProvider"]

    atividade --> telas
    telas <--> estadoFluxo
    estadoFluxo <--> vm
    vm --> auth
    vm --> projeto
    vm --> tarefa
    vm --> workspace
    auth --> validacao
    auth --> daos
    projeto --> daos
    tarefa --> daos
    workspace --> daos
    daos --> room
    room --> sqlite
    vm <--> prefs
    telas --> sistema
    workspace --> sistema
```

## 4.2. Responsabilidades e fluxo de dados

| Camada | Responsabilidade | Elementos implementados |
|---|---|---|
| Interface | Navegação, formulários, listas, filtros e apresentação do estado. | `MainActivity`, telas e componentes Compose. |
| Estado/apresentação | Orquestrar eventos da UI, expor estado observável e selecionar dados conforme usuário/sessão. | `EProjectViewModel`, `StateFlow`, `SharedFlow`, `SessionUiState`. |
| Serviços | Validar operações, aplicar regras de acesso, coordenar DAOs, gerar PDF e retornar resultados. | `AuthService`, `ProjectService`, `TaskService`, serviços em `WorkspaceServices.kt`. |
| Segurança/domínio | Validar e normalizar entradas, derivar credenciais, representar estados e DTOs. | `InputValidators`, `PasswordHasher`, modelos e enums. |
| Acesso a dados | Consultas e alterações SQL tipadas, fluxos reativos e transações. | Interfaces Room `UserDao`, `ProjectDao`, `TaskDao` e demais DAOs. |
| Persistência | Banco relacional local e preferências não relacionais simples. | `EProjectDatabase`/SQLite e `SessionManager`/DataStore. |
| Integração Android | Seleção/abertura/compartilhamento de documentos com permissões apropriadas. | Storage Access Framework, intents e `FileProvider`. |

Fluxo de leitura: Room/DataStore emite dados por `Flow`; o ViewModel os combina em `StateFlow`; Compose observa o estado e redesenha a interface. Fluxo de escrita: evento da tela → ViewModel → serviço → validação/regra de acesso → DAO → Room; o resultado é apresentado por estado ou `UiEvent`.

## 4.3. Composição de dependências

O `EProjectViewModel.Factory` cria/obtém a instância de `EProjectDatabase`, os DAOs e serviços, e injeta essas dependências no ViewModel. A fábrica é usada por `MainActivity` com a integração de ViewModel do Compose. Não há container de injeção como Hilt/Dagger/Koin no projeto.

## 4.4. Persistência, limites e qualidade

- Room/SQLite armazena usuários, credenciais derivadas, projetos, tarefas, editais, documentos, presenças e notificações.
- DataStore armazena ID da sessão e preferências de tema/modo de foco.
- Os serviços usam `Dispatchers.IO` para operações de banco e arquivos; os DAOs de leitura publicam `Flow`.
- Chaves estrangeiras e cascatas são aplicadas às relações declaradas em `Entities.kt`; campos como `linkedProjectId` são associações por ID sem FK declarada.
- O banco é local ao dispositivo. Backup remoto, sincronização, API institucional e compartilhamento multiusuário não fazem parte da arquitetura atual.

# 5. Padrões de Projeto

| Padrão | Aplicação no projeto | Benefício / observação |
|---|---|---|
| **MVVM (Model–View–ViewModel)** | Telas Compose observam estado do `EProjectViewModel`; o ViewModel coordena ações e serviços sem colocar as regras principais nas telas. | Separa apresentação e estado da lógica de operação; `StateFlow` permite atualização reativa. |
| **DAO (Data Access Object)** | Interfaces Room (`UserDao`, `ProjectDao`, `TaskDao` e demais) encapsulam consultas, inserts, updates e deletes. | Isola SQL/acesso ao banco dos serviços e permite que Room gere a implementação. |
| **Observer / fluxo reativo** | DAOs emitem `Flow`; o ViewModel combina e converte os fluxos em `StateFlow`; Compose coleta com `collectAsStateWithLifecycle`. | Alterações persistidas atualizam as telas observadoras sem polling manual. |
| **Singleton** | `EProjectDatabase.getInstance()` mantém uma instância `@Volatile` do banco, criada dentro de `synchronized`. | Evita múltiplas instâncias concorrentes do banco no processo do app. |
| **DTO (Data Transfer Object)** | `UserResponseDto` é criado de `UserEntity` por `toSafeDto()` e omite salt/hash; CPF/CNS são mascarados. | Define uma representação segura para circular entre autenticação, ViewModel e UI. |
| **Factory** | `EProjectViewModel.Factory` implementa `ViewModelProvider.Factory` e constrói o ViewModel com seus serviços e DAOs. | Centraliza a composição manual das dependências necessárias ao ViewModel. |
| **Service Layer** *(organização arquitetural)* | `AuthService`, `ProjectService`, `TaskService` e serviços de workspace concentram validações e coordenação de operações. | Mantém regras de aplicação fora das telas e dos DAOs; não é uma camada Repository. |

## 5.1. Padrões não adotados explicitamente

- **Repository:** não existe uma abstração Repository entre serviços e DAOs; os serviços recebem DAOs diretamente. Portanto, a documentação não classifica esse projeto como implementação do Repository Pattern.
- **Injeção automática de dependências:** não há Hilt, Dagger ou Koin; a composição ocorre manualmente em `EProjectViewModel.Factory`.
- **Clean Architecture completa:** existem separações úteis entre UI, serviços e persistência, mas entidades Room são usadas diretamente por fluxos de UI/serviços em vários pontos; não há módulos independentes de domínio e infraestrutura.

Esses padrões e limites descrevem a implementação atual, não recomendam que todos sejam adotados em versões futuras.

# 6. Prototipação das Telas

As imagens a seguir documentam os protótipos visuais recebidos para o E-Project UFAM. Elas mostram a navegação inferior, o tema escuro, cartões, filtros e formulários. Os arquivos foram incluídos sem alteração em `docs/images/prototipos/`; nomes e dados que aparecem nas capturas são conteúdo demonstrativo.

## 6.1. Painel inicial

Apresenta saudação contextual à UFAM/ICET, atalhos para novo projeto e editais, alerta de prazo, indicadores de andamento e projetos recentes. A navegação inferior leva às áreas de início, projetos, tarefas, editais e perfil.

![Protótipo do painel inicial](./images/prototipos/01-painel.jpeg)

## 6.2. Projetos acadêmicos

Lista projetos em cartões com categoria, situação, descrição, progresso, prazo, orientação e referência de edital. Oferece busca por título/descrição/orientador, filtros por situação e categoria, ordenação e botão para criar projeto.

![Protótipo da lista de projetos](./images/prototipos/02-projetos.jpeg)

## 6.3. Tarefas e entregas

Reúne tarefas com projeto, estado, prioridade, responsável, descrição e prazo. Os filtros permitem pesquisar por título/responsável e restringir por situação, prazo e projeto; ações no cartão permitem avançar estado, editar ou excluir.

![Protótipo da lista de tarefas](./images/prototipos/03-tarefas.jpeg)

## 6.4. Central de editais

Apresenta oportunidades em cartões com origem, código, situação, resumo, publicação e prazo. A tela inclui pesquisa, filtros de origem/situação/acompanhamento, associação a projeto, controle de acompanhamento e botão de cadastro.

![Protótipo da Central de Editais](./images/prototipos/04-editais.jpeg)

## 6.5. Perfil e configurações

Exibe identidade, papel, unidade, data de entrada e totais de projetos/tarefas. Contém atalhos para editar perfil e senha, controles de modo de foco/alto contraste e tema automático, claro ou escuro.

![Protótipo de perfil e configurações](./images/prototipos/05-perfil-configuracoes.jpeg)

## 6.6. Formulário de novo projeto

Solicita título e descrição/objetivos; permite informar orientador, edital vinculado e prazo, selecionar categoria (pesquisa, extensão, ensino ou inovação) e situação. Salvar persiste o projeto; cancelar fecha o formulário sem confirmar a criação.

![Protótipo do formulário de novo projeto](./images/prototipos/06-novo-projeto.jpeg)

## 6.7. Formulário de nova tarefa

Exige a seleção de projeto, título e prazo de entrega. Também permite informar descrição/entregável, responsável, prioridade e situação antes de salvar.

![Protótipo do formulário de nova tarefa](./images/prototipos/07-nova-tarefa.jpeg)

## 6.8. Formulário de cadastro de edital

Exige código e título. Apresenta opções de origem PROPESP, PROEXT, FAPEAM e CNPq, área temática, prazo de submissão, situação (aberto, em breve ou encerrado) e resumo/requisitos.

![Protótipo do formulário de cadastro de edital](./images/prototipos/08-cadastrar-edital.jpeg)

## 6.9. Correspondência com a implementação

Os protótipos correspondem às telas `DashboardScreen`, `ProjectsScreen`, `TasksScreen`, `EditaisScreen`, `ProfileSettingsScreen` e aos formulários de projeto, tarefa e edital em `ProjectTaskDialogs.kt`. As capturas servem como referência visual; o comportamento persistente e as validações são definidos pelo código Kotlin/Room, não pela imagem.
