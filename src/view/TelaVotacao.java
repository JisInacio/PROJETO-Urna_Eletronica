package view;

import javax.swing.*;
import dao.CandidatoDAO;
import dao.CargoDAO;
import dao.PartidoDAO;
import model.Candidato;
import model.Cargo;
import model.Partido;
import model.Vice;
import java.awt.Image;
import java.util.ArrayList;
import dao.EleitorDAO;
import dao.EleicaoDAO;
import dao.UsuarioDAO;
import dao.VotoDAO;
import model.Eleitor;
import model.Usuario;
import model.Voto;
import java.util.Comparator;


public class TelaVotacao extends javax.swing.JFrame {
    
    
    
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaVotacao.class.getName());

    private int ID_ELEICAO = -1;
    
    // Controle do voto atual
    private String numeroDigitado = "";
    private boolean votoBranco = false;
    private int quantidadeDigitos = 4;
    private Candidato candidatoSelecionado = null;
    private boolean aguardandoAvanco = false;
    private boolean processandoVoto = false;
    private boolean consultaNumeroRealizada = false;
    
    // Controle dos cargos
    private ArrayList<Cargo> listaCargos = new ArrayList<>();
    private int indiceCargoAtual = 0;
    private Cargo cargoAtual = null;

    // DAOs
    private final CandidatoDAO candidatoDAO = new CandidatoDAO();
    private final CargoDAO cargoDAO = new CargoDAO();
    private final PartidoDAO partidoDAO = new PartidoDAO();
    private final EleitorDAO eleitorDAO = new EleitorDAO();
    private final EleicaoDAO eleicaoDAO = new EleicaoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final VotoDAO votoDAO = new VotoDAO();

    // Controle dos eleitores
    private ArrayList<Eleitor> listaEleitores = new ArrayList<>();
    private int indiceEleitorAtual = 0;
    private Eleitor eleitorAtual = null;

    // Controle geral
    private boolean votacaoEncerrada = false;
    
    private TelaSistema telaSistema;

    public TelaVotacao(TelaSistema telaSistema) {
        this.telaSistema = telaSistema;
        initComponents();
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                voltarParaSistema();
            }
        });
        
        botaoVoltarMenu.setVisible(false);

        atualizarNumero();

        JButton[] botoes = {
            botao0, botao1, botao2, botao3, botao4,
            botao5, botao6, botao7, botao8, botao9,
            BotaoBranco, BotaoCorrige, BotaoConfirma
        };

        for (JButton botao : botoes) {
            botao.setContentAreaFilled(false);
            botao.setOpaque(true);
            botao.setBorderPainted(false);
            botao.setFocusPainted(false);
        }

        limparDadosCandidato();

        carregarCargos();

        iniciarEleicao();
    }

    private TelaVotacao() {
        this(null);
    }
    
    
    // Encerra a votação e atualiza o banco de dados.
    private void finalizarVotacaoVisual(String mensagem) {

        try {
            if (!eleicaoDAO.encerrarEleicao(ID_ELEICAO)) {
                throw new java.sql.SQLException(
                        "Não foi possível encerrar a eleição no banco de dados."
                );
            }

            votacaoEncerrada = true;
            processandoVoto = false;

            habilitarTeclado(false);
            botaoEncerrar.setEnabled(false);
            botaoVoltarMenu.setVisible(true);

            eleitorAtual = null;
            cargoAtual = null;

            limparVoto();

            cargoNome.setText("VOTAÇÃO ENCERRADA");
            labelMensagem.setText("FIM DA VOTAÇÃO. OBRIGADO!");

            JOptionPane.showMessageDialog(
                    this,
                    mensagem,
                    "Votação encerrada",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao encerrar a eleição:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Encerra a interface quando não é possível iniciar a votação.
    private void encerrarInterface(String mensagem) {

        votacaoEncerrada = true;

        habilitarTeclado(false);
        botaoEncerrar.setEnabled(false);
        botaoVoltarMenu.setVisible(true);

        cargoAtual = null;
        eleitorAtual = null;

        cargoNome.setText("VOTAÇÃO INDISPONÍVEL");
        labelMensagem.setText(mensagem);

        JOptionPane.showMessageDialog(
                this,
                mensagem,
                "Votação indisponível",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Solicita confirmação e senha do administrador para encerrar.
    private void solicitarEncerramento() {

        if (votacaoEncerrada) {
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente encerrar a votação?",
                "Encerramento administrativo",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        JPasswordField campoSenha = new JPasswordField();

        int opcao = JOptionPane.showConfirmDialog(
                this,
                campoSenha,
                "Digite a senha do administrador",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String senhaDigitada = new String(campoSenha.getPassword());

            // Aceita a senha de qualquer administrador cadastrado.
            if (!votoDAO.verificarSenhaAdmin(senhaDigitada)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Senha incorreta.",
                        "Acesso negado",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            finalizarVotacaoVisual(
                    "A votação foi encerrada pelo administrador."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao encerrar a votação:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Inicia a eleição.
    private void iniciarEleicao() {
        
        

        try {
            ID_ELEICAO = eleicaoDAO.abrirEleicaoAtual();
            if (ID_ELEICAO == -1) {
                encerrarInterface("Não existe uma eleição aberta.");
                return;
            }

            if (!eleicaoDAO.verificarEleicaoAberta(ID_ELEICAO)) {
                encerrarInterface("Esta eleição não está aberta.");
                return;
            }
            
            int quantidadeCandidatos = candidatoDAO.contarCandidatosAtivos();

            if (quantidadeCandidatos == 0) {encerrarInterface("Não é possível iniciar a votação.\n"+ "Cadastre pelo menos um candidato ativo "+ "na eleição atual.");
                return;
            }

            if (listaCargos == null || listaCargos.isEmpty()) {
                encerrarInterface("Não existem cargos cadastrados.");
                return;
            }
            
            

            carregarEleitores();

            if (listaEleitores.isEmpty()) {
                encerrarInterface("Não existem eleitores cadastrados.");
                return;
            }

            botaoEncerrar.setEnabled(true);

            iniciarProximoEleitor();

        } catch (Exception e) {

            encerrarInterface(
                    "Erro ao iniciar a votação: " + e.getMessage()
            );
        }
    }

    // Carrega os eleitores da eleição aberta.
    private void carregarEleitores() throws java.sql.SQLException {

        eleitorDAO.vincularEleitoresNaEleicao(ID_ELEICAO);

        listaEleitores = eleitorDAO.listarParaEleicao(ID_ELEICAO);

        listaEleitores.sort(
                Comparator.comparingInt(Eleitor::getId_eleitor)
        );

        indiceEleitorAtual = 0;
    }

    // Localiza o próximo eleitor que ainda não votou.
    private void iniciarProximoEleitor() {

        if (votacaoEncerrada) {
            return;
        }

        eleitorAtual = null;

        while (indiceEleitorAtual < listaEleitores.size()) {

            Eleitor eleitor = listaEleitores.get(indiceEleitorAtual);
            indiceEleitorAtual++;

            if (!eleitor.isStatus_voto()) {
                eleitorAtual = eleitor;
                break;
            }
        }

        if (eleitorAtual == null) {

            finalizarVotacaoVisual(
                    "Todos os eleitores concluíram a votação!"
            );

            return;
        }

        indiceCargoAtual = 0;

        atualizarCargoAtual();

        if (cargoAtual == null) {
            habilitarTeclado(false);
            return;
        }

        limparVoto();
        habilitarTeclado(true);

        JOptionPane.showMessageDialog(
                this,
                "O próximo eleitor já pode se dirigir à urna.\n"
                + "A votação será iniciada.",
                "Urna pronta",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // O voto já foi gravado com o id do eleitor, então ele já consta como
    // "votou". Basta chamar o próximo.
    private void finalizarVotoEleitor() {
        iniciarProximoEleitor();
    }

    // Avança para o próximo cargo.
    private void avancarVotacao() {

        limparVoto();

        indiceCargoAtual++;

        if (indiceCargoAtual < listaCargos.size()) {

            atualizarCargoAtual();

        } else {

            finalizarVotoEleitor();
        }
    }

    // Registra o voto no banco de dados.
    private void registrarVotoAtual() throws Exception {

        String numeroVotado;
        String tipoVoto;

        if (votoBranco) {

            numeroVotado = "BRANCO";
            tipoVoto = "BRANCO";

        } else if (candidatoSelecionado == null) {

            numeroVotado = numeroDigitado;
            tipoVoto = "NULO";

        } else {

            numeroVotado = numeroDigitado;
            tipoVoto = "VALIDO";
        }

        String regiao = String.valueOf(comboEstado.getSelectedItem());

        Voto voto = new Voto(
                0,
                ID_ELEICAO,
                cargoAtual.getId_cargo(),
                numeroVotado,
                tipoVoto,
                "",
                regiao
        );

        if (!votoDAO.registrarVoto(voto, eleitorAtual.getId_eleitor())) {
            throw new java.sql.SQLException(
                    "O banco de dados não confirmou o registro do voto."
            );
        }
    }

    // Habilita ou desabilita os botões da urna.
    private void habilitarTeclado(boolean habilitar) {

        botao0.setEnabled(habilitar);
        botao1.setEnabled(habilitar);
        botao2.setEnabled(habilitar);
        botao3.setEnabled(habilitar);
        botao4.setEnabled(habilitar);
        botao5.setEnabled(habilitar);
        botao6.setEnabled(habilitar);
        botao7.setEnabled(habilitar);
        botao8.setEnabled(habilitar);
        botao9.setEnabled(habilitar);

        BotaoBranco.setEnabled(habilitar);
        BotaoCorrige.setEnabled(habilitar);
        BotaoConfirma.setEnabled(habilitar);
    }

    // Atualiza as barras de progresso dos cargos.
    private void atualizarBarrasProgresso() {

        javax.swing.JPanel[] barras = {
            jPanel21, jPanel30, jPanel32, jPanel34
        };

        for (int i = 0; i < barras.length; i++) {

            barras[i].setOpaque(true);

            barras[i].setVisible(i < listaCargos.size());

            if (i >= listaCargos.size()) {
                continue;
            }

            if (i < indiceCargoAtual) {

                barras[i].setBackground(
                        new java.awt.Color(92, 184, 92)
                );

            } else if (i == indiceCargoAtual) {

                barras[i].setBackground(
                        new java.awt.Color(249, 168, 37)
                );

            } else {

                barras[i].setBackground(java.awt.Color.BLACK);
            }
        }
    }

    // Adiciona um dígito ao número digitado.
    private void adicionarDigito(String numero) {

        if (cargoAtual == null || aguardandoAvanco || votoBranco) {
            return;
        }

        if (numeroDigitado.length() >= quantidadeDigitos) {
            labelMensagem.setText("TODOS OS DÍGITOS JÁ FORAM INFORMADOS.");
            return;
        }

        numeroDigitado += numero;

        atualizarNumero();

        if (numeroDigitado.length() == quantidadeDigitos) {

            buscarCandidato();

        } else {

            labelMensagem.setText("CONTINUE DIGITANDO O NÚMERO.");
        }
    }

    // Atualiza os campos numéricos da urna.
    private void atualizarNumero() {

        numero1.setText("");
        numero2.setText("");
        numero3.setText("");
        numero4.setText("");

        fundoPretoCampoNumero1.setVisible(quantidadeDigitos >= 1);
        fundoPretoCampoNumero2.setVisible(quantidadeDigitos >= 2);
        fundoPretoCampoNumero3.setVisible(quantidadeDigitos >= 3);
        fundoPretoCampoNumero4.setVisible(quantidadeDigitos >= 4);

        if (numeroDigitado.length() >= 1) {
            numero1.setText(numeroDigitado.substring(0, 1));
        }

        if (numeroDigitado.length() >= 2) {
            numero2.setText(numeroDigitado.substring(1, 2));
        }

        if (numeroDigitado.length() >= 3) {
            numero3.setText(numeroDigitado.substring(2, 3));
        }

        if (numeroDigitado.length() >= 4) {
            numero4.setText(numeroDigitado.substring(3, 4));
        }
    }

    // Limpa o voto atual.
    private void limparVoto() {

        numeroDigitado = "";
        votoBranco = false;
        consultaNumeroRealizada = false;
        candidatoSelecionado = null;
        aguardandoAvanco = false;

        atualizarNumero();
        limparDadosCandidato();

        labelMensagem.setText("AGUARDANDO VOTO...");
    }

    // Carrega os cargos cadastrados.
    private void carregarCargos() {

        try {

            listaCargos = cargoDAO.listarTodos();

            if (listaCargos == null) {
                listaCargos = new ArrayList<>();
            }

        } catch (Exception e) {

            listaCargos = new ArrayList<>();

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao carregar os cargos:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Atualiza o cargo que está sendo votado.
    private void atualizarCargoAtual() {

        if (indiceCargoAtual < 0
                || indiceCargoAtual >= listaCargos.size()) {

            cargoAtual = null;
            habilitarTeclado(false);
            return;
        }

        cargoAtual = listaCargos.get(indiceCargoAtual);

        quantidadeDigitos = cargoAtual.getQtd_digitos();

        if (quantidadeDigitos < 1 || quantidadeDigitos > 4) {

            cargoAtual = null;

            labelMensagem.setText(
                    "QUANTIDADE DE DÍGITOS INVÁLIDA PARA ESTE CARGO."
            );

            habilitarTeclado(false);
            return;
        }

        cargoNome.setText(cargoAtual.getNome());

        atualizarBarrasProgresso();
        limparVoto();

        labelMensagem.setText("AGUARDANDO VOTO...");
        habilitarTeclado(true);
    }

    private void buscarCandidato() {

        consultaNumeroRealizada = false;
        candidatoSelecionado = null;

        try {

            candidatoSelecionado = candidatoDAO.buscarPorNumero(
                    numeroDigitado,
                    cargoAtual.getId_cargo()
            );

            consultaNumeroRealizada = true;

            if (candidatoSelecionado == null) {

                limparDadosCandidato();

                labelMensagem.setText(
                        "NÚMERO NÃO ENCONTRADO. VOTO NULO."
                );

                return;
            }

            mostrarCandidato(candidatoSelecionado);

        } catch (Exception e) {

            candidatoSelecionado = null;
            consultaNumeroRealizada = false;

            limparDadosCandidato();

            labelMensagem.setText("ERRO AO CONSULTAR O CANDIDATO.");

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível consultar o candidato:\n"
                    + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void mostrarCandidato(Candidato candidato) {

        jLabel6.setVisible(true);
        jLabel1.setVisible(true);

        labelNomeCandidato1.setVisible(true);
        labelPartido.setVisible(true);
        labelFoto1.setVisible(true);
        labelCargoFoto.setVisible(true);

        labelNomeCandidato1.setText(candidato.getNome());

        // Exibe o cargo do candidato abaixo da foto.
        if (cargoAtual != null) {
            labelCargoFoto.setText(cargoAtual.getNome());
        } else {
            labelCargoFoto.setText("Cargo não encontrado");
        }

        try {

            Partido partido = partidoDAO.buscarPorId(
                    candidato.getId_partido()
            );

            if (partido != null) {
                labelPartido.setText(partido.getSigla());
            } else {
                labelPartido.setText("PARTIDO NÃO ENCONTRADO");
            }

        } catch (Exception e) {

            labelPartido.setText("ERRO AO CONSULTAR PARTIDO");
        }

        mostrarImagem(labelFoto1, candidato.getCaminho_foto());

        Vice vice = candidato.getVice();

        if (vice != null) {

            jLabel12.setVisible(true);
            jLabel13.setVisible(true);
            labelFoto.setVisible(true);

            jLabel13.setText(vice.getNome());

            mostrarImagem(labelFoto, vice.getCaminho_foto());

        } else {

            jLabel12.setVisible(false);
            jLabel13.setVisible(false);
            labelFoto.setVisible(false);
        }

        labelMensagem.setText("CANDIDATO ENCONTRADO.");
    }

    // Carrega e redimensiona uma imagem.
    private void mostrarImagem(javax.swing.JLabel label, String caminho) {

        if (caminho == null || caminho.trim().isEmpty()) {
            label.setIcon(null);
            label.setText("Sem foto");
            return;
        }

        try {

            java.io.File arquivoImagem = resolverCaminhoImagem(caminho);

            if (arquivoImagem == null || !arquivoImagem.exists()) {
                label.setIcon(null);
                label.setText("Foto não encontrada");
                return;
            }

            java.awt.image.BufferedImage imagemOriginal
                    = javax.imageio.ImageIO.read(arquivoImagem);

            if (imagemOriginal == null) {
                label.setIcon(null);
                label.setText("Sem foto");
                return;
            }

            int largura = label.getWidth();
            int altura = label.getHeight();

            if (largura <= 0 || altura <= 0) {
                java.awt.Dimension tamanho = label.getPreferredSize();
                largura = tamanho.width;
                altura = tamanho.height;
            }

            largura -= 4;
            altura -= 4;

            if (largura <= 0 || altura <= 0) {
                label.setIcon(null);
                label.setText("Sem foto");
                return;
            }

            double proporcao = Math.min(
                    (double) largura / imagemOriginal.getWidth(),
                    (double) altura / imagemOriginal.getHeight()
            );

            int novaLargura = Math.max(
                    1, (int) (imagemOriginal.getWidth() * proporcao)
            );

            int novaAltura = Math.max(
                    1, (int) (imagemOriginal.getHeight() * proporcao)
            );

            Image imagemRedimensionada = imagemOriginal.getScaledInstance(
                    novaLargura,
                    novaAltura,
                    Image.SCALE_SMOOTH
            );

            label.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            label.setVerticalAlignment(javax.swing.SwingConstants.CENTER);

            label.setText("");
            label.setIcon(new ImageIcon(imagemRedimensionada));

        } catch (Exception e) {

            label.setIcon(null);
            label.setText("Erro ao carregar foto");

            System.out.println(
                    "Erro ao carregar imagem: " + e.getMessage()
            );
        }
    }
    
    // Limpa e oculta as informações do candidato.
    private void limparDadosCandidato() {

        candidatoSelecionado = null;

        jLabel6.setVisible(false);
        jLabel1.setVisible(false);

        labelNomeCandidato1.setVisible(false);
        labelPartido.setVisible(false);
        labelFoto1.setVisible(false);
        labelCargoFoto.setVisible(false);

        labelNomeCandidato1.setText("");
        labelPartido.setText("");

        labelFoto1.setIcon(null);
        labelFoto1.setText("foto do candidato");

        labelFoto.setIcon(null);
        labelFoto.setText("foto do vice");

        jLabel12.setVisible(false);
        jLabel13.setVisible(false);
        labelFoto.setVisible(false);
    }

    // Valida, registra e confirma o voto.
    private void confirmarVotoVisual() {

        if (votacaoEncerrada || eleitorAtual == null
                || processandoVoto) {
            return;
        }

        if (cargoAtual == null) {
            return;
        }

        if (!votoBranco && numeroDigitado.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Digite um número ou escolha BRANCO.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!votoBranco && numeroDigitado.length() < quantidadeDigitos) {

            JOptionPane.showMessageDialog(
                    this,
                    "Faltam dígitos: este cargo tem "
                    + quantidadeDigitos + ".",
                    "Número incompleto",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!votoBranco && !consultaNumeroRealizada) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível verificar o número digitado.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String mensagemConfirmacao;

        if (votoBranco) {

            mensagemConfirmacao
                    = "VOCÊ ESCOLHEU VOTO EM BRANCO.\n\n"
                    + "Deseja confirmar seu voto?";

        } else if (candidatoSelecionado == null) {

            mensagemConfirmacao
                    = "NÚMERO DIGITADO: " + numeroDigitado + "\n\n"
                    + "CANDIDATO NÃO ENCONTRADO.\n"
                    + "SEU VOTO SERÁ REGISTRADO COMO NULO.\n\n"
                    + "Deseja confirmar seu voto?";

        } else {

            mensagemConfirmacao
                    = "CANDIDATO: " + candidatoSelecionado.getNome() + "\n"
                    + "PARTIDO: " + labelPartido.getText() + "\n"
                    + "NÚMERO: " + numeroDigitado + "\n\n"
                    + "Deseja confirmar seu voto?";
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                mensagemConfirmacao,
                "Confirmação de voto",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (resposta != JOptionPane.YES_OPTION) {

            labelMensagem.setText(
                    "VOTO NÃO CONFIRMADO. VOCÊ PODE CORRIGIR."
            );

            return;
        }

        processandoVoto = true;
        habilitarTeclado(false);

        try {

            registrarVotoAtual();

            JOptionPane.showMessageDialog(
                    this,
                    "VOTO CONFIRMADO!",
                    "Confirmação",
                    JOptionPane.INFORMATION_MESSAGE
            );

            avancarVotacao();

        } catch (Exception e) {

            habilitarTeclado(true);

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível registrar o voto:\n"
                    + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            processandoVoto = false;
        }
    }
    
    
    private void voltarParaSistema() {

        if (telaSistema != null) {
            telaSistema.setVisible(true);
            telaSistema.atualizarIndicadores();
        }

        dispose();
    }
    
    
    private static java.io.File obterPastaProjeto() {

        java.io.File pasta = new java.io.File(
                System.getProperty("user.dir")
        ).getAbsoluteFile();

        for (int i = 0; i < 8 && pasta != null; i++) {

            java.io.File imagens = new java.io.File(pasta, "Imagens");

            if (imagens.isDirectory()) {
                return pasta;
            }

            pasta = pasta.getParentFile();
        }

        return new java.io.File(System.getProperty("user.dir"))
                .getAbsoluteFile();
    }

    private java.io.File resolverCaminhoImagem(String caminho) {

        if (caminho == null || caminho.trim().isEmpty()) {
            return null;
        }

        caminho = caminho.trim();

        java.io.File original = new java.io.File(caminho);

        if (original.isAbsolute() && original.exists()) {
            return original;
        }

        String normalizado = caminho.replace("\\", "/");

        int indice = normalizado.toLowerCase().lastIndexOf("/imagens/");

        if (indice >= 0) {
            normalizado = normalizado.substring(indice + 9);
        } else if (normalizado.toLowerCase().startsWith("imagens/")) {
            normalizado = normalizado.substring(8);
        }

        // Reconhece os caminhos antigos.
        if (normalizado.startsWith("Candidatos/")) {
            normalizado = normalizado.substring("Candidatos/".length());
        } else if (normalizado.startsWith("Vices/")) {
            normalizado = normalizado.substring("Vices/".length());
        }

        return new java.io.File(
                new java.io.File(obterPastaProjeto(), "Imagens"),
                normalizado.replace("/", java.io.File.separator)
        );
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton3 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        jPanel28 = new javax.swing.JPanel();
        jPanel27 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        jPanel25 = new javax.swing.JPanel();
        jPanel26 = new javax.swing.JPanel();
        jPanel29 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        comboEstado = new javax.swing.JComboBox<>();
        cargoNome = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jPanel22 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        labelPartido = new javax.swing.JLabel();
        labelNomeCandidato1 = new javax.swing.JLabel();
        labelFoto = new javax.swing.JLabel();
        labelCargoFoto = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        labelFoto1 = new javax.swing.JLabel();
        labelMensagem = new javax.swing.JLabel();
        jPanel30 = new javax.swing.JPanel();
        jPanel31 = new javax.swing.JPanel();
        jPanel32 = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        jPanel34 = new javax.swing.JPanel();
        jPanel35 = new javax.swing.JPanel();
        fundoPretoCampoNumero1 = new javax.swing.JPanel();
        fundoBrancoCampoNumero1 = new javax.swing.JPanel();
        numero1 = new javax.swing.JLabel();
        fundoPretoCampoNumero2 = new javax.swing.JPanel();
        fundoBrancoCampoNumero2 = new javax.swing.JPanel();
        numero2 = new javax.swing.JLabel();
        fundoPretoCampoNumero3 = new javax.swing.JPanel();
        fundoBrancoCampoNumero3 = new javax.swing.JPanel();
        numero3 = new javax.swing.JLabel();
        fundoPretoCampoNumero4 = new javax.swing.JPanel();
        fundoBrancoCampoNumero4 = new javax.swing.JPanel();
        numero4 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        botao2 = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        botao3 = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        botao1 = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        botao5 = new javax.swing.JButton();
        jPanel12 = new javax.swing.JPanel();
        botao6 = new javax.swing.JButton();
        jPanel13 = new javax.swing.JPanel();
        botao4 = new javax.swing.JButton();
        jPanel16 = new javax.swing.JPanel();
        botao7 = new javax.swing.JButton();
        jPanel15 = new javax.swing.JPanel();
        botao9 = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        botao8 = new javax.swing.JButton();
        jPanel17 = new javax.swing.JPanel();
        botao0 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        BotaoCorrige = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        BotaoBranco = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        BotaoConfirma = new javax.swing.JButton();
        botaoEncerrar = new javax.swing.JButton();
        botaoVoltarMenu = new javax.swing.JButton();

        jButton3.setText("jButton3");

        jLabel2.setText("jLabel2");

        jPanel24.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel24Layout = new javax.swing.GroupLayout(jPanel24);
        jPanel24.setLayout(jPanel24Layout);
        jPanel24Layout.setHorizontalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 160, Short.MAX_VALUE)
        );
        jPanel24Layout.setVerticalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        jPanel28.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel28Layout = new javax.swing.GroupLayout(jPanel28);
        jPanel28.setLayout(jPanel28Layout);
        jPanel28Layout.setHorizontalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 160, Short.MAX_VALUE)
        );
        jPanel28Layout.setVerticalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        jPanel27.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel27Layout = new javax.swing.GroupLayout(jPanel27);
        jPanel27.setLayout(jPanel27Layout);
        jPanel27Layout.setHorizontalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 120, Short.MAX_VALUE)
        );
        jPanel27Layout.setVerticalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 10, Short.MAX_VALUE)
        );

        jPanel23.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel25Layout = new javax.swing.GroupLayout(jPanel25);
        jPanel25.setLayout(jPanel25Layout);
        jPanel25Layout.setHorizontalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 112, Short.MAX_VALUE)
        );
        jPanel25Layout.setVerticalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 170, Short.MAX_VALUE)
            .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel23Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel25, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel23Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel25, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        jPanel26.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel29Layout = new javax.swing.GroupLayout(jPanel29);
        jPanel29.setLayout(jPanel29Layout);
        jPanel29Layout.setHorizontalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 112, Short.MAX_VALUE)
        );
        jPanel29Layout.setVerticalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 170, Short.MAX_VALUE)
            .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel26Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel29, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel26Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(233, 231, 221));
        jPanel1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jPanel1.setPreferredSize(new java.awt.Dimension(1300, 720));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel1.setText("Partido:");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 290, -1, 40));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Estado :");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 60, -1, -1));

        comboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "AC", "AL", "AM", "AP", "BA", "CE", "DF", "ES", "GO", "MA", "MG", "MS", "MT", "PA", "PB", "PE", "PI", "PR", "RJ", "RN", "RO", "RR", "RS", "SC", "SE", "SP", "TO" }));
        comboEstado.setBorder(null);
        comboEstado.addActionListener(this::comboEstadoActionPerformed);
        jPanel3.add(comboEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 60, 60, 25));

        cargoNome.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        cargoNome.setText("Cargo");
        jPanel3.add(cargoNome, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel7.setText("para confirmar este voto");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 550, 210, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel8.setText("Aperte a tecla:");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 520, 130, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("CONFIRMA");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 550, 100, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setText(" para reiniciar este voto");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 580, 210, -1));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setText("CORRIGE");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 580, 80, -1));

        jPanel21.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 112, Short.MAX_VALUE)
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 140, Short.MAX_VALUE)
            .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel21Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 12, Short.MAX_VALUE)
            .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel21Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        jPanel3.add(jPanel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 10, 140, 10));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel5.setText("Numero :");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, -1, 40));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel6.setText("Nome:");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 250, -1, 40));

        labelPartido.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        labelPartido.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelPartido.setText("PARTIDO");
        labelPartido.setToolTipText("");
        jPanel3.add(labelPartido, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 300, -1, -1));

        labelNomeCandidato1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        labelNomeCandidato1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelNomeCandidato1.setText("NOME DO CANDIDATO");
        labelNomeCandidato1.setToolTipText("");
        jPanel3.add(labelNomeCandidato1, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 260, -1, -1));

        labelFoto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFoto.setText("foto do candidato");
        labelFoto.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFoto.setOpaque(true);
        jPanel3.add(labelFoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 430, 55, 65));

        labelCargoFoto.setText("cargo do candidato");
        jPanel3.add(labelCargoFoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 400, -1, -1));

        jLabel12.setText("Vice-presidente");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 450, -1, -1));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("NOME DO VICE");
        jPanel3.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 470, -1, -1));

        labelFoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFoto1.setText("foto do candidato");
        labelFoto1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFoto1.setOpaque(true);
        jPanel3.add(labelFoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 270, 100, 120));

        labelMensagem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelMensagem.setForeground(new java.awt.Color(102, 51, 0));
        labelMensagem.setText("AGUARDANDO VOTO...");
        jPanel3.add(labelMensagem, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 340, -1, -1));

        jPanel30.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel31Layout = new javax.swing.GroupLayout(jPanel31);
        jPanel31.setLayout(jPanel31Layout);
        jPanel31Layout.setHorizontalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 112, Short.MAX_VALUE)
        );
        jPanel31Layout.setVerticalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel30Layout = new javax.swing.GroupLayout(jPanel30);
        jPanel30.setLayout(jPanel30Layout);
        jPanel30Layout.setHorizontalGroup(
            jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 145, Short.MAX_VALUE)
            .addGroup(jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel30Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel31, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel30Layout.setVerticalGroup(
            jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel30Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel31, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        jPanel3.add(jPanel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, 145, 10));

        jPanel32.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel33Layout = new javax.swing.GroupLayout(jPanel33);
        jPanel33.setLayout(jPanel33Layout);
        jPanel33Layout.setHorizontalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 112, Short.MAX_VALUE)
        );
        jPanel33Layout.setVerticalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel32Layout = new javax.swing.GroupLayout(jPanel32);
        jPanel32.setLayout(jPanel32Layout);
        jPanel32Layout.setHorizontalGroup(
            jPanel32Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 145, Short.MAX_VALUE)
            .addGroup(jPanel32Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel32Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel33, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel32Layout.setVerticalGroup(
            jPanel32Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel32Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel32Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel33, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        jPanel3.add(jPanel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 10, 145, 10));

        jPanel34.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel35Layout = new javax.swing.GroupLayout(jPanel35);
        jPanel35.setLayout(jPanel35Layout);
        jPanel35Layout.setHorizontalGroup(
            jPanel35Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 112, Short.MAX_VALUE)
        );
        jPanel35Layout.setVerticalGroup(
            jPanel35Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel34Layout = new javax.swing.GroupLayout(jPanel34);
        jPanel34.setLayout(jPanel34Layout);
        jPanel34Layout.setHorizontalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 145, Short.MAX_VALUE)
            .addGroup(jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel34Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel35, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel34Layout.setVerticalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel34Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel35, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        jPanel3.add(jPanel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 10, 145, 10));

        fundoPretoCampoNumero1.setBackground(new java.awt.Color(0, 0, 0));

        fundoBrancoCampoNumero1.setBackground(new java.awt.Color(255, 255, 255));

        numero1.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        numero1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout fundoBrancoCampoNumero1Layout = new javax.swing.GroupLayout(fundoBrancoCampoNumero1);
        fundoBrancoCampoNumero1.setLayout(fundoBrancoCampoNumero1Layout);
        fundoBrancoCampoNumero1Layout.setHorizontalGroup(
            fundoBrancoCampoNumero1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 82, Short.MAX_VALUE)
            .addGroup(fundoBrancoCampoNumero1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(fundoBrancoCampoNumero1Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(numero1, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        fundoBrancoCampoNumero1Layout.setVerticalGroup(
            fundoBrancoCampoNumero1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 104, Short.MAX_VALUE)
            .addGroup(fundoBrancoCampoNumero1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(fundoBrancoCampoNumero1Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(numero1, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout fundoPretoCampoNumero1Layout = new javax.swing.GroupLayout(fundoPretoCampoNumero1);
        fundoPretoCampoNumero1.setLayout(fundoPretoCampoNumero1Layout);
        fundoPretoCampoNumero1Layout.setHorizontalGroup(
            fundoPretoCampoNumero1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, fundoPretoCampoNumero1Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
        fundoPretoCampoNumero1Layout.setVerticalGroup(
            fundoPretoCampoNumero1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fundoPretoCampoNumero1Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );

        jPanel3.add(fundoPretoCampoNumero1, new org.netbeans.lib.awtextra.AbsoluteConstraints(83, 120, -1, -1));

        fundoPretoCampoNumero2.setBackground(new java.awt.Color(0, 0, 0));

        fundoBrancoCampoNumero2.setBackground(new java.awt.Color(255, 255, 255));

        numero2.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        numero2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout fundoBrancoCampoNumero2Layout = new javax.swing.GroupLayout(fundoBrancoCampoNumero2);
        fundoBrancoCampoNumero2.setLayout(fundoBrancoCampoNumero2Layout);
        fundoBrancoCampoNumero2Layout.setHorizontalGroup(
            fundoBrancoCampoNumero2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(numero2, javax.swing.GroupLayout.DEFAULT_SIZE, 82, Short.MAX_VALUE)
        );
        fundoBrancoCampoNumero2Layout.setVerticalGroup(
            fundoBrancoCampoNumero2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(numero2, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout fundoPretoCampoNumero2Layout = new javax.swing.GroupLayout(fundoPretoCampoNumero2);
        fundoPretoCampoNumero2.setLayout(fundoPretoCampoNumero2Layout);
        fundoPretoCampoNumero2Layout.setHorizontalGroup(
            fundoPretoCampoNumero2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, fundoPretoCampoNumero2Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
        fundoPretoCampoNumero2Layout.setVerticalGroup(
            fundoPretoCampoNumero2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fundoPretoCampoNumero2Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );

        jPanel3.add(fundoPretoCampoNumero2, new org.netbeans.lib.awtextra.AbsoluteConstraints(177, 120, -1, -1));

        fundoPretoCampoNumero3.setBackground(new java.awt.Color(0, 0, 0));

        fundoBrancoCampoNumero3.setBackground(new java.awt.Color(255, 255, 255));

        numero3.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        numero3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout fundoBrancoCampoNumero3Layout = new javax.swing.GroupLayout(fundoBrancoCampoNumero3);
        fundoBrancoCampoNumero3.setLayout(fundoBrancoCampoNumero3Layout);
        fundoBrancoCampoNumero3Layout.setHorizontalGroup(
            fundoBrancoCampoNumero3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(numero3, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        fundoBrancoCampoNumero3Layout.setVerticalGroup(
            fundoBrancoCampoNumero3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(numero3, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout fundoPretoCampoNumero3Layout = new javax.swing.GroupLayout(fundoPretoCampoNumero3);
        fundoPretoCampoNumero3.setLayout(fundoPretoCampoNumero3Layout);
        fundoPretoCampoNumero3Layout.setHorizontalGroup(
            fundoPretoCampoNumero3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, fundoPretoCampoNumero3Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
        fundoPretoCampoNumero3Layout.setVerticalGroup(
            fundoPretoCampoNumero3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fundoPretoCampoNumero3Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );

        jPanel3.add(fundoPretoCampoNumero3, new org.netbeans.lib.awtextra.AbsoluteConstraints(271, 120, -1, -1));

        fundoPretoCampoNumero4.setBackground(new java.awt.Color(0, 0, 0));

        fundoBrancoCampoNumero4.setBackground(new java.awt.Color(255, 255, 255));

        numero4.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        numero4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout fundoBrancoCampoNumero4Layout = new javax.swing.GroupLayout(fundoBrancoCampoNumero4);
        fundoBrancoCampoNumero4.setLayout(fundoBrancoCampoNumero4Layout);
        fundoBrancoCampoNumero4Layout.setHorizontalGroup(
            fundoBrancoCampoNumero4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(numero4, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        fundoBrancoCampoNumero4Layout.setVerticalGroup(
            fundoBrancoCampoNumero4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(numero4, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout fundoPretoCampoNumero4Layout = new javax.swing.GroupLayout(fundoPretoCampoNumero4);
        fundoPretoCampoNumero4.setLayout(fundoPretoCampoNumero4Layout);
        fundoPretoCampoNumero4Layout.setHorizontalGroup(
            fundoPretoCampoNumero4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, fundoPretoCampoNumero4Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
        fundoPretoCampoNumero4Layout.setVerticalGroup(
            fundoPretoCampoNumero4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fundoPretoCampoNumero4Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(fundoBrancoCampoNumero4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );

        jPanel3.add(fundoPretoCampoNumero4, new org.netbeans.lib.awtextra.AbsoluteConstraints(365, 120, -1, -1));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
                .addGap(3, 3, 3))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 15, -1, -1));

        jPanel8.setBackground(new java.awt.Color(74, 85, 96));

        botao2.setBackground(new java.awt.Color(74, 85, 96));
        botao2.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao2.setForeground(new java.awt.Color(255, 255, 255));
        botao2.setText("2");
        botao2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao2.addActionListener(this::botao2ActionPerformed);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao2, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(747, 15, -1, 150));

        jPanel9.setBackground(new java.awt.Color(74, 85, 96));

        botao3.setBackground(new java.awt.Color(74, 85, 96));
        botao3.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao3.setForeground(new java.awt.Color(255, 255, 255));
        botao3.setText("3");
        botao3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao3.addActionListener(this::botao3ActionPerformed);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao3, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao3, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(854, 15, -1, -1));

        jPanel10.setBackground(new java.awt.Color(74, 85, 96));

        botao1.setBackground(new java.awt.Color(74, 85, 96));
        botao1.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao1.setForeground(new java.awt.Color(255, 255, 255));
        botao1.setText("1\n");
        botao1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao1.addActionListener(this::botao1ActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao1, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 15, -1, 150));

        jPanel11.setBackground(new java.awt.Color(74, 85, 96));

        botao5.setBackground(new java.awt.Color(74, 85, 96));
        botao5.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao5.setForeground(new java.awt.Color(255, 255, 255));
        botao5.setText("5");
        botao5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao5.addActionListener(this::botao5ActionPerformed);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao5, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao5, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(747, 171, -1, -1));

        jPanel12.setBackground(new java.awt.Color(74, 85, 96));

        botao6.setBackground(new java.awt.Color(74, 85, 96));
        botao6.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao6.setForeground(new java.awt.Color(255, 255, 255));
        botao6.setText("6");
        botao6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao6.addActionListener(this::botao6ActionPerformed);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao6, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao6, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(854, 171, -1, -1));

        jPanel13.setBackground(new java.awt.Color(74, 85, 96));

        botao4.setBackground(new java.awt.Color(74, 85, 96));
        botao4.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao4.setForeground(new java.awt.Color(255, 255, 255));
        botao4.setText("4");
        botao4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao4.addActionListener(this::botao4ActionPerformed);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao4, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao4, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 171, -1, -1));

        jPanel16.setBackground(new java.awt.Color(74, 85, 96));

        botao7.setBackground(new java.awt.Color(74, 85, 96));
        botao7.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao7.setForeground(new java.awt.Color(255, 255, 255));
        botao7.setText("7");
        botao7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao7.addActionListener(this::botao7ActionPerformed);

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao7, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao7, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 327, -1, -1));

        jPanel15.setBackground(new java.awt.Color(74, 85, 96));

        botao9.setBackground(new java.awt.Color(74, 85, 96));
        botao9.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao9.setForeground(new java.awt.Color(255, 255, 255));
        botao9.setText("9");
        botao9.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao9.addActionListener(this::botao9ActionPerformed);

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao9, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao9, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(854, 327, -1, -1));

        jPanel14.setBackground(new java.awt.Color(74, 85, 96));

        botao8.setBackground(new java.awt.Color(74, 85, 96));
        botao8.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao8.setForeground(new java.awt.Color(255, 255, 255));
        botao8.setText("8");
        botao8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao8.addActionListener(this::botao8ActionPerformed);

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao8, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao8, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(747, 327, -1, -1));

        jPanel17.setBackground(new java.awt.Color(74, 85, 96));

        botao0.setBackground(new java.awt.Color(74, 85, 96));
        botao0.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        botao0.setForeground(new java.awt.Color(255, 255, 255));
        botao0.setText("0");
        botao0.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botao0.addActionListener(this::botao0ActionPerformed);

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao0, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE)
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(botao0, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(747, 489, -1, -1));

        jPanel4.setBackground(new java.awt.Color(249, 168, 37));

        BotaoCorrige.setBackground(new java.awt.Color(249, 168, 37));
        BotaoCorrige.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        BotaoCorrige.setText("CORRIGE");
        BotaoCorrige.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BotaoCorrige.addActionListener(this::BotaoCorrigeActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(BotaoCorrige, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BotaoCorrige, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(961, 171, -1, -1));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        BotaoBranco.setBackground(new java.awt.Color(249, 249, 249));
        BotaoBranco.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        BotaoBranco.setText("BRANCO");
        BotaoBranco.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BotaoBranco.addActionListener(this::BotaoBrancoActionPerformed);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BotaoBranco, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BotaoBranco, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(961, 15, -1, 150));

        jPanel6.setBackground(new java.awt.Color(92, 184, 92));

        BotaoConfirma.setBackground(new java.awt.Color(92, 184, 92));
        BotaoConfirma.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        BotaoConfirma.setText("CONFIRMA");
        BotaoConfirma.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BotaoConfirma.addActionListener(this::BotaoConfirmaActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(BotaoConfirma, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BotaoConfirma, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(961, 327, -1, 312));

        botaoEncerrar.setBackground(new java.awt.Color(255, 51, 51));
        botaoEncerrar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        botaoEncerrar.setText("Encerrar Votação");
        botaoEncerrar.addActionListener(this::botaoEncerrarActionPerformed);
        jPanel1.add(botaoEncerrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 650, 200, 40));

        botaoVoltarMenu.setBackground(new java.awt.Color(255, 153, 51));
        botaoVoltarMenu.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        botaoVoltarMenu.setText("Voltar ao menu");
        botaoVoltarMenu.addActionListener(this::botaoVoltarMenuActionPerformed);
        jPanel1.add(botaoVoltarMenu, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 650, 190, 40));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1182, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 694, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BotaoBrancoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BotaoBrancoActionPerformed

            if (cargoAtual == null || aguardandoAvanco) {
            return;
        }

        if (!numeroDigitado.isEmpty()) {
            labelMensagem.setText("APERTE CORRIGE ANTES DE SELECIONAR BRANCO.");
            return;
        }

        votoBranco = true;
        limparDadosCandidato();

        labelMensagem.setText("VOTO EM BRANCO.");
    }//GEN-LAST:event_BotaoBrancoActionPerformed

    private void botao1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao1ActionPerformed
        adicionarDigito("1");
        
    }//GEN-LAST:event_botao1ActionPerformed

    private void comboEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboEstadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboEstadoActionPerformed

    private void botao2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao2ActionPerformed
        adicionarDigito("2");
    }//GEN-LAST:event_botao2ActionPerformed

    private void botao3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao3ActionPerformed
       adicionarDigito("3");

    }//GEN-LAST:event_botao3ActionPerformed

    private void botao4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao4ActionPerformed
        adicionarDigito("4");

    }//GEN-LAST:event_botao4ActionPerformed

    private void botao5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao5ActionPerformed
        adicionarDigito("5");

    }//GEN-LAST:event_botao5ActionPerformed

    private void botao6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao6ActionPerformed
        adicionarDigito("6");

    }//GEN-LAST:event_botao6ActionPerformed

    private void botao7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao7ActionPerformed
        adicionarDigito("7");

    }//GEN-LAST:event_botao7ActionPerformed

    private void botao8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao8ActionPerformed
        adicionarDigito("8");

    }//GEN-LAST:event_botao8ActionPerformed

    private void botao9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao9ActionPerformed
        adicionarDigito("9");

    }//GEN-LAST:event_botao9ActionPerformed

    private void botao0ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botao0ActionPerformed
        adicionarDigito("0");

    }//GEN-LAST:event_botao0ActionPerformed

    private void BotaoCorrigeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BotaoCorrigeActionPerformed
        limparVoto();
                       
    }//GEN-LAST:event_BotaoCorrigeActionPerformed

    private void BotaoConfirmaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BotaoConfirmaActionPerformed
        
        confirmarVotoVisual();
        
        { 
        }    }//GEN-LAST:event_BotaoConfirmaActionPerformed

    private void botaoEncerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoEncerrarActionPerformed
        solicitarEncerramento();

    }//GEN-LAST:event_botaoEncerrarActionPerformed

    private void botaoVoltarMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoVoltarMenuActionPerformed
        voltarParaSistema();


    }//GEN-LAST:event_botaoVoltarMenuActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info :
                    javax.swing.UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

        } catch (ReflectiveOperationException |
                 javax.swing.UnsupportedLookAndFeelException ex) {

            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {new TelaVotacao().setVisible(true);});
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BotaoBranco;
    private javax.swing.JButton BotaoConfirma;
    private javax.swing.JButton BotaoCorrige;
    private javax.swing.JButton botao0;
    private javax.swing.JButton botao1;
    private javax.swing.JButton botao2;
    private javax.swing.JButton botao3;
    private javax.swing.JButton botao4;
    private javax.swing.JButton botao5;
    private javax.swing.JButton botao6;
    private javax.swing.JButton botao7;
    private javax.swing.JButton botao8;
    private javax.swing.JButton botao9;
    private javax.swing.JButton botaoEncerrar;
    private javax.swing.JButton botaoVoltarMenu;
    private javax.swing.JLabel cargoNome;
    private javax.swing.JComboBox<String> comboEstado;
    private javax.swing.JPanel fundoBrancoCampoNumero1;
    private javax.swing.JPanel fundoBrancoCampoNumero2;
    private javax.swing.JPanel fundoBrancoCampoNumero3;
    private javax.swing.JPanel fundoBrancoCampoNumero4;
    private javax.swing.JPanel fundoPretoCampoNumero1;
    private javax.swing.JPanel fundoPretoCampoNumero2;
    private javax.swing.JPanel fundoPretoCampoNumero3;
    private javax.swing.JPanel fundoPretoCampoNumero4;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel35;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel labelCargoFoto;
    private javax.swing.JLabel labelFoto;
    private javax.swing.JLabel labelFoto1;
    private javax.swing.JLabel labelMensagem;
    private javax.swing.JLabel labelNomeCandidato1;
    private javax.swing.JLabel labelPartido;
    private javax.swing.JLabel numero1;
    private javax.swing.JLabel numero2;
    private javax.swing.JLabel numero3;
    private javax.swing.JLabel numero4;
    // End of variables declaration//GEN-END:variables
}
