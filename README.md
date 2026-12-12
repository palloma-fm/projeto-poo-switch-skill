# SwitchSkill — Backend (Java + MySQL)

Sistema backend desenvolvido em **Java** aplicando conceitos de **Programação Orientada a Objetos (POO)**, arquitetura em camadas e persistência relacional em **MySQL** via **JDBC**. O **SwitchSkill** é uma plataforma de troca colaborativa de conhecimentos e habilidades entre usuários, sem envolvimento financeiro.

---

## Funcionalidades Principais

* **Gestão de Usuários e Autenticação:** Cadastro com validação de dados e e-mail único, autenticação por login/senha e gerenciamento de perfil.
* **Catálogo de Habilidades:** Registro de habilidades com categoria e nível, permitindo vincular o que cada usuário oferece ensinar e o que deseja aprender.
* **Sistema de Recomendação:** Sugestão automática de parceiros compatíveis com base no cruzamento entre habilidades oferecidas e desejadas, além de busca por habilidade específica.
* **Fluxo de Solicitações e Trocas:** Envio de propostas de troca, aceite ou recusa pelo destinatário, criação da troca em andamento, conclusão e consulta de histórico.
* **Avaliação e Reputação:** Registro de notas (1.0 a 5.0) e comentários após trocas concluídas, com cálculo da reputação média do usuário.
* **Mensagens e Notificações:** Troca de mensagens entre participantes com controle de leitura e notificações polimórficas (`NotificacaoMensagem`, `NotificacaoTroca`, `NotificacaoAvaliacao`).

---

## Tecnologias Utilizadas

* **Linguagem:** Java (JDK 23)
* **Banco de Dados:** MySQL (`switchskill_db`)
* **Conectividade:** JDBC (`mysql-connector-j`)
* **IDE:** Visual Studio Code

---

## Estrutura do Projeto

```text
projeto-poo-switch-skill/
├── database/                         # Scripts SQL de criação do banco e tabelas
└── SwitchSkill/
    ├── lib/                          # Driver JDBC (mysql-connector-j-*.jar)
    └── src/
        └── switchskillbackend/
            ├── Conexao.java          # Configuração da conexão JDBC com o MySQL
            ├── Main.java             # Fluxo principal e testes integrados no banco
            ├── exception/            # Exceções personalizadas de domínio
            ├── model/                # Entidades (Usuario, Habilidade, Troca, etc.)
            ├── repository/           # Persistência via JDBC (PreparedStatement)
            └── service/              # Regras de negócio e validações
