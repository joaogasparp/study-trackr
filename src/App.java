import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Disciplina;
import model.SessaoEstudo;
import model.Tarefa;
import util.FileHandler;

/**
 * Classe principal da aplicação StudyTrackr
 */
public class App extends JFrame {
    private FileHandler fileHandler;
    private List<Disciplina> disciplinas;
    private List<SessaoEstudo> sessoes;
    private List<Tarefa> tarefas;
    
    // Componentes da interface
    private JTabbedPane tabbedPane;
    private DefaultTableModel modeloDisciplinas;
    private DefaultTableModel modeloSessoes;
    private DefaultTableModel modeloTarefas;
    private JLabel lblStatus;
    private JLabel lblTotalDisciplinas;
    private JLabel lblHorasHoje;
    private JLabel lblTarefasPendentes;

    public App() {
        super("StudyTrackr - Gestor de Estudo Pessoal");
        
        // Inicializar dados
        fileHandler = new FileHandler();
        disciplinas = new ArrayList<>();
        sessoes = new ArrayList<>();
        tarefas = new ArrayList<>();
        
        carregarDados();
        
        // Configurar interface
        configurarInterface();
        carregarDadosNaInterface();
        
        // Configurações da janela
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Adicionar evento para salvar ao fechar
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                salvarDados();
                System.exit(0);
            }
        });
    }
    
    private void carregarDados() {
        try {
            disciplinas.addAll(fileHandler.carregarDisciplinas());
            sessoes.addAll(fileHandler.carregarSessoes(disciplinas));
            tarefas.addAll(fileHandler.carregarTarefas(disciplinas));
            
            // Se não há disciplinas, criar algumas de exemplo
            if (disciplinas.isEmpty()) {
                criarDisciplinasExemplo();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void criarDisciplinasExemplo() {
        disciplinas.add(new Disciplina("Programação", "#3498db", "💻"));
        disciplinas.add(new Disciplina("Matemática", "#e74c3c", "📐"));
        disciplinas.add(new Disciplina("Física", "#9b59b6", "⚛️"));
        salvarDados();
    }
    
    private void salvarDados() {
        try {
            fileHandler.salvarDisciplinas(disciplinas);
            fileHandler.salvarSessoes(sessoes, disciplinas);
            fileHandler.salvarTarefas(tarefas);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar dados: " + e.getMessage());
        }
    }
    
    private void configurarInterface() {
        setLayout(new BorderLayout());
        
        // Painel superior com título e estatísticas resumidas
        JPanel painelSuperior = criarPainelSuperior();
        add(painelSuperior, BorderLayout.NORTH);
        
        // Abas principais
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Início", criarPainelInicio());
        tabbedPane.addTab("Disciplinas", criarPainelDisciplinas());
        tabbedPane.addTab("Sessões", criarPainelSessoes());
        tabbedPane.addTab("Tarefas", criarPainelTarefas());
        tabbedPane.addTab("Estatísticas", criarPainelEstatisticas());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Barra de status
        lblStatus = new JLabel("Pronto");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(lblStatus, BorderLayout.SOUTH);
    }
    
    private JPanel criarPainelSuperior() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titulo = new JLabel("StudyTrackr");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        titulo.setForeground(new Color(44, 62, 80));
        painel.add(titulo, BorderLayout.WEST);
        
        return painel;
    }
    
    private JPanel criarPainelInicio() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel bemVindo = new JLabel("Bem-vindo ao StudyTrackr!");
        bemVindo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        bemVindo.setForeground(new Color(52, 73, 94));
        
        JLabel descricao = new JLabel("<html>Organize seus estudos, acompanhe seu progresso e alcance seus objetivos acadêmicos.</html>");
        descricao.setForeground(new Color(127, 140, 141));
        
        // Estatísticas resumidas
        JPanel painelEstatisticas = new JPanel(new GridLayout(1, 3, 15, 15));
        painelEstatisticas.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        lblTotalDisciplinas = new JLabel("0 disciplinas", SwingConstants.CENTER);
        lblHorasHoje = new JLabel("0h hoje", SwingConstants.CENTER);
        lblTarefasPendentes = new JLabel("0 tarefas", SwingConstants.CENTER);
        
        JPanel cardDisciplinas = criarCard("Disciplinas", lblTotalDisciplinas);
        JPanel cardHoras = criarCard("Estudo Hoje", lblHorasHoje);
        JPanel cardTarefas = criarCard("Tarefas", lblTarefasPendentes);
        
        painelEstatisticas.add(cardDisciplinas);
        painelEstatisticas.add(cardHoras);
        painelEstatisticas.add(cardTarefas);
        
        JPanel painelConteudo = new JPanel(new BorderLayout());
        painelConteudo.add(bemVindo, BorderLayout.NORTH);
        painelConteudo.add(descricao, BorderLayout.CENTER);
        
        painel.add(painelConteudo, BorderLayout.NORTH);
        painel.add(painelEstatisticas, BorderLayout.CENTER);
        
        return painel;
    }
    
    private JPanel criarCard(String titulo, JLabel conteudo) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(new Color(236, 240, 241));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        lblTitulo.setForeground(new Color(44, 62, 80));
        
        conteudo.setForeground(new Color(127, 140, 141));
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(conteudo, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel criarPainelDisciplinas() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Botões superiores
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNova = new JButton("+ Nova Disciplina");
        btnNova.addActionListener(e -> novaDisciplina());
        painelBotoes.add(btnNova);
        
        // Tabela de disciplinas
        String[] colunas = {"Nome", "Cor", "Horas Estudadas"};
        modeloDisciplinas = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable tabela = new JTable(modeloDisciplinas);
        JScrollPane scrollPane = new JScrollPane(tabela);
        
        painel.add(painelBotoes, BorderLayout.NORTH);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    private JPanel criarPainelSessoes() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Botões superiores
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNova = new JButton("+ Nova Sessão");
        btnNova.addActionListener(e -> novaSessao());
        painelBotoes.add(btnNova);
        
        // Tabela de sessões
        String[] colunas = {"Data/Hora", "Disciplina", "Duração", "Tipo", "Observações"};
        modeloSessoes = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable tabela = new JTable(modeloSessoes);
        JScrollPane scrollPane = new JScrollPane(tabela);
        
        painel.add(painelBotoes, BorderLayout.NORTH);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    private JPanel criarPainelTarefas() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Botões superiores
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNova = new JButton("+ Nova Tarefa");
        btnNova.addActionListener(e -> novaTarefa());
        painelBotoes.add(btnNova);
        
        // Tabela de tarefas
        String[] colunas = {"Status", "Título", "Disciplina", "Data Limite", "Prioridade"};
        modeloTarefas = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Apenas a coluna de status é editável
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class;
                }
                return String.class;
            }
        };
        
        JTable tabela = new JTable(modeloTarefas);
        JScrollPane scrollPane = new JScrollPane(tabela);
        
        painel.add(painelBotoes, BorderLayout.NORTH);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    private JPanel criarPainelEstatisticas() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titulo = new JLabel("Estatísticas de Estudo");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        titulo.setForeground(new Color(44, 62, 80));
        
        JTextArea areaEstatisticas = new JTextArea();
        areaEstatisticas.setEditable(false);
        areaEstatisticas.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaEstatisticas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(areaEstatisticas);
        
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    private void carregarDadosNaInterface() {
        carregarDisciplinasNaTabela();
        carregarSessoesNaTabela();
        carregarTarefasNaTabela();
        atualizarEstatisticasInicio();
        atualizarEstatisticas();
    }
    
    private void carregarDisciplinasNaTabela() {
        modeloDisciplinas.setRowCount(0);
        for (Disciplina d : disciplinas) {
            Object[] linha = {
                d.getNome(),
                d.getCor(),
                String.format("%.1f h", d.getTotalHorasEstudadas())
            };
            modeloDisciplinas.addRow(linha);
        }
    }
    
    private void carregarSessoesNaTabela() {
        modeloSessoes.setRowCount(0);
        for (SessaoEstudo s : sessoes) {
            Object[] linha = {
                s.getDataFormatada(),
                s.getDisciplina().getNome(),
                s.getDuracaoFormatada(),
                s.getTipoTarefa(),
                s.getObservacoes()
            };
            modeloSessoes.addRow(linha);
        }
    }
    
    private void carregarTarefasNaTabela() {
        modeloTarefas.setRowCount(0);
        for (Tarefa t : tarefas) {
            Object[] linha = {
                t.isConcluida(),
                t.getTitulo(),
                t.getDisciplina().getNome(),
                t.getDataLimiteFormatada(),
                t.getPrioridade()
            };
            modeloTarefas.addRow(linha);
        }
    }
    
    private void atualizarEstatisticasInicio() {
        lblTotalDisciplinas.setText(disciplinas.size() + " disciplinas");
        
        // Calcular horas estudadas hoje
        double horasHoje = sessoes.stream()
            .filter(s -> s.getDataHora().toLocalDate().equals(LocalDate.now()))
            .mapToDouble(SessaoEstudo::getDuracao)
            .sum();
        
        int horas = (int) horasHoje;
        int minutos = (int) ((horasHoje - horas) * 60);
        lblHorasHoje.setText(horas + "h " + minutos + "min hoje");
        
        // Contar tarefas pendentes
        long tarefasPendentes = tarefas.stream()
            .filter(t -> !t.isConcluida())
            .count();
        
        lblTarefasPendentes.setText(tarefasPendentes + " tarefas pendentes");
    }
    
    private void atualizarEstatisticas() {
        // TODO: Implementar estatísticas detalhadas
        JTextArea areaEstatisticas = (JTextArea) ((JScrollPane) 
            ((JPanel) tabbedPane.getComponentAt(4)).getComponent(1)).getViewport().getView();
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== RESUMO GERAL ===\n\n");
        sb.append(String.format("Total de disciplinas: %d\n", disciplinas.size()));
        sb.append(String.format("Total de sessões: %d\n", sessoes.size()));
        sb.append(String.format("Total de tarefas: %d\n", tarefas.size()));
        
        double totalHoras = disciplinas.stream()
            .mapToDouble(Disciplina::getTotalHorasEstudadas)
            .sum();
        sb.append(String.format("Total de horas estudadas: %.1fh\n\n", totalHoras));
        
        sb.append("=== DISCIPLINAS ===\n\n");
        disciplinas.stream()
            .sorted((d1, d2) -> Double.compare(d2.getTotalHorasEstudadas(), d1.getTotalHorasEstudadas()))
            .forEach(d -> sb.append(String.format("%-20s: %.1fh\n", d.getNome(), d.getTotalHorasEstudadas())));
        
        areaEstatisticas.setText(sb.toString());
    }
    
    private void novaDisciplina() {
        String nome = JOptionPane.showInputDialog(this, "Nome da disciplina:");
        if (nome != null && !nome.trim().isEmpty()) {
            final String nomeFinal = nome.trim();
            
            // Verificar se já existe
            if (disciplinas.stream().anyMatch(d -> d.getNome().equalsIgnoreCase(nomeFinal))) {
                JOptionPane.showMessageDialog(this, "Já existe uma disciplina com esse nome!");
                return;
            }
            
            // Cores disponíveis
            String[] cores = {"#3498db", "#e74c3c", "#2ecc71", "#f39c12", "#9b59b6", "#1abc9c"};
            String cor = cores[new java.util.Random().nextInt(cores.length)];
            
            Disciplina nova = new Disciplina(nomeFinal, cor, "");
            disciplinas.add(nova);
            salvarDados();
            carregarDisciplinasNaTabela();
            atualizarEstatisticasInicio();
            
            lblStatus.setText("Disciplina '" + nomeFinal + "' criada com sucesso!");
        }
    }
    
    private void novaSessao() {
        if (disciplinas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primeiro você precisa criar pelo menos uma disciplina!");
            return;
        }
        
        // Criar formulário
        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Disciplina
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Disciplina:"), gbc);
        
        JComboBox<Disciplina> comboDisciplina = new JComboBox<>();
        for (Disciplina d : disciplinas) {
            comboDisciplina.addItem(d);
        }
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(comboDisciplina, gbc);
        
        // Duração
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Duração (horas):"), gbc);
        
        JTextField txtDuracao = new JTextField("1.0", 10);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(txtDuracao, gbc);
        
        // Tipo de tarefa
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Tipo:"), gbc);
        
        JComboBox<String> comboTipo = new JComboBox<>(new String[]{
            "Leitura", "Exercícios", "Projeto", "Revisão", "Prova", "Trabalho"
        });
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(comboTipo, gbc);
        
        // Observações
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.NORTHEAST;
        formulario.add(new JLabel("Observações:"), gbc);
        
        JTextArea txtObservacoes = new JTextArea(3, 20);
        txtObservacoes.setLineWrap(true);
        JScrollPane scrollObs = new JScrollPane(txtObservacoes);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        formulario.add(scrollObs, gbc);
        
        int resultado = JOptionPane.showConfirmDialog(this, formulario, 
            "Nova Sessão de Estudo", JOptionPane.OK_CANCEL_OPTION);
        
        if (resultado == JOptionPane.OK_OPTION) {
            try {
                double duracao = Double.parseDouble(txtDuracao.getText());
                if (duracao <= 0) {
                    JOptionPane.showMessageDialog(this, "A duração deve ser maior que zero!");
                    return;
                }
                
                Disciplina disciplinaSelecionada = (Disciplina) comboDisciplina.getSelectedItem();
                String tipo = (String) comboTipo.getSelectedItem();
                String observacoes = txtObservacoes.getText();
                
                SessaoEstudo sessao = new SessaoEstudo(
                    LocalDateTime.now(),
                    duracao,
                    disciplinaSelecionada,
                    tipo,
                    observacoes
                );
                
                // Atualizar horas da disciplina
                disciplinaSelecionada.adicionarHorasEstudo(duracao);
                
                sessoes.add(sessao);
                salvarDados();
                carregarSessoesNaTabela();
                carregarDisciplinasNaTabela();
                atualizarEstatisticasInicio();
                atualizarEstatisticas();
                
                lblStatus.setText("Sessão de estudo registrada com sucesso!");
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Duração inválida! Use números (ex: 1.5)");
            }
        }
    }
    
    private void novaTarefa() {
        if (disciplinas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primeiro você precisa criar pelo menos uma disciplina!");
            return;
        }
        
        // Criar formulário
        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Título
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Título:"), gbc);
        
        JTextField txtTitulo = new JTextField(20);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(txtTitulo, gbc);
        
        // Descrição
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.NORTHEAST;
        formulario.add(new JLabel("Descrição:"), gbc);
        
        JTextArea txtDescricao = new JTextArea(3, 20);
        txtDescricao.setLineWrap(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescricao);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        formulario.add(scrollDesc, gbc);
        
        // Disciplina
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Disciplina:"), gbc);
        
        JComboBox<Disciplina> comboDisciplina = new JComboBox<>();
        for (Disciplina d : disciplinas) {
            comboDisciplina.addItem(d);
        }
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(comboDisciplina, gbc);
        
        // Data limite
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Data limite:"), gbc);
        
        JTextField txtDataLimite = new JTextField(LocalDate.now().plusDays(7).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), 10);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(txtDataLimite, gbc);
        
        // Prioridade
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel("Prioridade:"), gbc);
        
        JComboBox<String> comboPrioridade = new JComboBox<>(new String[]{"Baixa", "Média", "Alta"});
        comboPrioridade.setSelectedItem("Média");
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(comboPrioridade, gbc);
        
        int resultado = JOptionPane.showConfirmDialog(this, formulario, 
            "Nova Tarefa", JOptionPane.OK_CANCEL_OPTION);
        
        if (resultado == JOptionPane.OK_OPTION) {
            if (txtTitulo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "O título da tarefa é obrigatório!");
                return;
            }
            
            try {
                LocalDate dataLimite = LocalDate.parse(txtDataLimite.getText(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                
                Tarefa tarefa = new Tarefa(
                    txtTitulo.getText().trim(),
                    txtDescricao.getText().trim(),
                    (Disciplina) comboDisciplina.getSelectedItem(),
                    dataLimite,
                    (String) comboPrioridade.getSelectedItem()
                );
                
                tarefas.add(tarefa);
                salvarDados();
                carregarTarefasNaTabela();
                atualizarEstatisticasInicio();
                
                lblStatus.setText("Tarefa criada com sucesso!");
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Data inválida! Use o formato dd/MM/yyyy");
            }
        }
    }

    public static void main(String[] args) {
        // Configurar Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Usar look and feel padrão
        }
        
        SwingUtilities.invokeLater(() -> {
            new App().setVisible(true);
        });
    }
}
