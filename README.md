
# E-Project

Plataforma de apoio à gestão e ao acompanhamento de projetos acadêmicos de pesquisa e extensão da **Universidade Federal do Amazonas (UFAM)**.

O E-Project centraliza informações de projetos, tarefas e prazos em um único ambiente, facilitando o acompanhamento das atividades acadêmicas por orientadores, orientandos e coordenadores.

> **Importante:** O E-Project é uma ferramenta complementar de organização e acompanhamento. Não substitui os sistemas institucionais E-campus e SEI.

## 📌 Sobre o projeto

O E-Project foi desenvolvido com o propósito de facilitar o gerenciamento e o acompanhamento de projetos acadêmicos após sua submissão oficial.

A plataforma oferece um ambiente centralizado para organizar projetos, tarefas, prazos e informações relevantes, reduzindo as dificuldades enfrentadas por orientadores e coordenadores no acompanhamento de múltiplos projetos.

O sistema contempla funcionalidades de cadastro e autenticação de usuários, gerenciamento de projetos e tarefas e visualização de um painel de acompanhamento.

## 🎯 Objetivos

- Centralizar informações relacionadas aos projetos acadêmicos.
- Facilitar o acompanhamento de tarefas e prazos.
- Permitir o gerenciamento de projetos de pesquisa e extensão.
- Oferecer uma visão geral do andamento dos projetos.
- Melhorar a organização entre orientadores e orientandos.
- Facilitar o acompanhamento das atividades acadêmicas.

## 👥 Público-alvo

| Perfil | Descrição |
|---|---|
| Orientador/Docente | Acompanhar projetos, orientar participantes e controlar prazos. |
| Orientando/Bolsista | Consultar projetos autorizados e acompanhar tarefas. |
| Coordenador | Acompanhar os projetos de grupos e laboratórios. |
| Administrador | Administrar usuários, permissões e configurações. |
| Visitante | Realizar cadastro para acessar o sistema. |

## ⚙️ Funcionalidades

### Funcionalidades principais

- Cadastro de usuários.
- Autenticação e encerramento de sessão.
- Dashboard de acompanhamento.
- Criação e consulta de projetos.
- Gerenciamento de tarefas.
- Acompanhamento de prazos e status.

### Funcionalidades planejadas

- Consulta e filtragem de editais.
- Gerenciamento de documentos.
- Geração de relatórios e declarações em PDF.
- Registro de presença em reuniões.
- Notificações sobre prazos e atividades.
- Sincronização com infraestrutura remota.

## 🛠️ Tecnologias e arquitetura

A documentação do projeto identifica duas linhas de implementação:

### Aplicação móvel
- Flutter
- SQLite
- AuthService
- DatabaseService

### Aplicação Web
- React
- TypeScript
- Node.js
- tRPC
- Drizzle

A arquitetura busca manter a separação entre interface, serviços de aplicação, domínio e persistência de dados.

## 🗄️ Modelo de dados

As principais entidades do sistema são:

| Entidade | Descrição |
|---|---|
| User | Armazena informações dos usuários. |
| PasswordCredential | Armazena as credenciais de autenticação. |
| Project | Representa os projetos acadêmicos. |
| Task | Representa as tarefas associadas aos projetos. |

### Relacionamentos

- Um usuário pode possuir vários projetos.
- Um projeto pode possuir várias tarefas.
- Uma tarefa deve estar vinculada a um projeto válido.

## 📋 Regras de negócio

- Cada usuário deve possuir identificador e e-mail únicos.
- CPF e CNS, quando coletados, também devem ser únicos.
- Um projeto deve pertencer a um usuário ou grupo autorizado.
- Uma tarefa não pode existir sem um projeto associado.
- O acesso aos dados deve respeitar as permissões do usuário.
- Senhas não devem ser armazenadas em texto puro.
- As operações de persistência devem preservar a integridade dos dados.

## 🚀 Execução do projeto

O procedimento de instalação depende da implementação utilizada (Flutter ou React/TypeScript).

Para executar o projeto:

1. Clone o repositório:

   ```bash
   git clone URL_DO_REPOSITORIO
   ```

2. Entre na pasta do projeto:

   ```bash
   cd NOME_DO_PROJETO
   ```

3. Identifique a implementação que deseja executar.

4. Instale as dependências conforme as instruções e os arquivos de configuração da implementação.

5. Configure as variáveis de ambiente necessárias, caso existam.

6. Execute a aplicação utilizando os comandos definidos no respectivo projeto.

> Consulte os arquivos de configuração e os scripts disponíveis no repositório para obter os comandos específicos de execução.

## 🧪 Testes

Os testes devem contemplar os principais fluxos do sistema:

- Cadastro de usuários.
- Autenticação e validação de credenciais.
- Encerramento de sessão.
- Criação e consulta de projetos.
- Criação e acompanhamento de tarefas.
- Validação de permissões de acesso.
- Tratamento de erros de persistência.

## 🔮 Próximas etapas

- Aprimorar o gerenciamento de projetos e tarefas.
- Implementar funcionalidades completas de editais.
- Desenvolver geração de relatórios em PDF.
- Implementar registro de presença em reuniões.
- Desenvolver sistema de notificações.
- Evoluir a infraestrutura de persistência para ambiente remoto.
- Ampliar os testes automatizados e os mecanismos de segurança.

## ⚠️ Limitações do sistema

O E-Project não substitui os sistemas oficiais da UFAM para submissão e protocolo de projetos.

O sistema também não realiza pagamentos de bolsas, não gerencia diretamente recursos financeiros da União e não substitui os procedimentos institucionais de prestação de contas.

## 🎓 Instituição

**Universidade Federal do Amazonas (UFAM)**

Instituto de Ciências Exatas e Tecnologia (ICET)

Curso: Engenharia de Software

Local: Itacoatiara – Amazonas, Brasil.

---

Desenvolvido como projeto acadêmico no contexto da disciplina de Engenharia de Software.
