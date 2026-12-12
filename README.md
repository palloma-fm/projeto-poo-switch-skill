# 🔄 SwitchSkill — Plataforma de Troca Colaborativa de Habilidades

Sistema backend desenvolvido em **Java** aplicando conceitos de **Programação Orientada a Objetos (POO)**, arquitetura em camadas e persistência relacional em **MySQL** via **JDBC**. O **SwitchSkill** conecta pessoas interessadas em ensinar o que sabem e aprender novas competências, operando de forma colaborativa e sem envolvimento financeiro.

Toda a regra de negócio e validação de domínio fica estruturada nas camadas `model/` e `service/`, enquanto a camada `repository/` gerencia a persistência segura no banco de dados via `PreparedStatement`.

---

## ✨ Funcionalidades

- **Gestão de Usuários e Autenticação:** Cadastro com validação de dados e unicidade de e-mail, autenticação por login/senha e atualização de perfil.
- **Catálogo e Vínculo de Habilidades:** Registro de habilidades por nome, categoria e nível (`Básico`, `Intermediário`, `Avançado`), associando o que cada usuário oferece ensinar (`OFERECE`) e o que deseja aprender (`DESEJA_APRENDER`).
- **Motor de Recomendação e Busca:** Sugestão automática de parceiros compatíveis por meio do cruzamento mútuo de interesses, além de pesquisa filtrada por habilidade.
- **Ciclo Completo de Trocas:**
  - Envio de solicitações de troca entre usuários com interesses compatíveis.
  - Resposta pelo destinatário (`ACEITA` ou `RECUSADA`), criação da troca (`EM_ANDAMENTO`), atualização de status (`CONCLUIDA` ou `CANCELADA`) e consulta de histórico.
- **Avaliação e Reputação:** Registro de notas (`1.0` a `5.0`) e comentários exclusivamente após trocas concluídas, com cálculo dinâmico da reputação média do usuário.
- **Mensagens e Notificações Polimórficas:** Troca de mensagens entre participantes com controle de leitura e geração automática de notificações especializadas (`NotificacaoMensagem`, `NotificacaoTroca` e `NotificacaoAvaliacao`).
- **Exceções de Domínio e Testes Integrados:** Tratamento rigoroso de regras inválidas por exceções personalizadas e suíte automatizada de testes ponta a ponta no `Main.java`.

---

## 📁 Estrutura

| Pasta / Arquivo | Descrição |
|---|---|
| `database/` | Scripts SQL de criação do banco `switchskill_db` e das tabelas relacionais |
| `SwitchSkill/lib/` | Driver JDBC (`mysql-connector-j-*.jar`) utilizado na conexão com o MySQL |
| `Conexao.java` | Fábrica de conexão JDBC com o banco de dados `switchskill_db` |
| `model/` | Entidades de domínio (`Usuario`, `Habilidade`, `SolicitacaoTroca`, `Troca`, `Avaliacao`, `Mensagem` e hierarquia `Notificacao`) |
| `repository/` | Repositórios JDBC com operações CRUD, joins e reconstrução de entidades |
| `service/` | Camada de regras de negócio, validações e fluxos da aplicação |
| `exception/` | Exceções personalizadas de domínio (`UsuarioInvalidoException`, `TrocaInvalidaException`, etc.) |
| `Main.java` | Execução ponta a ponta: limpeza de ambiente, testes funcionais no MySQL e validação de cenários inválidos |

---

## ⚙️ Requisitos

- [Java JDK](https://adoptium.net/) (versão 17 ou superior; desenvolvido com OpenJDK 23)
- [MySQL Server](https://dev.mysql.com/downloads/) rodando localmente na porta `3306`
- Driver **MySQL Connector/J (`.jar`)** vinculado às *Referenced Libraries* do projeto

---

## ▶️ Como executar

1. **Configurar o banco de dados:**
   - No MySQL Workbench (ou terminal MySQL), crie o schema `switchskill_db` e execute o script SQL da pasta `database/`.
   - Ajuste suas credenciais locais (`URL`, `USER` e `PASSWORD`) no arquivo `SwitchSkill/src/switchskillbackend/Conexao.java`.

2. **Executar o sistema e os testes no VS Code:**
   - Abra a pasta do projeto no **VS Code** e confirme em **Java Projects > Referenced Libraries** se o `mysql-connector-j-*.jar` está carregado.
   - Execute a classe `switchskillbackend.Main` para rodar toda a suíte integrada (conexão com MySQL, limpeza de tabelas de teste, cadastro de usuários/habilidades, recomendações, solicitações, trocas, avaliações, mensagens, notificações e validação de exceções).

---

## 🧠 Como funciona

1. **Arquitetura em Camadas:** `Main` → `Service` (regras de negócio) → `Repository` (SQL/JDBC) → `MySQL`.
2. **Matching de Habilidades:** Um parceiro é recomendado quando oferece uma habilidade que o usuário deseja aprender **e** deseja aprender uma habilidade que o usuário oferece (`usuario_habilidade`).
3. **Máquina de Estados da Troca:** A solicitação nasce `PENDENTE` → passa a `ACEITA` → habilita a criação da `Troca` (`EM_ANDAMENTO`) → finaliza como `CONCLUIDA`, liberando a `Avaliacao`.
4. **Polimorfismo:** A classe abstrata `Notificacao` define o contrato `gerarMensagem()`, especializado nas subclasses `NotificacaoMensagem`, `NotificacaoTroca` e `NotificacaoAvaliacao` e persistido na tabela `notificacao` com discriminador de tipo.

> As credenciais em `Conexao.java` e a rotina `limparBancoParaTestes()` no `Main.java` são configurações voltadas para **ambiente local de desenvolvimento e testes**.

---

## 🗄️ Modelo Relacional (`switchskill_db`)

- **8 tabelas:** `usuario`, `habilidade`, `usuario_habilidade`, `solicitacao_troca`, `troca`, `avaliacao`, `mensagem` e `notificacao`.
- **Integridade referencial:** Chaves estrangeiras conectando participantes, habilidades trocadas e registros dependentes, com chaves primárias geradas via `AUTO_INCREMENT` e recuperadas via `Statement.RETURN_GENERATED_KEYS`.

---

## ⚠️ Limitações

Aplicação backend executada via console (sem interface gráfica ou API REST exposta no momento), senhas armazenadas em texto simples para fins didáticos e ambiente de teste configurado para limpar os registros a cada execução do `Main.java`.

---

## 👥 Autoria

Projeto acadêmico desenvolvido por:
- **Júlia** — [@juli4mf](https://github.com/juli4mf)
- **Palloma** — [@palloma-fm](https://github.com/palloma-fm)

Disciplina de Programação Orientada a Objetos — UFPB.
