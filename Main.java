
package switchskillbackend;

import java.util.List;

import switchskillbackend.model.*;
import switchskillbackend.repository.*;
import switchskillbackend.service.*;
import switchskillbackend.exception.*;

public class Main {

    public static void main(String[] args) {

        // 1. Criando os repositórios
        UsuarioRepository usuarioRepository = new UsuarioRepository();
        HabilidadeRepository habilidadeRepository = new HabilidadeRepository();
        TrocaRepository trocaRepository = new TrocaRepository();
        AvaliacaoRepository avaliacaoRepository = new AvaliacaoRepository();
        MensagemRepository mensagemRepository = new MensagemRepository();
        NotificacaoRepository notificacaoRepository = new NotificacaoRepository();

        // 2. Criando os serviços
        UsuarioService usuarioService = new UsuarioService(usuarioRepository);
        HabilidadeService habilidadeService = new HabilidadeService(habilidadeRepository);
        TrocaService trocaService = new TrocaService(trocaRepository);
        RecomendacaoService recomendacaoService = new RecomendacaoService(usuarioRepository);
        AvaliacaoService avaliacaoService = new AvaliacaoService(avaliacaoRepository);
        MensagemService mensagemService = new MensagemService(mensagemRepository);
        NotificacaoService notificacaoService = new NotificacaoService(notificacaoRepository);

        try {

            // 3. Cadastrando usuários
            Usuario ana = new Usuario(
                    "Ana", "ana@email.com", "123456",
                    "Estudante de programação"
            );

            Usuario carlos = new Usuario(
                    "Carlos", "carlos@email.com", "654321",
                    "Estudante de design"
            );

            usuarioService.cadastrarUsuario(ana);
            usuarioService.cadastrarUsuario(carlos);

            System.out.println("=== USUÁRIOS ===");

            for (Usuario usuario : usuarioService.listarUsuarios()) {
                System.out.println(usuario.getNome());
            }

            // 4. Testando login
            System.out.println("\n=== LOGIN ===");

            Usuario usuarioLogado = usuarioService.login(
                    "ana@email.com", "123456"
            );

            System.out.println("Login realizado: " + usuarioLogado.getNome());

            // 5. Cadastrando habilidades
            Habilidade programacao = new Habilidade(
                    1, "Java", "Programação", "Intermediário"
            );

            Habilidade design = new Habilidade(
                    2, "Design", "Arte", "Básico"
            );

            habilidadeService.cadastrarHabilidade(programacao);
            habilidadeService.cadastrarHabilidade(design);

            ana.adicionarHabilidadeOferecida(programacao);
            ana.adicionarHabilidadeDesejada(design);

            carlos.adicionarHabilidadeOferecida(design);
            carlos.adicionarHabilidadeDesejada(programacao);

            System.out.println("\n=== HABILIDADES ===");

            System.out.println("Ana oferece: " + programacao.getNome());
            System.out.println("Ana deseja: " + design.getNome());

            // 6. Recomendações
            System.out.println("\n=== RECOMENDAÇÕES ===");

            for (Usuario parceiro : recomendacaoService.recomendarParceiros(ana)) {
                System.out.println("Parceiro recomendado: " + parceiro.getNome());
            }

            // 7. Pesquisa por habilidade
            System.out.println("\n=== PESQUISA POR HABILIDADE ===");

            for (Usuario usuario :
                    recomendacaoService.pesquisarUsuariosPorHabilidade(programacao)) {

                System.out.println("Usuário encontrado: " + usuario.getNome());
            }

            // 8. Enviando solicitação
            System.out.println("\n=== SOLICITAÇÃO ===");

            SolicitacaoTroca solicitacao = new SolicitacaoTroca(
                    1, ana, carlos, programacao, design
            );

            trocaService.enviarSolicitacao(solicitacao);

            System.out.println("Solicitação enviada!");

            // 9. Respondendo solicitação
            trocaService.responderSolicitacao(1, "ACEITA");

            System.out.println("Solicitação aceita!");

            // 10. Criando troca
            Troca troca = trocaService.criarTroca(1, 1);

            System.out.println("Troca criada!");

            // 11. Concluindo troca
            trocaService.atualizarStatusTroca(1, "CONCLUIDA");

            System.out.println("Troca concluída!");

            // 12. Histórico de trocas
            System.out.println("\n=== HISTÓRICO DE TROCAS ===");

            for (Troca historico :
                    trocaService.listarHistoricoPorUsuario(ana.getId())) {

                System.out.println("Troca ID: " + historico.getId());
                System.out.println("Status: " + historico.getStatus());
            }

            // 13. Cadastrando avaliação
            System.out.println("\n=== AVALIAÇÕES ===");

            Avaliacao avaliacao = new Avaliacao(
                    1, ana, carlos, troca, 5,
                    "Ótima experiência!"
            );

            avaliacaoService.cadastrarAvaliacao(avaliacao);

            // Listando avaliações recebidas por Carlos
            List<Avaliacao> avaliacoes =
                    avaliacaoService.listarAvaliacoesPorUsuario(carlos.getId());

            for (Avaliacao a : avaliacoes) {
                System.out.println("Nota recebida: " + a.getNota());
                System.out.println("Comentário: " + a.getComentario());
            }

            // Calculando reputação
            System.out.println("Reputação de Carlos: "
                    + avaliacaoService.calcularReputacao(carlos.getId()));

            // 14. Enviando mensagem
            System.out.println("\n=== MENSAGENS ===");

            Mensagem mensagem = new Mensagem(
                    1, ana, carlos, "Olá! Obrigada pela troca."
            );

            mensagemService.enviarMensagem(mensagem);

            // Listando conversa
            List<Mensagem> conversa =
                    mensagemService.listarConversa(ana.getId(), carlos.getId());

            for (Mensagem m : conversa) {
                System.out.println(m.getRemetente().getNome()
                        + ": " + m.getConteudo());
            }

            // Listando mensagens não lidas de Carlos
            System.out.println("\n=== MENSAGENS NÃO LIDAS ===");

            List<Mensagem> mensagensNaoLidas =
                    mensagemService.listarNaoLidasPorUsuario(carlos.getId());

            for (Mensagem m : mensagensNaoLidas) {
                System.out.println(m.getConteudo());
            }

            // Marcando mensagem como lida
            mensagemService.marcarComoLida(1);

            System.out.println("Mensagem lida: " + mensagem.isLida());

            // 15. Cadastrando notificações
            System.out.println("\n=== NOTIFICAÇÕES ===");

            Notificacao notificacaoMensagem =
                    new NotificacaoMensagem(1, carlos);

            Notificacao notificacaoTroca =
                    new NotificacaoTroca(2, ana);

            Notificacao notificacaoAvaliacao =
                    new NotificacaoAvaliacao(3, carlos);

            notificacaoService.cadastrarNotificacao(notificacaoMensagem);
            notificacaoService.cadastrarNotificacao(notificacaoTroca);
            notificacaoService.cadastrarNotificacao(notificacaoAvaliacao);

            // Listando notificações de Carlos
            System.out.println("\nNotificações de Carlos:");

            List<Notificacao> notificacoes =
                    notificacaoService.listarPorUsuario(carlos.getId());

            for (Notificacao n : notificacoes) {
                System.out.println(n.gerarMensagem());
            }

            // Listando notificações não lidas
            System.out.println("\n=== NOTIFICAÇÕES NÃO LIDAS ===");

            List<Notificacao> notificacoesNaoLidas =
                    notificacaoService.listarNaoLidasPorUsuario(carlos.getId());

            for (Notificacao n : notificacoesNaoLidas) {
                System.out.println(n.gerarMensagem());
            }

            // Marcando notificação como lida
            notificacaoService.marcarComoLida(1);

            System.out.println("Notificação lida: "
                    + notificacaoMensagem.isLida());

            // 16. Finalização
            System.out.println("\n=== TESTE FINALIZADO ===");

        } catch (
                UsuarioInvalidoException
                | HabilidadeInvalidaException
                | SolicitacaoInvalidaException
                | TrocaInvalidaException
                | AvaliacaoInvalidaException
                | MensagemInvalidaException
                | NotificacaoInvalidaException e
        ) {

            System.out.println("Erro: " + e.getMessage());
        }
    }
}
