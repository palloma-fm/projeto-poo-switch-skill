package switchskillbackend;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import switchskillbackend.exception.AvaliacaoInvalidaException;
import switchskillbackend.exception.HabilidadeInvalidaException;
import switchskillbackend.exception.MensagemInvalidaException;
import switchskillbackend.exception.NotificacaoInvalidaException;
import switchskillbackend.exception.SolicitacaoInvalidaException;
import switchskillbackend.exception.TrocaInvalidaException;
import switchskillbackend.exception.UsuarioInvalidoException;
import switchskillbackend.model.Avaliacao;
import switchskillbackend.model.Habilidade;
import switchskillbackend.model.Mensagem;
import switchskillbackend.model.Notificacao;
import switchskillbackend.model.NotificacaoAvaliacao;
import switchskillbackend.model.NotificacaoMensagem;
import switchskillbackend.model.NotificacaoTroca;
import switchskillbackend.model.SolicitacaoTroca;
import switchskillbackend.model.Troca;
import switchskillbackend.model.Usuario;
import switchskillbackend.repository.AvaliacaoRepository;
import switchskillbackend.repository.HabilidadeRepository;
import switchskillbackend.repository.MensagemRepository;
import switchskillbackend.repository.NotificacaoRepository;
import switchskillbackend.repository.TrocaRepository;
import switchskillbackend.repository.UsuarioRepository;
import switchskillbackend.service.AvaliacaoService;
import switchskillbackend.service.HabilidadeService;
import switchskillbackend.service.MensagemService;
import switchskillbackend.service.NotificacaoService;
import switchskillbackend.service.RecomendacaoService;
import switchskillbackend.service.TrocaService;
import switchskillbackend.service.UsuarioService;

public class ServidorWeb {

    private static final int PORTA = 8080;
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final UsuarioRepository usuarioRepository;
    private final HabilidadeRepository habilidadeRepository;
    private final TrocaRepository trocaRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final MensagemRepository mensagemRepository;
    private final NotificacaoRepository notificacaoRepository;

    private final UsuarioService usuarioService;
    private final HabilidadeService habilidadeService;
    private final TrocaService trocaService;
    private final RecomendacaoService recomendacaoService;
    private final AvaliacaoService avaliacaoService;
    private final MensagemService mensagemService;
    private final NotificacaoService notificacaoService;

    private final Path webDir;

    public ServidorWeb() {
        this.usuarioRepository = new UsuarioRepository();
        this.habilidadeRepository = new HabilidadeRepository();
        this.trocaRepository = new TrocaRepository();
        this.avaliacaoRepository = new AvaliacaoRepository();
        this.mensagemRepository = new MensagemRepository();
        this.notificacaoRepository = new NotificacaoRepository();

        this.usuarioService = new UsuarioService(usuarioRepository);
        this.habilidadeService = new HabilidadeService(habilidadeRepository);
        this.trocaService = new TrocaService(trocaRepository);
        this.recomendacaoService = new RecomendacaoService(usuarioRepository);
        this.avaliacaoService = new AvaliacaoService(avaliacaoRepository);
        this.mensagemService = new MensagemService(mensagemRepository);
        this.notificacaoService = new NotificacaoService(notificacaoRepository);

        this.webDir = resolverPastaWeb();
    }

    private Path resolverPastaWeb() {
        Path candidato1 = Paths.get("SwitchSkill", "web").toAbsolutePath().normalize();
        if (Files.isDirectory(candidato1)) {
            return candidato1;
        }
        Path candidato2 = Paths.get("web").toAbsolutePath().normalize();
        if (Files.isDirectory(candidato2)) {
            return candidato2;
        }
        return candidato1;
    }

