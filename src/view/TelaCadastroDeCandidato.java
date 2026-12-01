package view;

import javax.swing.JOptionPane;

public class TelaCadastroDeCandidato extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCadastroDeCandidato.class.getName());

    private String caminhoFotoCandidato;
    private String caminhoFotoVice;
    private java.util.ArrayList<model.Cargo> listaCargos = new java.util.ArrayList<>();
    private java.util.ArrayList<model.Partido> listaPartidos = new java.util.ArrayList<>();
    private TelaGerenciar telaGerenciar;
    private model.Candidato candidatoEdicao;
    
    // Caminho da pasta de imagens configurado no computador.
    private static final java.io.File PASTA_PROJETO = obterPastaProjeto();

    private static final String PASTA_IMAGENS
            = new java.io.File(PASTA_PROJETO, "Imagens").getAbsolutePath();
    
    private TelaSistema telaSistema;

    public TelaCadastroDeCandidato(TelaSistema telaSistema) {
        initComponents();

        this.telaSistema = telaSistema;
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {

                if (telaGerenciar != null) {
                    telaGerenciar.setLocationRelativeTo(null);
                    telaGerenciar.setVisible(true);

                } else if (telaSistema != null) {
                    telaSistema.setLocationRelativeTo(null);
                    telaSistema.setVisible(true);
                }
            }
        });

        carregarCargos();
        carregarPartidos();

        configurarPlaceholder(campoNome, "Nome do candidato");
        configurarPlaceholder(campoVice, "Nome do vice");

        permitirApenasNumeros(campoNumero);

        // Configura a aparência do combo de cargos.
        comboCargos.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected javax.swing.JButton createArrowButton() {
                javax.swing.JButton botao = new javax.swing.plaf.basic.BasicArrowButton(
                        javax.swing.SwingConstants.SOUTH,
                        java.awt.Color.WHITE,
                        java.awt.Color.WHITE,
                        java.awt.Color.DARK_GRAY,
                        java.awt.Color.WHITE
                );

                botao.setBorder(javax.swing.BorderFactory.createMatteBorder(
                        0, 1, 0, 0, java.awt.Color.LIGHT_GRAY
                ));

                return botao;
            }

            @Override
            protected javax.swing.plaf.basic.ComboPopup createPopup() {
                javax.swing.plaf.basic.BasicComboPopup popup
                        = new javax.swing.plaf.basic.BasicComboPopup(comboBox);

                popup.getList().setBackground(java.awt.Color.WHITE);
                popup.getList().setForeground(java.awt.Color.BLACK);
                popup.getList().setSelectionBackground(new java.awt.Color(230, 230, 230));
                popup.getList().setSelectionForeground(java.awt.Color.BLACK);
                popup.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY));

                return popup;
            }

            @Override
            public void paintCurrentValueBackground(
                    java.awt.Graphics g,
                    java.awt.Rectangle bounds,
                    boolean hasFocus
            ) {
                g.setColor(java.awt.Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            public void paintCurrentValue(
                    java.awt.Graphics g,
                    java.awt.Rectangle bounds,
                    boolean hasFocus
            ) {
                javax.swing.ListCellRenderer renderer = comboBox.getRenderer();

                java.awt.Component c = renderer.getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false
                );

                c.setFont(comboBox.getFont());
                c.setForeground(java.awt.Color.BLACK);
                c.setBackground(java.awt.Color.WHITE);

                currentValuePane.paintComponent(
                        g, c, comboBox,
                        bounds.x, bounds.y,
                        bounds.width, bounds.height,
                        c instanceof javax.swing.JPanel
                );
            }
        });
        
        

        comboCargos.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY));
        comboCargos.setBackground(java.awt.Color.WHITE);
        comboCargos.setOpaque(true);

        comboCargos.addActionListener(e -> atualizarCampoVice());

        jRadioButton2.addActionListener(e -> atualizarVisibilidadeVice());

        jRadioButton2.setVisible(true);
        jRadioButton3.setVisible(true);

        mostrarVice(false);

        configurarSelecaoFoto(labelFotoVice);
        configurarSelecaoFoto(labelFotoCandidato);
    }
    
    public TelaCadastroDeCandidato(TelaGerenciar telaGerenciar) {

        this((TelaSistema) null);

        this.telaGerenciar = telaGerenciar;
    }

    private TelaCadastroDeCandidato() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
    public TelaCadastroDeCandidato(TelaGerenciar telaGerenciar, model.Candidato candidato) {

        this((TelaSistema) null);

        this.telaGerenciar = telaGerenciar;
        this.candidatoEdicao = candidato;

        preencherCamposEdicao(candidato);
    }
    
    private void preencherCamposEdicao(model.Candidato candidato) {

        campoNome.setText(candidato.getNome());
        campoNome.setForeground(java.awt.Color.BLACK);

        campoCPF.setText(candidato.getCpf());
        campoNumero.setText(candidato.getNumero());

        // Seleciona o cargo.
        for (model.Cargo cargo : listaCargos) {
            if (cargo.getId_cargo() == candidato.getId_cargo()) {
                comboCargos.setSelectedItem(cargo.getNome());
                break;
            }
        }

        // Seleciona o partido.
        for (int i = 0; i < listaPartidos.size(); i++) {
            if (listaPartidos.get(i).getId_partido() == candidato.getId_partido()) {
                comboPartidos.setSelectedIndex(i);
                break;
            }
        }

        // Carrega a fotografia do candidato.
        caminhoFotoCandidato = candidato.getCaminho_foto();
        
        // Preenche os dados do vice, caso existam.
        if (candidato.getVice() != null) {

            jRadioButton2.setSelected(true);

            campoVice.setText(candidato.getVice().getNome());
            campoVice.setForeground(java.awt.Color.BLACK);

            caminhoFotoVice = candidato.getVice().getCaminho_foto();

            atualizarVisibilidadeVice();

        } else {

            jRadioButton3.setSelected(true);
            atualizarVisibilidadeVice();
        }

        // Carrega as fotografias depois que os campos foram preenchidos.
        javax.swing.SwingUtilities.invokeLater(() -> {
            exibirFoto(caminhoFotoCandidato, labelFotoCandidato);

            if (caminhoFotoVice != null) {
                exibirFoto(caminhoFotoVice, labelFotoVice);
            }
        });
    }
    
    private java.io.File obterArquivoFoto(String caminho) {

        java.io.File arquivo = new java.io.File(caminho);

        // Se o caminho já existir, utiliza diretamente.
        if (arquivo.exists()) {
            return arquivo;
        }

        // Tenta localizar o caminho relativo a partir da pasta do projeto.
        return new java.io.File(
                System.getProperty("user.dir"),
                caminho
        );
    }
    
    private void exibirFoto(String caminho, javax.swing.JLabel label) {

        if (caminho == null || caminho.isEmpty()) {
            return;
        }

        try {
            java.io.File arquivo = resolverCaminhoImagem(caminho);
            
            if (!arquivo.exists()) {
                JOptionPane.showMessageDialog(this,
                        "Fotografia não encontrada: " + caminho);
                return;
            }

            java.awt.image.BufferedImage imagem = javax.imageio.ImageIO.read(resolverCaminhoImagem(caminho));

            if (imagem == null) {
                return;
            }

            int largura = label.getWidth() - 4;
            int altura = label.getHeight() - 4;

            double proporcao = Math.min(
                    (double) largura / imagem.getWidth(),
                    (double) altura / imagem.getHeight()
            );

            int novaLargura = Math.max(1, (int) (imagem.getWidth() * proporcao));
            int novaAltura = Math.max(1, (int) (imagem.getHeight() * proporcao));

            java.awt.Image redimensionada = imagem.getScaledInstance(
                    novaLargura,
                    novaAltura,
                    java.awt.Image.SCALE_SMOOTH
            );

            label.setIcon(new javax.swing.ImageIcon(redimensionada));
            label.setText("");

        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar a fotografia: " + e.getMessage());
        }
    }

    //Metódo para limpar os campos
    private void limparCampos() {

        // Restaura os textos de indicação dos campos
        campoNome.setText("Nome do candidato");
        campoNome.setForeground(java.awt.Color.GRAY);

        campoVice.setText("Nome do vice");
        campoVice.setForeground(java.awt.Color.GRAY);

        // Limpa os demais campos
        campoCPF.setText("");
        campoNumero.setText("");

        // Desmarca as opções de vice
        jRadioButton2.setSelected(false);
        jRadioButton3.setSelected(false);

        // Apaga os caminhos das fotos armazenados
        caminhoFotoCandidato = null;
        caminhoFotoVice = null;

        // Remove as imagens e restaura os textos de indicação
        labelFotoCandidato.setIcon(null);
        labelFotoCandidato.setText("Selecionar Foto");
        labelFotoVice.setIcon(null);
        labelFotoVice.setText("Selecionar Foto");
        
        mostrarVice(false);
    }

   
    
    private void atualizarCampoVice() {

        // Limpa a escolha e os dados do vice ao trocar de cargo.
        buttonGroup1.clearSelection();

        campoVice.setText("Nome do vice");
        campoVice.setForeground(java.awt.Color.GRAY);

        caminhoFotoVice = null;
        labelFotoVice.setIcon(null);
        labelFotoVice.setText("Selecionar Foto");

        mostrarVice(false);
    }


    
    
    private void atualizarVisibilidadeVice() {
        model.Cargo cargo = buscarCargoSelecionado();

        if (cargo == null) {
            mostrarVice(false);
            return;
        }

        boolean permiteVice = cargo.getNome().equalsIgnoreCase("Presidente")
                || cargo.getNome().equalsIgnoreCase("Governador");

        // Os campos só aparecem quando o cargo permite vice e Sim está marcado.
        mostrarVice(permiteVice && jRadioButton2.isSelected());
    }
    

    private void permitirApenasNumeros(javax.swing.JTextField campo) {
        campo.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char caractere = evt.getKeyChar();

                if (!Character.isDigit(caractere) && caractere != '\b') {
                    evt.consume();
                }
            }
        });
    }

    private void configurarPlaceholder(javax.swing.JTextField campo, String texto) {
        campo.setForeground(java.awt.Color.GRAY);
        campo.setText(texto);

        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (campo.getText().equals(texto)) {
                    campo.setText("");
                    campo.setForeground(java.awt.Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (campo.getText().trim().isEmpty()) {
                    campo.setText(texto);
                    campo.setForeground(java.awt.Color.GRAY);
                }
            }
        });
    }

    // Carrega os cargos disponíveis no banco.
    private void carregarCargos() {

        comboCargos.removeAllItems();

        try {
            dao.CargoDAO cargoDAO = new dao.CargoDAO();
            listaCargos = cargoDAO.listarTodos();

            for (model.Cargo cargo : listaCargos) {
                comboCargos.addItem(cargo.getNome());
            }

            if (listaCargos.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Nenhum cargo encontrado no banco de dados."
                );
            }

        } catch (java.sql.SQLException e) {

            javax.swing.JOptionPane.showMessageDialog(this, "Erro ao carregar os cargos: " + e.getMessage());
        }

    }

    // Carrega os partidos cadastrados no banco de dados
    private void carregarPartidos() {
        try {
            dao.PartidoDAO partidoDAO = new dao.PartidoDAO();
            listaPartidos = partidoDAO.listarTodos();

            comboPartidos.removeAllItems();

            for (model.Partido partido : listaPartidos) {
                comboPartidos.addItem(partido.getSigla() + " - " + partido.getNome_partido());
            }

        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Erro ao carregar partidos: " + e.getMessage());
        }
    }

    // Localiza um partido pelo nome, sigla ou número.
    private model.Partido buscarPartido(String texto) {

        try {
            dao.PartidoDAO partidoDAO = new dao.PartidoDAO();

            java.util.ArrayList<model.Partido> partidos = partidoDAO.listarTodos();

            for (model.Partido partido : partidos) {
                if (partido.getNome_partido().equalsIgnoreCase(texto.trim()) || partido.getSigla().equalsIgnoreCase(texto.trim()) || String.valueOf(partido.getNumero_partido()).equals(texto.trim())) {

                    return partido;
                }
            }

        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Erro ao buscar partido: " + e.getMessage()
            );
        }

        return null;
    }

    // Retorna o objeto Cargo correspondente à opção selecionada.
    private model.Cargo buscarCargoSelecionado() {

        Object selecionado = comboCargos.getSelectedItem();

        if (selecionado == null) {
            return null;
        }

        for (model.Cargo cargo : listaCargos) {

            if (cargo.getNome().equals(selecionado.toString())) {
                return cargo;
            }
        }

        return null;
    }

    // Valida o CPF por meio do cálculo dos dígitos verificadores.
    private boolean validarCPF(String cpf) {

        cpf = cpf.replaceAll("\\D", "");
        
        if (cpf.length() != 11) {
            return false;
        }

        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        int soma = 0;

        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }

        int primeiroDigito = 11 - (soma % 11);

        if (primeiroDigito >= 10) {
            primeiroDigito = 0;
        }

        if (primeiroDigito != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }

        soma = 0;

        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }

        int segundoDigito = 11 - (soma % 11);

        if (segundoDigito >= 10) {
            segundoDigito = 0;
        }

        return segundoDigito == Character.getNumericValue(cpf.charAt(10));
    }

    
    
    // Valida os dados e as regras necessárias para o cadastro.
    private java.util.ArrayList<String> validarCampos() throws java.sql.SQLException {

        java.util.ArrayList<String> erros = new java.util.ArrayList<>();

        String nome = campoNome.getText().trim();
        String cpf = campoCPF.getText().trim();
        String numero = campoNumero.getText().trim();

        model.Cargo cargo = buscarCargoSelecionado();

        // Verifica o nome do candidato.
        if (nome.isEmpty() || nome.equals("Nome do candidato")) {
            erros.add("Preencha o nome completo do candidato.");
        }

        // Verifica o CPF.
        if (cpf.isEmpty() || cpf.equals("000.000.000-00")) {
            erros.add("Preencha o CPF do candidato.");
        } else if (!validarCPF(cpf)) {
            erros.add("O CPF informado é inválido.");
        }

        // Verifica o número do candidato.
        if (numero.isEmpty() || numero.equals("00")) {
            erros.add("Preencha o número do candidato.");
        }

        // Verifica se um partido foi selecionado.
        model.Partido partido = null;

        if (comboPartidos.getSelectedIndex() == -1) {
            erros.add("Selecione um partido.");
        } else {
            partido = listaPartidos.get(comboPartidos.getSelectedIndex());
        }

        // Verifica se o número corresponde ao partido.
        if (partido != null && !numero.isEmpty()) {
            String numeroPartido = String.format(
                    "%02d", partido.getNumero_partido()
            );

            if (!numero.startsWith(numeroPartido)) {
                erros.add("O número do candidato deve começar com "
                        + numeroPartido + ", que é o número do partido.");
            }
        }

        // Verifica a quantidade de dígitos exigida pelo cargo.
        if (cargo == null) {
            erros.add("Selecione um cargo.");
        } else if (!numero.isEmpty()) {
            int quantidadeDigitos = cargo.getQtd_digitos();

            if (numero.length() != quantidadeDigitos) {
                erros.add("Para o cargo de " + cargo.getNome()
                        + ", o número deve ter exatamente "
                        + quantidadeDigitos + " dígitos.");
            }
        }

        // Verifica a fotografia do candidato.
        if (caminhoFotoCandidato == null) {
            erros.add("Selecione a fotografia do candidato.");
        }

        // Verifica as regras de cadastro do vice.
        if (cargo != null) {

            boolean permiteVice = cargo.getNome().equalsIgnoreCase("Presidente")
                    || cargo.getNome().equalsIgnoreCase("Governador");

            if (permiteVice) {

                if (!jRadioButton2.isSelected() && !jRadioButton3.isSelected()) {
                    erros.add("Informe se o candidato possui vice.");
                }

                if (jRadioButton2.isSelected()) {

                    String nomeVice = campoVice.getText().trim();

                    if (nomeVice.isEmpty() || nomeVice.equals("Nome do vice")) {
                        erros.add("Preencha o nome do vice.");
                    }

                    if (caminhoFotoVice == null) {
                        erros.add("Selecione a fotografia do vice.");
                    }
                }

            } else if (jRadioButton2.isSelected()) {
                erros.add("O cargo de " + cargo.getNome()
                        + " não permite cadastro de vice.");
            }
        }

        // Verifica se o CPF ou o número já estão cadastrados.
        dao.CandidatoDAO candidatoDAO = new dao.CandidatoDAO();

        int idCargo = cargo != null ? cargo.getId_cargo() : -1;

        int idAtual = candidatoEdicao != null
                ? candidatoEdicao.getId_candidato()
                : 0;

        if (!cpf.isEmpty() && validarCPF(cpf)) {
            if (candidatoDAO.cpfJaCadastrado(cpf, idAtual)) {
                erros.add("Já existe um candidato cadastrado com esse CPF.");
            }
        }

        if (!numero.isEmpty() && idCargo != -1) {
            if (candidatoDAO.numeroJaCadastrado(numero, idCargo, idAtual)) {
                erros.add("Já existe um candidato cadastrado com esse número.");
            }
        }

        return erros;
    }

    


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel7 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        comboCargos = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        campoNome = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        campoNumero = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        labelFotoVice = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        campoVice = new javax.swing.JTextField();
        labelFotoCandidato = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        botaoCancelar = new javax.swing.JButton();
        botaoCadastrar = new javax.swing.JButton();
        campoCPF = new javax.swing.JFormattedTextField();
        comboPartidos = new javax.swing.JComboBox<>();

        jPanel7.setBackground(new java.awt.Color(153, 153, 153));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1100, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 50, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(233, 231, 221));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Segoe UI Emoji", 1, 38)); // NOI18N
        jLabel4.setText("Cadastro de Candidato");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 30, -1, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Cargo da candidatura");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, 33));

        comboCargos.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        comboCargos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Presidente", "Deputado Estadual", "Deputado Federal", "Governador" }));
        jPanel3.add(comboCargos, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 119, 1052, 35));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Dados do candidato");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, -1, 33));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel3.setText("Nome Completo");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 211, 221, 32));

        campoNome.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        campoNome.setText("Nome do Cadidato");
        campoNome.addActionListener(this::campoNomeActionPerformed);
        jPanel3.add(campoNome, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 245, 1052, 35));
        campoNome.getAccessibleContext().setAccessibleName("");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel5.setText("CPF");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 292, 221, 32));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel6.setText("  Número");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 370, 221, 32));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel7.setText("Partido");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(556, 370, 221, 32));
        jPanel3.add(campoNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 410, 530, 41));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("Fotografia do vice :");
        jLabel8.setEnabled(false);
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 540, 250, 80));

        labelFotoVice.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFotoVice.setText("Selecionar Foto");
        labelFotoVice.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFotoVice.setEnabled(false);
        labelFotoVice.setOpaque(true);
        jPanel3.add(labelFotoVice, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 530, 130, 110));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("O cadidato possui vice?");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(333, 494, -1, 33));

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));
        jPanel4.setPreferredSize(new java.awt.Dimension(3, 175));

        jPanel6.setBackground(new java.awt.Color(0, 0, 0));
        jPanel6.setPreferredSize(new java.awt.Dimension(3, 175));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 175, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(324, 463, -1, -1));

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jRadioButton2.setText("Sim");
        jPanel3.add(jRadioButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(403, 539, -1, -1));

        buttonGroup1.add(jRadioButton3);
        jRadioButton3.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jRadioButton3.setText("Não");
        jRadioButton3.addActionListener(this::jRadioButton3ActionPerformed);
        jPanel3.add(jRadioButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(403, 575, 60, -1));

        jPanel5.setBackground(new java.awt.Color(0, 0, 0));
        jPanel5.setPreferredSize(new java.awt.Dimension(3, 175));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 175, Short.MAX_VALUE)
        );

        jPanel3.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 470, -1, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel10.setText("Nome Completo");
        jLabel10.setEnabled(false);
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 460, 221, 32));

        campoVice.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        campoVice.setText("Nome do Vice");
        campoVice.setEnabled(false);
        campoVice.addActionListener(this::campoViceActionPerformed);
        jPanel3.add(campoVice, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 490, 466, 35));

        labelFotoCandidato.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFotoCandidato.setText("Selecionar Foto");
        labelFotoCandidato.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFotoCandidato.setOpaque(true);
        jPanel3.add(labelFotoCandidato, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 500, 120, 140));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setText("Fotografia do candidato");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 460, -1, 33));

        botaoCancelar.setBackground(new java.awt.Color(255, 51, 51));
        botaoCancelar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoCancelar.setForeground(new java.awt.Color(255, 255, 255));
        botaoCancelar.setText("CANCELAR");
        botaoCancelar.addActionListener(this::botaoCancelarActionPerformed);
        jPanel3.add(botaoCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 600, 120, 30));

        botaoCadastrar.setBackground(new java.awt.Color(51, 255, 0));
        botaoCadastrar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoCadastrar.setForeground(new java.awt.Color(255, 255, 255));
        botaoCadastrar.setText("CADASTRAR");
        botaoCadastrar.addActionListener(this::botaoCadastrarActionPerformed);
        jPanel3.add(botaoCadastrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 540, 120, 30));

        try {
            campoCPF.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("###.###.###-##")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        campoCPF.setText("000.000.000-00");
        campoCPF.setPreferredSize(new java.awt.Dimension(170, 31));
        jPanel3.add(campoCPF, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 1052, 35));

        jPanel3.add(comboPartidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 410, 510, 41));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 650, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 1110, 660));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 1150, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 720, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void campoNomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_campoNomeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_campoNomeActionPerformed

    private void jRadioButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton3ActionPerformed
        mostrarVice(false);
    }//GEN-LAST:event_jRadioButton3ActionPerformed

    private void campoViceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_campoViceActionPerformed

    }//GEN-LAST:event_campoViceActionPerformed

    private void botaoCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoCancelarActionPerformed


        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente cancelar e voltar?",
                "Cancelar operação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (resposta == JOptionPane.YES_OPTION) {

            if (telaGerenciar != null) {

                // Se estiver editando, volta para a lista.
                if (candidatoEdicao != null) {
                    new TelaVerCandidatos(telaGerenciar, "EDITAR").setVisible(true);
                } // Se for um cadastro novo, volta ao gerenciamento.
                else {
                    telaGerenciar.setVisible(true);
                }

            } else if (telaSistema != null) {
                telaSistema.setVisible(true);
            }

            dispose();
        }
    

    }//GEN-LAST:event_botaoCancelarActionPerformed

    private void botaoCadastrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoCadastrarActionPerformed

       
        try {

            java.util.ArrayList<String> erros = validarCampos();

            if (!erros.isEmpty()) {

                StringBuilder mensagem = new StringBuilder(
                        "Não foi possível cadastrar o candidato.\n\n"
                        + "Corrija os seguintes problemas:\n"
                );

                for (String erro : erros) {
                    mensagem.append("\n• ").append(erro);
                }

                JOptionPane.showMessageDialog(
                        this,
                        mensagem.toString(),
                        "Erros no cadastro",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            model.Partido partido
                    = listaPartidos.get(comboPartidos.getSelectedIndex());

            model.Cargo cargo = buscarCargoSelecionado();

            model.Vice vice = null;

            if (jRadioButton2.isSelected()) {
                vice = new model.Vice(
                        campoVice.getText().trim(),
                        caminhoFotoVice
                );
            }

            dao.CandidatoDAO candidatoDAO = new dao.CandidatoDAO();

            int idCandidato = candidatoEdicao != null
                    ? candidatoEdicao.getId_candidato()
                    : 0;

            model.Candidato candidato = new model.Candidato(
                    idCandidato,
                    campoNumero.getText().trim(),
                    campoNome.getText().trim(),
                    campoCPF.getText().trim(),
                    partido.getId_partido(),
                    cargo.getId_cargo(),
                    caminhoFotoCandidato,
                    vice,
                    true
            );

            boolean editando = candidatoEdicao != null;

            int resposta = JOptionPane.showConfirmDialog(
                    this,
                    "Nome: " + candidato.getNome()
                    + "\nCPF: " + candidato.getCpf()
                    + "\nCargo: " + cargo.getNome()
                    + "\nPartido: " + partido.getSigla()
                    + "\nNúmero: " + candidato.getNumero()
                    + (vice != null ? "\nVice: " + vice.getNome() : "")
                    + (editando
                            ? "\n\nDeseja confirmar as alterações?"
                            : "\n\nDeseja confirmar o cadastro?"),
                    "Confirmar operação",
                    JOptionPane.YES_NO_OPTION
            );

            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }

            if (editando) {

                candidatoDAO.atualizar(candidato);

                JOptionPane.showMessageDialog(
                        this,
                        "Candidato atualizado com sucesso!"
                );

                new TelaVerCandidatos(
                        telaGerenciar,
                        "EDITAR"
                ).setVisible(true);

                dispose();

            } else {

                candidatoDAO.cadastrar(candidato);

                JOptionPane.showMessageDialog(
                        this,
                        "Candidato cadastrado com sucesso!"
                );

                limparCampos();
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao salvar candidato:\n\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    

    



    }//GEN-LAST:event_botaoCadastrarActionPerformed

    // Mostra ou oculta os campos do vice
    private void mostrarVice(boolean mostrar) {

        jLabel8.setVisible(mostrar);
        labelFotoVice.setVisible(mostrar);
        jLabel10.setVisible(mostrar);
        campoVice.setVisible(mostrar);

        jLabel8.setEnabled(mostrar);
        labelFotoVice.setEnabled(mostrar);
        jLabel10.setEnabled(mostrar);
        campoVice.setEnabled(mostrar);
    }

    
    private String salvarFotoNoDrive(java.io.File arquivo, boolean ehVice)
            throws java.io.IOException {

        java.io.File destino = new java.io.File(PASTA_IMAGENS);

        if (!destino.exists() && !destino.mkdirs()) {
            throw new java.io.IOException(
                    "Não foi possível criar a pasta: " + destino.getAbsolutePath()
            );
        }

        if (!destino.isDirectory() || !destino.canWrite()) {
            throw new java.io.IOException(
                    "A pasta Imagens está indisponível ou sem permissão de escrita."
            );
        }

        String nomeArquivo;

        // Se a imagem já estiver dentro da pasta Imagens, não precisa copiá-la.
        if (arquivo.getCanonicalFile().getParentFile()
                .equals(destino.getCanonicalFile())) {

            nomeArquivo = arquivo.getName();

        } else {

            String extensao = "";
            int indicePonto = arquivo.getName().lastIndexOf(".");

            if (indicePonto >= 0) {
                extensao = arquivo.getName().substring(indicePonto);
            }

            nomeArquivo = "foto_"
                    + java.util.UUID.randomUUID()
                    + extensao;

            java.io.File arquivoDestino = new java.io.File(destino, nomeArquivo);

            java.nio.file.Files.copy(
                    arquivo.toPath(),
                    arquivoDestino.toPath()
            );
        }

        // O banco recebe somente o caminho relativo.
        return "Imagens/" + nomeArquivo;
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

        // Aproveita o caminho antigo se ele ainda existir.
        if (original.isAbsolute() && original.exists()) {
            return original;
        }

        String normalizado = caminho.replace("\\", "/");

        // Procura a pasta Imagens dentro de caminhos antigos.
        int indice = normalizado.toLowerCase().lastIndexOf("/imagens/");

        if (indice >= 0) {
            normalizado = normalizado.substring(indice + 9);
        } else if (normalizado.toLowerCase().startsWith("imagens/")) {
            normalizado = normalizado.substring(8);
        }

        // Compatibilidade com as antigas pastas Candidatos e Vices.
        if (normalizado.startsWith("Candidatos/")) {
            normalizado = normalizado.substring("Candidatos/".length());
        } else if (normalizado.startsWith("Vices/")) {
            normalizado = normalizado.substring("Vices/".length());
        }

        java.io.File arquivo = new java.io.File(
                PASTA_IMAGENS,
                normalizado.replace("/", java.io.File.separator)
        );

        return arquivo;
    }


    private void configurarSelecaoFoto(javax.swing.JLabel label) {
        label.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (label.isEnabled()) {
                    selecionarFoto(label);
                }
            }
        });
    }

    
    // Abre o seletor de arquivos e exibe a imagem escolhida no label
    private void selecionarFoto(javax.swing.JLabel label) {

        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();

        chooser.setDialogTitle("Selecionar Foto");

        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Imagens (*.jpg, *.jpeg, *.png, *.gif)",
                "jpg", "jpeg", "png", "gif"
        ));

        if (chooser.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File arquivo = chooser.getSelectedFile();

        try {
            // Verifica se o arquivo selecionado é uma imagem válida.
            java.awt.image.BufferedImage imagemOriginal = javax.imageio.ImageIO.read(arquivo);

            if (imagemOriginal == null) {
                throw new java.io.IOException(
                        "O arquivo selecionado não é uma imagem válida."
                );
            }

            // Salva a fotografia na pasta correspondente.
            String caminhoSalvo = salvarFotoNoDrive(arquivo, false);
            
            // Calcula o tamanho da imagem sem alterar sua proporção.
            int largura = label.getWidth() - 4;
            int altura = label.getHeight() - 4;

            double proporcao = Math.min((double) largura / imagemOriginal.getWidth(), (double) altura / imagemOriginal.getHeight()
            );

            int novaLargura = Math.max(1, (int) (imagemOriginal.getWidth() * proporcao));
            int novaAltura = Math.max(1, (int) (imagemOriginal.getHeight() * proporcao));

            java.awt.Image imagemRedimensionada = imagemOriginal.getScaledInstance(novaLargura,novaAltura,java.awt.Image.SCALE_SMOOTH);

            // Atualiza a fotografia exibida na tela.
            label.setIcon(new javax.swing.ImageIcon(imagemRedimensionada));
            label.setText("");

            // Armazena o caminho da fotografia selecionada.
            if (label == labelFotoCandidato) {
                caminhoFotoCandidato = caminhoSalvo;
            } else if (label == labelFotoVice) {
                caminhoFotoVice = caminhoSalvo;
            }

        } catch (java.io.IOException e) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível selecionar a fotografia:\n" + e.getMessage(),
                    "Erro ao selecionar foto",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }


    public static void main(String args[]) {
        
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton botaoCadastrar;
    private javax.swing.JButton botaoCancelar;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JFormattedTextField campoCPF;
    private javax.swing.JTextField campoNome;
    private javax.swing.JTextField campoNumero;
    private javax.swing.JTextField campoVice;
    private javax.swing.JComboBox<String> comboCargos;
    private javax.swing.JComboBox<String> comboPartidos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JLabel labelFotoCandidato;
    private javax.swing.JLabel labelFotoVice;
    // End of variables declaration//GEN-END:variables
}