    public void iniciar() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORTA), 0);
        server.createContext("/api/", new ApiHandler());
        server.createContext("/", new StaticHandler());
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("====================================================");
        System.out.println("SwitchSkill ServidorWeb ativo em http://localhost:" + PORTA);
        System.out.println("Servindo arquivos estáticos de: " + webDir);
        System.out.println("====================================================");
    }

    public static void main(String[] args) {
        try {
            ServidorWeb app = new ServidorWeb();
            app.iniciar();
        } catch (IOException e) {
            System.err.println("Falha ao iniciar o servidor HTTP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // =========================================================================
    // HANDLER DE ARQUIVOS ESTÁTICOS (SwitchSkill/web)
    // =========================================================================
    private class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
                enviarTexto(exchange, 405, "text/plain; charset=UTF-8", "Method Not Allowed");
                return;
            }

            String reqPath = exchange.getRequestURI().getPath();
            if (reqPath == null || "/".equals(reqPath) || reqPath.isEmpty()) {
                reqPath = "/index.html";
            }

            String relative = reqPath.startsWith("/") ? reqPath.substring(1) : reqPath;
            Path target = webDir.resolve(relative).normalize();

            if (!target.startsWith(webDir) || !Files.exists(target) || Files.isDirectory(target)) {
                // Fallback para SPA apenas para rotas sem extensão
                if (!relative.contains(".")) {
                    target = webDir.resolve("index.html");
                }
            }

            if (!Files.exists(target) || Files.isDirectory(target)) {
                enviarTexto(exchange, 404, "text/plain; charset=UTF-8", "Arquivo não encontrado.");
                return;
            }

            byte[] bytes = Files.readAllBytes(target);
            String contentType = detectarContentType(target.getFileName().toString());
            Headers headers = exchange.getResponseHeaders();
            headers.set("Content-Type", contentType);
            headers.set("Cache-Control", "no-store");

            if ("HEAD".equalsIgnoreCase(method)) {
                exchange.sendResponseHeaders(200, -1);
            } else {
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
        }

        private String detectarContentType(String nome) {
            String lower = nome.toLowerCase();
            if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
            if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
            if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (lower.endsWith(".json")) return "application/json; charset=UTF-8";
            if (lower.endsWith(".svg")) return "image/svg+xml";
            if (lower.endsWith(".png")) return "image/png";
            return "application/octet-stream";
        }
    }

    // =========================================================================
    // HANDLER REST JSON (/api/*)
    // =========================================================================
    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Headers headers = exchange.getResponseHeaders();
            headers.set("Access-Control-Allow-Origin", "*");
            headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            headers.set("Access-Control-Allow-Headers", "Content-Type");

            String method = exchange.getRequestMethod().toUpperCase();
            if ("OPTIONS".equals(method)) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());

            try {
                rotearApi(exchange, method, path, query);
            } catch (UsuarioInvalidoException e) {
                int status = path.endsWith("/login") && ("Senha incorreta!".equals(e.getMessage()) || "E-mail não cadastrado!".equals(e.getMessage())) ? 401 : 400;
                enviarErro(exchange, status, e.getMessage());
            } catch (HabilidadeInvalidaException
                    | SolicitacaoInvalidaException
                    | TrocaInvalidaException
                    | AvaliacaoInvalidaException
                    | MensagemInvalidaException
                    | NotificacaoInvalidaException e) {
                enviarErro(exchange, 400, e.getMessage());
            } catch (IllegalArgumentException e) {
                enviarErro(exchange, 400, e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                String msg = (e.getMessage() != null && !e.getMessage().isBlank())
                        ? e.getMessage()
                        : "Erro interno ao processar requisição.";
                enviarErro(exchange, 500, msg);
            }
        }
    }

    private void rotearApi(HttpExchange exchange, String method, String path, Map<String, String> query)
            throws Exception {

        // 1. Autenticação
        if ("/api/auth/cadastro".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            String nome = str(body, "nome");
            String email = str(body, "email");
            String senha = str(body, "senha");
            String descricao = str(body, "descricao");

            Usuario usuario = new Usuario(nome, email, senha, descricao != null ? descricao : "");
            usuarioService.cadastrarUsuario(usuario);
            Usuario salvo = usuarioService.buscarUsuarioPorId(usuario.getId());

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("usuario", usuarioParaMapa(salvo, true));
            enviarJson(exchange, 201, resp);
            return;
        }

        if ("/api/auth/login".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            String email = str(body, "email");
            String senha = str(body, "senha");

            Usuario usuario = usuarioService.login(email, senha);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("usuario", usuarioParaMapa(usuario, true));
            enviarJson(exchange, 200, resp);
            return;
        }

        // 2. Usuários e Perfil
        if ("/api/usuarios".equals(path) && "GET".equals(method)) {
            List<Usuario> usuarios = usuarioService.listarUsuarios();
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Usuario u : usuarios) {
                lista.add(usuarioParaMapa(u, true));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("usuarios", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        if (path.matches("^/api/usuarios/\\d+$") && "GET".equals(method)) {
            int id = extrairId(path, 3);
            Usuario u = usuarioService.buscarUsuarioPorId(id);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("usuario", usuarioParaMapa(u, true));
            enviarJson(exchange, 200, resp);
            return;
        }

        if (path.matches("^/api/usuarios/\\d+$") && "PUT".equals(method)) {
            int id = extrairId(path, 3);
            Map<String, Object> body = lerJsonObjeto(exchange);
            Usuario u = usuarioService.buscarUsuarioPorId(id);

            if (body.containsKey("nome")) {
                u.setNome(str(body, "nome"));
            }
            if (body.containsKey("email")) {
                u.setEmail(str(body, "email"));
            }
            if (body.containsKey("descricao")) {
                String desc = str(body, "descricao");
                u.setDescricao(desc != null ? desc : "");
            }

            usuarioService.atualizarPerfil(u);
            Usuario atualizado = usuarioService.buscarUsuarioPorId(id);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("usuario", usuarioParaMapa(atualizado, true));
            enviarJson(exchange, 200, resp);
            return;
        }

        // Vínculo de habilidades oferecidas/desejadas (HabilidadeService + UsuarioRepository.atualizar)
        if (path.matches("^/api/usuarios/\\d+/habilidades$") && ("POST".equals(method) || "DELETE".equals(method))) {
            int id = extrairId(path, 3);
            Map<String, Object> body = lerJsonObjetoOptional(exchange);

            int habilidadeId = inteiro(body, "habilidadeId", parseInt(query.get("habilidadeId"), 0));
            String tipo = str(body, "tipo");
            if (tipo == null) {
                tipo = query.get("tipo");
            }

            Usuario usuario = usuarioService.buscarUsuarioPorId(id);
            Habilidade habilidade = habilidadeService.buscarHabilidadePorId(habilidadeId);

            if (tipo == null || tipo.isBlank()) {
                throw new IllegalArgumentException("Informe o tipo do vínculo: OFERECE ou DESEJA_APRENDER.");
            }
            String tipoNorm = tipo.trim().toUpperCase();

            if ("POST".equals(method)) {
                if ("OFERECE".equals(tipoNorm)) {
                    usuario.adicionarHabilidadeOferecida(habilidade);
                } else if ("DESEJA_APRENDER".equals(tipoNorm)) {
                    usuario.adicionarHabilidadeDesejada(habilidade);
                } else {
                    throw new IllegalArgumentException("Tipo inválido! Use OFERECE ou DESEJA_APRENDER.");
                }
            } else {
                if ("OFERECE".equals(tipoNorm)) {
                    usuario.removerHabilidadeOferecida(habilidade);
                } else if ("DESEJA_APRENDER".equals(tipoNorm)) {
                    usuario.removerHabilidadeDesejada(habilidade);
                } else {
                    throw new IllegalArgumentException("Tipo inválido! Use OFERECE ou DESEJA_APRENDER.");
                }
            }

            if (!usuarioRepository.atualizar(usuario)) {
                throw new UsuarioInvalidoException("Não foi possível atualizar os vínculos de habilidades do usuário!");
            }

            Usuario atualizado = usuarioService.buscarUsuarioPorId(id);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("usuario", usuarioParaMapa(atualizado, true));
            enviarJson(exchange, 200, resp);
            return;
        }

        // 3. Habilidades
        if ("/api/habilidades".equals(path) && "GET".equals(method)) {
            List<Habilidade> habilidades = habilidadeService.listarHabilidades();
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Habilidade h : habilidades) {
                lista.add(habilidadeParaMapa(h));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("habilidades", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/habilidades".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            String nome = str(body, "nome");
            String categoria = str(body, "categoria");
            String nivel = str(body, "nivel");

            Habilidade nova = new Habilidade(1, nome, categoria, nivel);
            habilidadeService.cadastrarHabilidade(nova);

            Habilidade persistida = nova;
            for (Habilidade h : habilidadeService.listarHabilidades()) {
                if (h.getNome().equalsIgnoreCase(nova.getNome())
                        && h.getCategoria().equalsIgnoreCase(nova.getCategoria())) {
                    persistida = h;
                    break;
                }
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("habilidade", habilidadeParaMapa(persistida));
            enviarJson(exchange, 201, resp);
            return;
        }

        // 4. Recomendações e Busca
        if ("/api/recomendacoes".equals(path) && "GET".equals(method)) {
            int usuarioId = parseInt(query.get("usuarioId"), 0);
            Usuario usuario = usuarioService.buscarUsuarioPorId(usuarioId);
            List<Usuario> parceiros = recomendacaoService.recomendarParceiros(usuario);
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Usuario p : parceiros) {
                lista.add(usuarioParaMapa(p, true));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("parceiros", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/busca".equals(path) && "GET".equals(method)) {
            int habilidadeId = parseInt(query.get("habilidadeId"), 0);
            Habilidade habilidade = habilidadeService.buscarHabilidadePorId(habilidadeId);
            List<Usuario> encontrados = recomendacaoService.pesquisarUsuariosPorHabilidade(habilidade);
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Usuario u : encontrados) {
                lista.add(usuarioParaMapa(u, true));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("habilidade", habilidadeParaMapa(habilidade));
            resp.put("usuarios", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        // 5. Solicitações de Troca
        if ("/api/solicitacoes".equals(path) && "GET".equals(method)) {
            int usuarioId = parseInt(query.get("usuarioId"), 0);
            usuarioService.buscarUsuarioPorId(usuarioId);

            List<Troca> todasTrocas = trocaService.listarTrocas();
            Map<Integer, Troca> trocaPorSolicitacao = new HashMap<>();
            for (Troca t : todasTrocas) {
                trocaPorSolicitacao.put(t.getSolicitacao().getId(), t);
            }

            List<Map<String, Object>> lista = new ArrayList<>();
            for (SolicitacaoTroca s : trocaRepository.listarSolicitacoes()) {
                if (s.getSolicitante().getId() == usuarioId || s.getDestinatario().getId() == usuarioId) {
                    lista.add(solicitacaoParaMapa(s, trocaPorSolicitacao.get(s.getId())));
                }
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("solicitacoes", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/solicitacoes".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            int solicitanteId = inteiro(body, "solicitanteId", 0);
            int destinatarioId = inteiro(body, "destinatarioId", 0);
            int habOferecidaId = inteiro(body, "habilidadeOferecidaId", 0);
            int habDesejadaId = inteiro(body, "habilidadeDesejadaId", 0);

            Usuario solicitante = usuarioService.buscarUsuarioPorId(solicitanteId);
            Usuario destinatario = usuarioService.buscarUsuarioPorId(destinatarioId);
            Habilidade habOferecida = habilidadeService.buscarHabilidadePorId(habOferecidaId);
            Habilidade habDesejada = habilidadeService.buscarHabilidadePorId(habDesejadaId);

            SolicitacaoTroca solicitacao = new SolicitacaoTroca(
                    1, solicitante, destinatario, habOferecida, habDesejada
            );
            trocaService.enviarSolicitacao(solicitacao);

            // Gera notificação para o destinatário
            try {
                notificacaoService.cadastrarNotificacao(new NotificacaoTroca(1, destinatario));
            } catch (NotificacaoInvalidaException ignored) {
            }

            SolicitacaoTroca persistida = solicitacao;
            for (SolicitacaoTroca s : trocaRepository.listarSolicitacoes()) {
                if (s.getSolicitante().getId() == solicitanteId
                        && s.getDestinatario().getId() == destinatarioId
                        && s.getHabilidadeOferecida().getId() == habOferecidaId
                        && s.getHabilidadeDesejada().getId() == habDesejadaId
                        && "PENDENTE".equalsIgnoreCase(s.getStatus())) {
                    persistida = s;
                }
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("solicitacao", solicitacaoParaMapa(persistida, null));
            enviarJson(exchange, 201, resp);
            return;
        }

        if (path.matches("^/api/solicitacoes/\\d+/responder$") && "POST".equals(method)) {
            int id = extrairId(path, 3);
            Map<String, Object> body = lerJsonObjeto(exchange);
            int usuarioId = inteiro(body, "usuarioId", 0);
            String resposta = str(body, "resposta");

            trocaService.responderSolicitacao(id, usuarioId, resposta);
            SolicitacaoTroca atualizada = trocaRepository.buscarSolicitacaoPorId(id);

            if (atualizada != null) {
                try {
                    notificacaoService.cadastrarNotificacao(new NotificacaoTroca(1, atualizada.getSolicitante()));
                } catch (NotificacaoInvalidaException ignored) {
                }
            }

            Troca trocaVinculada = null;
            for (Troca t : trocaService.listarTrocas()) {
                if (t.getSolicitacao().getId() == id) {
                    trocaVinculada = t;
                    break;
                }
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("solicitacao", solicitacaoParaMapa(atualizada, trocaVinculada));
            enviarJson(exchange, 200, resp);
            return;
        }

        // 6. Trocas e Histórico
        if ("/api/trocas".equals(path) && "GET".equals(method)) {
            int usuarioId = parseInt(query.get("usuarioId"), 0);
            usuarioService.buscarUsuarioPorId(usuarioId);

            List<Troca> historico = trocaService.listarHistoricoPorUsuario(usuarioId);
            List<Avaliacao> todasAvaliacoes = avaliacaoRepository.listarTodas();

            List<Map<String, Object>> lista = new ArrayList<>();
            for (Troca t : historico) {
                boolean avaliadaPeloUsuario = false;
                for (Avaliacao av : todasAvaliacoes) {
                    if (av.getTroca().getId() == t.getId()
                            && av.getAvaliador().getId() == usuarioId) {
                        avaliadaPeloUsuario = true;
                        break;
                    }
                }
                Map<String, Object> mapa = trocaParaMapa(t);
                mapa.put("avaliadaPeloUsuario", avaliadaPeloUsuario);
                lista.add(mapa);
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("trocas", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/trocas".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            int solicitacaoId = inteiro(body, "solicitacaoId", 0);

            Troca criada = trocaService.criarTroca(1, solicitacaoId);
            Troca persistida = criada;
            for (Troca t : trocaService.listarTrocas()) {
                if (t.getSolicitacao().getId() == solicitacaoId) {
                    persistida = t;
                    break;
                }
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("troca", trocaParaMapa(persistida));
            enviarJson(exchange, 201, resp);
            return;
        }

        if (path.matches("^/api/trocas/\\d+/status$") && "PUT".equals(method)) {
            int id = extrairId(path, 3);
            Map<String, Object> body = lerJsonObjeto(exchange);
            String novoStatus = str(body, "status");

            trocaService.atualizarStatusTroca(id, novoStatus);
            Troca atualizada = trocaRepository.buscarTrocaPorId(id);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("troca", trocaParaMapa(atualizada));
            enviarJson(exchange, 200, resp);
            return;
        }

        // 7. Avaliações e Reputação
        if ("/api/avaliacoes".equals(path) && "GET".equals(method)) {
            int usuarioId = parseInt(query.get("usuarioId"), 0);
            usuarioService.buscarUsuarioPorId(usuarioId);

            List<Avaliacao> avaliacoes = avaliacaoService.listarAvaliacoesPorUsuario(usuarioId);
            double reputacao = avaliacaoService.calcularReputacao(usuarioId);

            List<Map<String, Object>> lista = new ArrayList<>();
            for (Avaliacao a : avaliacoes) {
                lista.add(avaliacaoParaMapa(a));
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("avaliacoes", lista);
            resp.put("reputacao", Math.round(reputacao * 100.0) / 100.0);
            resp.put("total", lista.size());
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/avaliacoes".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            int avaliadorId = inteiro(body, "avaliadorId", 0);
            int avaliadoId = inteiro(body, "avaliadoId", 0);
            int trocaId = inteiro(body, "trocaId", 0);
            double nota = decimal(body, "nota", 0.0);
            String comentario = str(body, "comentario");

            Usuario avaliador = usuarioService.buscarUsuarioPorId(avaliadorId);
            Usuario avaliado = usuarioService.buscarUsuarioPorId(avaliadoId);
            Troca troca = trocaRepository.buscarTrocaPorId(trocaId);
            if (troca == null) {
                throw new AvaliacaoInvalidaException("Troca inválida ou não encontrada!");
            }

            Avaliacao avaliacao = new Avaliacao(
                    1, avaliador, avaliado, troca, nota, comentario != null ? comentario.trim() : ""
            );
            avaliacaoService.cadastrarAvaliacao(avaliacao);

            try {
                notificacaoService.cadastrarNotificacao(new NotificacaoAvaliacao(1, avaliado));
            } catch (NotificacaoInvalidaException ignored) {
            }

            Avaliacao persistida = avaliacao;
            for (Avaliacao a : avaliacaoService.listarAvaliacoesPorUsuario(avaliadoId)) {
                if (a.getTroca().getId() == trocaId && a.getAvaliador().getId() == avaliadorId) {
                    persistida = a;
                    break;
                }
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("avaliacao", avaliacaoParaMapa(persistida));
            resp.put("reputacaoAvaliado", Math.round(avaliacaoService.calcularReputacao(avaliadoId) * 100.0) / 100.0);
            enviarJson(exchange, 201, resp);
            return;
        }

        // 8. Mensagens
        if ("/api/mensagens/conversa".equals(path) && "GET".equals(method)) {
            int usuario1 = parseInt(query.get("usuario1"), 0);
            int usuario2 = parseInt(query.get("usuario2"), 0);
            List<Mensagem> conversa = mensagemService.listarConversa(usuario1, usuario2);

            List<Map<String, Object>> lista = new ArrayList<>();
            for (Mensagem m : conversa) {
                lista.add(mensagemParaMapa(m));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("mensagens", lista);
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/mensagens/nao-lidas".equals(path) && "GET".equals(method)) {
            int usuarioId = parseInt(query.get("usuarioId"), 0);
            List<Mensagem> naoLidas = mensagemService.listarNaoLidasPorUsuario(usuarioId);
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Mensagem m : naoLidas) {
                lista.add(mensagemParaMapa(m));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("mensagens", lista);
            resp.put("total", lista.size());
            enviarJson(exchange, 200, resp);
            return;
        }

        if ("/api/mensagens".equals(path) && "POST".equals(method)) {
            Map<String, Object> body = lerJsonObjeto(exchange);
            int remetenteId = inteiro(body, "remetenteId", 0);
            int destinatarioId = inteiro(body, "destinatarioId", 0);
            String conteudo = str(body, "conteudo");

            Usuario remetente = usuarioService.buscarUsuarioPorId(remetenteId);
            Usuario destinatario = usuarioService.buscarUsuarioPorId(destinatarioId);

            Mensagem mensagem = new Mensagem(1, remetente, destinatario, conteudo);
            mensagemService.enviarMensagem(mensagem);

            try {
                notificacaoService.cadastrarNotificacao(new NotificacaoMensagem(1, destinatario));
            } catch (NotificacaoInvalidaException ignored) {
            }

            List<Mensagem> conversa = mensagemService.listarConversa(remetenteId, destinatarioId);
            Mensagem persistida = conversa.isEmpty() ? mensagem : conversa.get(conversa.size() - 1);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("mensagem", mensagemParaMapa(persistida));
            enviarJson(exchange, 201, resp);
            return;
        }

        if (path.matches("^/api/mensagens/\\d+/lida$") && "PUT".equals(method)) {
            int id = extrairId(path, 3);
            mensagemService.marcarComoLida(id);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("mensagem", "Mensagem marcada como lida.");
            enviarJson(exchange, 200, resp);
            return;
        }

        // 9. Notificações
        if ("/api/notificacoes".equals(path) && "GET".equals(method)) {
            int usuarioId = parseInt(query.get("usuarioId"), 0);
            usuarioService.buscarUsuarioPorId(usuarioId);

            List<Notificacao> todas = notificacaoService.listarPorUsuario(usuarioId);
            List<Notificacao> naoLidas = notificacaoService.listarNaoLidasPorUsuario(usuarioId);

            List<Map<String, Object>> lista = new ArrayList<>();
            for (Notificacao n : todas) {
                lista.add(notificacaoParaMapa(n));
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("notificacoes", lista);
            resp.put("naoLidas", naoLidas.size());
            enviarJson(exchange, 200, resp);
            return;
        }

        if (path.matches("^/api/notificacoes/\\d+/lida$") && "PUT".equals(method)) {
            int id = extrairId(path, 3);
            notificacaoService.marcarComoLida(id);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("mensagem", "Notificação marcada como lida.");
            enviarJson(exchange, 200, resp);
            return;
        }

        enviarErro(exchange, 404, "Endpoint não encontrado: " + method + " " + path);
    }

    // =========================================================================
    // SERIALIZAÇÃO DOS MODELOS DE DOMÍNIO
    // =========================================================================
    private Map<String, Object> usuarioParaMapa(Usuario u, boolean comReputacao) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("nome", u.getNome());
        m.put("email", u.getEmail());
        m.put("descricao", u.getDescricao() != null ? u.getDescricao() : "");

        List<Map<String, Object>> oferecidas = new ArrayList<>();
        for (Habilidade h : u.getHabilidadesOferecidas()) {
            oferecidas.add(habilidadeParaMapa(h));
        }
        List<Map<String, Object>> desejadas = new ArrayList<>();
        for (Habilidade h : u.getHabilidadesDesejadas()) {
            desejadas.add(habilidadeParaMapa(h));
        }
        m.put("habilidadesOferecidas", oferecidas);
        m.put("habilidadesDesejadas", desejadas);

        if (comReputacao) {
            List<Avaliacao> avs = avaliacaoService.listarAvaliacoesPorUsuario(u.getId());
            double rep = avaliacaoService.calcularReputacao(u.getId());
            m.put("reputacao", Math.round(rep * 100.0) / 100.0);
            m.put("totalAvaliacoes", avs.size());
        }
        return m;
    }

    private Map<String, Object> usuarioResumoParaMapa(Usuario u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("nome", u.getNome());
        m.put("email", u.getEmail());
        m.put("descricao", u.getDescricao() != null ? u.getDescricao() : "");
        return m;
    }

    private Map<String, Object> habilidadeParaMapa(Habilidade h) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", h.getId());
        m.put("nome", h.getNome());
        m.put("categoria", h.getCategoria());
        m.put("nivel", h.getNivel());
        return m;
    }

    private Map<String, Object> solicitacaoParaMapa(SolicitacaoTroca s, Troca trocaVinculada) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("solicitante", usuarioResumoParaMapa(s.getSolicitante()));
        m.put("destinatario", usuarioResumoParaMapa(s.getDestinatario()));
        m.put("habilidadeOferecida", habilidadeParaMapa(s.getHabilidadeOferecida()));
        m.put("habilidadeDesejada", habilidadeParaMapa(s.getHabilidadeDesejada()));
        m.put("status", s.getStatus());
        m.put("trocaId", trocaVinculada != null ? trocaVinculada.getId() : null);
        m.put("trocaStatus", trocaVinculada != null ? trocaVinculada.getStatus() : null);
        return m;
    }

    private Map<String, Object> trocaParaMapa(Troca t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("status", t.getStatus());
        m.put("solicitacao", solicitacaoParaMapa(t.getSolicitacao(), null));
        return m;
    }

    private Map<String, Object> avaliacaoParaMapa(Avaliacao a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("trocaId", a.getTroca().getId());
        m.put("avaliador", usuarioResumoParaMapa(a.getAvaliador()));
        m.put("avaliado", usuarioResumoParaMapa(a.getAvaliado()));
        m.put("nota", a.getNota());
        m.put("comentario", a.getComentario() != null ? a.getComentario() : "");
        return m;
    }

    private Map<String, Object> mensagemParaMapa(Mensagem msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", msg.getId());
        m.put("remetente", usuarioResumoParaMapa(msg.getRemetente()));
        m.put("destinatario", usuarioResumoParaMapa(msg.getDestinatario()));
        m.put("conteudo", msg.getConteudo());
        m.put("dataEnvio", msg.getDataEnvio() != null ? msg.getDataEnvio().format(DATA_FMT) : "");
        m.put("lida", msg.isLida());
        return m;
    }

    private Map<String, Object> notificacaoParaMapa(Notificacao n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("destinatarioId", n.getDestinatario().getId());
        String tipo = "TROCA";
        if (n instanceof NotificacaoMensagem) {
            tipo = "MENSAGEM";
        } else if (n instanceof NotificacaoAvaliacao) {
            tipo = "AVALIACAO";
        }
        m.put("tipo", tipo);
        m.put("mensagem", n.gerarMensagem());
        m.put("dataEnvio", n.getDataEnvio() != null ? n.getDataEnvio().format(DATA_FMT) : "");
        m.put("lida", n.isLida());
        return m;
    }

    // =========================================================================
    // UTILITÁRIOS HTTP & QUERY STRING
    // =========================================================================
    private int extrairId(String path, int segmentoIndex) {
        String[] partes = path.split("/");
        return Integer.parseInt(partes[segmentoIndex]);
    }

    private Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return params;
        }
        for (String par : rawQuery.split("&")) {
            int idx = par.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(par.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(par.substring(idx + 1), StandardCharsets.UTF_8);
                params.put(k, v);
            }
        }
        return params;
    }

    private int parseInt(String val, int padrao) {
        if (val == null || val.isBlank()) return padrao;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return padrao;
        }
    }

    private String str(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v == null ? null : String.valueOf(v);
    }

    private int inteiro(Map<String, Object> map, String key, int padrao) {
        Object v = map.get(key);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v instanceof String && !((String) v).isBlank()) {
            try {
                return Integer.parseInt(((String) v).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return padrao;
    }

    private double decimal(Map<String, Object> map, String key, double padrao) {
        Object v = map.get(key);
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        if (v instanceof String && !((String) v).isBlank()) {
            try {
                return Double.parseDouble(((String) v).trim().replace(',', '.'));
            } catch (NumberFormatException ignored) {
            }
        }
        return padrao;
    }

    private Map<String, Object> lerJsonObjeto(HttpExchange exchange) throws IOException {
        String body = lerCorpo(exchange);
        if (body.isBlank()) {
            throw new IllegalArgumentException("Corpo da requisição JSON vazio.");
        }
        Object parsed = new JsonParser(body).parse();
        if (!(parsed instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("O corpo da requisição deve ser um objeto JSON.");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) parsed;
        return map;
    }

    private Map<String, Object> lerJsonObjetoOptional(HttpExchange exchange) throws IOException {
        String body = lerCorpo(exchange);
        if (body.isBlank()) {
            return new LinkedHashMap<>();
        }
        Object parsed = new JsonParser(body).parse();
        if (parsed instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) parsed;
            return map;
        }
        return new LinkedHashMap<>();
    }

    private String lerCorpo(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            byte[] bytes = is.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private void enviarErro(HttpExchange exchange, int status, String mensagem) throws IOException {
        Map<String, Object> erro = new LinkedHashMap<>();
        erro.put("erro", mensagem != null ? mensagem : "Erro desconhecido.");
        enviarJson(exchange, status, erro);
    }

    private void enviarJson(HttpExchange exchange, int status, Object payload) throws IOException {
        String json = toJson(payload);
        enviarTexto(exchange, status, "application/json; charset=UTF-8", json);
    }

    private void enviarTexto(HttpExchange exchange, int status, String contentType, String texto) throws IOException {
        byte[] bytes = texto.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // =========================================================================
    // SERIALIZADOR E PARSER JSON NATIVOS (ZERO DEPENDÊNCIAS)
    // =========================================================================
    private static String toJson(Object value) {
        StringBuilder sb = new StringBuilder();
        escreverJson(value, sb);
        return sb.toString();
    }

    private static void escreverJson(Object value, StringBuilder sb) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String) {
            escreverString((String) value, sb);
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Map<?, ?>) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                escreverString(String.valueOf(entry.getKey()), sb);
                sb.append(':');
                escreverJson(entry.getValue(), sb);
            }
            sb.append('}');
        } else if (value instanceof Iterable<?>) {
            sb.append('[');
            boolean first = true;
            for (Object item : (Iterable<?>) value) {
                if (!first) sb.append(',');
                first = false;
                escreverJson(item, sb);
            }
            sb.append(']');
        } else {
            escreverString(String.valueOf(value), sb);
        }
    }

    private static void escreverString(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }

    private static class JsonParser {
        private final String input;
        private int pos = 0;

        JsonParser(String input) {
            this.input = input;
        }

        Object parse() {
            pularEspacos();
            Object valor = lerValor();
            pularEspacos();
            return valor;
        }

        private Object lerValor() {
            pularEspacos();
            if (pos >= input.length()) {
                throw new IllegalArgumentException("JSON inesperado no fim da entrada.");
            }
            char c = input.charAt(pos);
            if (c == '{') return lerObjeto();
            if (c == '[') return lerLista();
            if (c == '"') return lerString();
            if (c == 't' || c == 'f') return lerBoolean();
            if (c == 'n') return lerNull();
            if (c == '-' || (c >= '0' && c <= '9')) return lerNumero();
            throw new IllegalArgumentException("Caractere inesperado no JSON: " + c);
        }

        private Map<String, Object> lerObjeto() {
            Map<String, Object> map = new LinkedHashMap<>();
            pos++; // '{'
            pularEspacos();
            if (pos < input.length() && input.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (pos < input.length()) {
                pularEspacos();
                String chave = lerString();
                pularEspacos();
                esperar(':');
                Object valor = lerValor();
                map.put(chave, valor);
                pularEspacos();
                if (pos < input.length() && input.charAt(pos) == ',') {
                    pos++;
                } else {
                    break;
                }
            }
            esperar('}');
            return map;
        }

        private List<Object> lerLista() {
            List<Object> list = new ArrayList<>();
            pos++; // '['
            pularEspacos();
            if (pos < input.length() && input.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (pos < input.length()) {
                list.add(lerValor());
                pularEspacos();
                if (pos < input.length() && input.charAt(pos) == ',') {
                    pos++;
                } else {
                    break;
                }
            }
            esperar(']');
            return list;
        }

        private String lerString() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (pos < input.length()) {
                char c = input.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= input.length()) {
                        throw new IllegalArgumentException("Escape inválido no JSON.");
                    }
                    char esc = input.charAt(pos++);
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            String hex = input.substring(pos, Math.min(pos + 4, input.length()));
                            sb.append((char) Integer.parseInt(hex, 16));
                            pos += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("Sequência de escape inválida: \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("String JSON não fechada.");
        }

        private Number lerNumero() {
            int start = pos;
            if (input.charAt(pos) == '-') pos++;
            while (pos < input.length() && Character.isDigit(input.charAt(pos))) pos++;
            boolean isDecimal = false;
            if (pos < input.length() && input.charAt(pos) == '.') {
                isDecimal = true;
                pos++;
                while (pos < input.length() && Character.isDigit(input.charAt(pos))) pos++;
            }
            if (pos < input.length() && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
                isDecimal = true;
                pos++;
                if (pos < input.length() && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) pos++;
                while (pos < input.length() && Character.isDigit(input.charAt(pos))) pos++;
            }
            String numStr = input.substring(start, pos);
            return isDecimal ? Double.parseDouble(numStr) : Long.parseLong(numStr);
        }

        private Boolean lerBoolean() {
            if (input.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (input.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("Booleano inválido no JSON.");
        }

        private Object lerNull() {
            if (input.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw new IllegalArgumentException("Valor null inválido no JSON.");
        }

        private void esperar(char esperado) {
            pularEspacos();
            if (pos >= input.length() || input.charAt(pos) != esperado) {
                throw new IllegalArgumentException("Esperado '" + esperado + "' no JSON.");
            }
            pos++;
        }

        private void pularEspacos() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }
    }
}
