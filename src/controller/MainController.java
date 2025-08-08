package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Callback;
import model.Disciplina;
import model.SessaoEstudo;
import model.Tarefa;
import util.FileHandler;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller principal da aplicação StudyTrackr
 */
public class MainController implements Initializable {
    
    // Elementos da interface principal
    @FXML private Label lblTotalDisciplinas;
    @FXML private Label lblHorasHoje;
    @FXML private Label lblTarefasPendentes;
    @FXML private Label lblStatus;
    
    // Botões de navegação
    @FXML private Button btnDisciplinas;
    @FXML private Button btnSessoes;
    @FXML private Button btnTarefas;
    @FXML private Button btnEstatisticas;
    
    // Telas
    @FXML private VBox telaInicial;
    @FXML private VBox telaDisciplinas;
    @FXML private VBox telaSessoes;
    @FXML private VBox telaTarefas;
    @FXML private VBox telaEstatisticas;
    
    // Elementos da tela de disciplinas
    @FXML private TableView<Disciplina> tabelaDisciplinas;
    @FXML private TableColumn<Disciplina, String> colNomeDisciplina;
    @FXML private TableColumn<Disciplina, String> colCorDisciplina;
    @FXML private TableColumn<Disciplina, Double> colHorasDisciplina;
    @FXML private TableColumn<Disciplina, Void> colAcoesDisciplina;
    
    // Elementos da tela de sessões
    @FXML private ListView<SessaoEstudo> listaSessoes;
    
    // Elementos da tela de tarefas
    @FXML private ListView<Tarefa> listaTarefas;
    @FXML private ComboBox<String> comboFiltroDisciplina;
    @FXML private CheckBox checkMostrarConcluidas;
    
    // Elementos da tela de estatísticas
    @FXML private Label lblTotalHorasSemana;
    @FXML private Label lblMediaDiaria;
    @FXML private Label lblDisciplinaTop;
    @FXML private ListView<String> listaEstatisticasDisciplinas;
    
    // Dados da aplicação
    private ObservableList<Disciplina> disciplinas;
    private ObservableList<SessaoEstudo> sessoes;
    private ObservableList<Tarefa> tarefas;
    
    private FileHandler fileHandler;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        fileHandler = new FileHandler();
        
        // Inicializar coleções
        disciplinas = FXCollections.observableArrayList();
        sessoes = FXCollections.observableArrayList();
        tarefas = FXCollections.observableArrayList();
        
        // Carregar dados
        carregarDados();
        
        // Configurar tabelas e listas
        configurarTabelaDisciplinas();
        configurarListaSessoes();
        configurarListaTarefas();
        
        // Atualizar interface
        atualizarTelaInicial();
        atualizarEstatisticas();
        
        lblStatus.setText("Aplicação iniciada com sucesso!");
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
            mostrarAlerta("Erro", "Erro ao carregar dados: " + e.getMessage());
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
            mostrarAlerta("Erro", "Erro ao salvar dados: " + e.getMessage());
        }
    }
    
    private void configurarTabelaDisciplinas() {
        colNomeDisciplina.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colHorasDisciplina.setCellValueFactory(new PropertyValueFactory<>("totalHorasEstudadas"));
        
        // Configurar coluna de cor
        colCorDisciplina.setCellFactory(new Callback<TableColumn<Disciplina, String>, TableCell<Disciplina, String>>() {
            @Override
            public TableCell<Disciplina, String> call(TableColumn<Disciplina, String> param) {
                return new TableCell<Disciplina, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setGraphic(null);
                        } else {
                            Rectangle rect = new Rectangle(20, 20);
                            rect.setFill(Color.web(item));
                            setGraphic(rect);
                        }
                    }
                };
            }
        });
        
        // Configurar coluna de ações
        colAcoesDisciplina.setCellFactory(new Callback<TableColumn<Disciplina, Void>, TableCell<Disciplina, Void>>() {
            @Override
            public TableCell<Disciplina, Void> call(TableColumn<Disciplina, Void> param) {
                return new TableCell<Disciplina, Void>() {
                    private final Button btnEditar = new Button("✏️");
                    private final Button btnExcluir = new Button("🗑️");
                    
                    {
                        btnEditar.setOnAction(e -> {
                            Disciplina disciplina = getTableView().getItems().get(getIndex());
                            editarDisciplina(disciplina);
                        });
                        
                        btnExcluir.setOnAction(e -> {
                            Disciplina disciplina = getTableView().getItems().get(getIndex());
                            excluirDisciplina(disciplina);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(5);
                            box.getChildren().addAll(btnEditar, btnExcluir);
                            setGraphic(box);
                        }
                    }
                };
            }
        });
        
        tabelaDisciplinas.setItems(disciplinas);
    }
    
    private void configurarListaSessoes() {
        listaSessoes.setItems(sessoes);
        listaSessoes.setCellFactory(param -> new ListCell<SessaoEstudo>() {
            @Override
            protected void updateItem(SessaoEstudo item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        });
    }
    
    private void configurarListaTarefas() {
        atualizarComboFiltroDisciplina();
        
        checkMostrarConcluidas.setOnAction(e -> filtrarTarefas());
        comboFiltroDisciplina.setOnAction(e -> filtrarTarefas());
        
        listaTarefas.setCellFactory(param -> new ListCell<Tarefa>() {
            @Override
            protected void updateItem(Tarefa item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item.isAtrasada()) {
                        setStyle("-fx-text-fill: red;");
                    } else if (item.isConcluida()) {
                        setStyle("-fx-text-fill: green;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        
        filtrarTarefas();
    }
    
    // Métodos de navegação
    @FXML
    private void mostrarDisciplinas() {
        esconderTodasTelas();
        telaDisciplinas.setVisible(true);
        tabelaDisciplinas.refresh();
    }
    
    @FXML
    private void mostrarSessoes() {
        esconderTodasTelas();
        telaSessoes.setVisible(true);
        listaSessoes.refresh();
    }
    
    @FXML
    private void mostrarTarefas() {
        esconderTodasTelas();
        telaTarefas.setVisible(true);
        filtrarTarefas();
    }
    
    @FXML
    private void mostrarEstatisticas() {
        esconderTodasTelas();
        telaEstatisticas.setVisible(true);
        atualizarEstatisticas();
    }
    
    private void esconderTodasTelas() {
        telaInicial.setVisible(false);
        telaDisciplinas.setVisible(false);
        telaSessoes.setVisible(false);
        telaTarefas.setVisible(false);
        telaEstatisticas.setVisible(false);
    }
    
    // Métodos para disciplinas
    @FXML
    private void novaDisciplina() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nova Disciplina");
        dialog.setHeaderText("Criar Nova Disciplina");
        dialog.setContentText("Nome da disciplina:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String nome = result.get().trim();
            
            // Verificar se já existe
            if (disciplinas.stream().anyMatch(d -> d.getNome().equalsIgnoreCase(nome))) {
                mostrarAlerta("Erro", "Já existe uma disciplina com esse nome!");
                return;
            }
            
            // Criar nova disciplina com cor aleatória
            String[] cores = {"#3498db", "#e74c3c", "#2ecc71", "#f39c12", "#9b59b6", "#1abc9c"};
            String cor = cores[new Random().nextInt(cores.length)];
            
            Disciplina nova = new Disciplina(nome, cor, "📚");
            disciplinas.add(nova);
            salvarDados();
            atualizarTelaInicial();
            atualizarComboFiltroDisciplina();
            
            lblStatus.setText("Disciplina '" + nome + "' criada com sucesso!");
        }
    }
    
    private void editarDisciplina(Disciplina disciplina) {
        TextInputDialog dialog = new TextInputDialog(disciplina.getNome());
        dialog.setTitle("Editar Disciplina");
        dialog.setHeaderText("Editar Disciplina");
        dialog.setContentText("Nome da disciplina:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String novoNome = result.get().trim();
            disciplina.setNome(novoNome);
            salvarDados();
            tabelaDisciplinas.refresh();
            
            lblStatus.setText("Disciplina editada com sucesso!");
        }
    }
    
    private void excluirDisciplina(Disciplina disciplina) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Excluir Disciplina");
        alert.setContentText("Tem certeza que deseja excluir a disciplina '" + disciplina.getNome() + "'?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            disciplinas.remove(disciplina);
            
            // Remover sessões e tarefas relacionadas
            sessoes.removeIf(s -> s.getDisciplina().equals(disciplina));
            tarefas.removeIf(t -> t.getDisciplina().equals(disciplina));
            
            salvarDados();
            atualizarTelaInicial();
            atualizarComboFiltroDisciplina();
            
            lblStatus.setText("Disciplina excluída com sucesso!");
        }
    }
    
    // Métodos para sessões
    @FXML
    private void novaSessao() {
        if (disciplinas.isEmpty()) {
            mostrarAlerta("Aviso", "Primeiro você precisa criar pelo menos uma disciplina!");
            return;
        }
        
        Dialog<SessaoEstudo> dialog = new Dialog<>();
        dialog.setTitle("Nova Sessão de Estudo");
        dialog.setHeaderText("Registrar Nova Sessão de Estudo");
        
        // Criar campos do formulário
        ComboBox<Disciplina> comboDisciplina = new ComboBox<>();
        comboDisciplina.setItems(disciplinas);
        comboDisciplina.getSelectionModel().selectFirst();
        
        TextField txtDuracao = new TextField();
        txtDuracao.setPromptText("Duração em horas (ex: 1.5)");
        
        ComboBox<String> comboTipoTarefa = new ComboBox<>();
        comboTipoTarefa.getItems().addAll("Leitura", "Exercícios", "Projeto", "Revisão", "Prova", "Trabalho");
        comboTipoTarefa.getSelectionModel().selectFirst();
        
        TextArea txtObservacoes = new TextArea();
        txtObservacoes.setPromptText("Observações (opcional)");
        txtObservacoes.setPrefRowCount(3);
        
        // Layout do formulário
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Disciplina:"), 0, 0);
        grid.add(comboDisciplina, 1, 0);
        grid.add(new Label("Duração (horas):"), 0, 1);
        grid.add(txtDuracao, 1, 1);
        grid.add(new Label("Tipo de Tarefa:"), 0, 2);
        grid.add(comboTipoTarefa, 1, 2);
        grid.add(new Label("Observações:"), 0, 3);
        grid.add(txtObservacoes, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    double duracao = Double.parseDouble(txtDuracao.getText());
                    if (duracao <= 0) {
                        mostrarAlerta("Erro", "A duração deve ser maior que zero!");
                        return null;
                    }
                    
                    SessaoEstudo sessao = new SessaoEstudo(
                        LocalDateTime.now(),
                        duracao,
                        comboDisciplina.getValue(),
                        comboTipoTarefa.getValue(),
                        txtObservacoes.getText()
                    );
                    
                    // Atualizar horas da disciplina
                    comboDisciplina.getValue().adicionarHorasEstudo(duracao);
                    
                    return sessao;
                } catch (NumberFormatException e) {
                    mostrarAlerta("Erro", "Duração inválida! Use números (ex: 1.5)");
                    return null;
                }
            }
            return null;
        });
        
        Optional<SessaoEstudo> result = dialog.showAndWait();
        if (result.isPresent()) {
            sessoes.add(result.get());
            salvarDados();
            atualizarTelaInicial();
            atualizarEstatisticas();
            
            lblStatus.setText("Sessão de estudo registrada com sucesso!");
        }
    }
    
    // Métodos para tarefas
    @FXML
    private void novaTarefa() {
        if (disciplinas.isEmpty()) {
            mostrarAlerta("Aviso", "Primeiro você precisa criar pelo menos uma disciplina!");
            return;
        }
        
        Dialog<Tarefa> dialog = new Dialog<>();
        dialog.setTitle("Nova Tarefa");
        dialog.setHeaderText("Criar Nova Tarefa");
        
        // Criar campos do formulário
        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Título da tarefa");
        
        TextArea txtDescricao = new TextArea();
        txtDescricao.setPromptText("Descrição da tarefa");
        txtDescricao.setPrefRowCount(3);
        
        ComboBox<Disciplina> comboDisciplina = new ComboBox<>();
        comboDisciplina.setItems(disciplinas);
        comboDisciplina.getSelectionModel().selectFirst();
        
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now().plusDays(7)); // Padrão: uma semana
        
        ComboBox<String> comboPrioridade = new ComboBox<>();
        comboPrioridade.getItems().addAll("Baixa", "Média", "Alta");
        comboPrioridade.getSelectionModel().select(1); // Média
        
        // Layout do formulário
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Descrição:"), 0, 1);
        grid.add(txtDescricao, 1, 1);
        grid.add(new Label("Disciplina:"), 0, 2);
        grid.add(comboDisciplina, 1, 2);
        grid.add(new Label("Data Limite:"), 0, 3);
        grid.add(datePicker, 1, 3);
        grid.add(new Label("Prioridade:"), 0, 4);
        grid.add(comboPrioridade, 1, 4);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                if (txtTitulo.getText().trim().isEmpty()) {
                    mostrarAlerta("Erro", "O título da tarefa é obrigatório!");
                    return null;
                }
                
                return new Tarefa(
                    txtTitulo.getText().trim(),
                    txtDescricao.getText().trim(),
                    comboDisciplina.getValue(),
                    datePicker.getValue(),
                    comboPrioridade.getValue()
                );
            }
            return null;
        });
        
        Optional<Tarefa> result = dialog.showAndWait();
        if (result.isPresent()) {
            tarefas.add(result.get());
            salvarDados();
            filtrarTarefas();
            atualizarTelaInicial();
            
            lblStatus.setText("Tarefa criada com sucesso!");
        }
    }
    
    private void filtrarTarefas() {
        String disciplinaSelecionada = comboFiltroDisciplina.getValue();
        boolean mostrarConcluidas = checkMostrarConcluidas.isSelected();
        
        List<Tarefa> tarefasFiltradas = tarefas.stream()
            .filter(t -> mostrarConcluidas || !t.isConcluida())
            .filter(t -> disciplinaSelecionada == null || 
                        disciplinaSelecionada.equals("Todas") || 
                        t.getDisciplina().getNome().equals(disciplinaSelecionada))
            .collect(Collectors.toList());
        
        listaTarefas.setItems(FXCollections.observableArrayList(tarefasFiltradas));
    }
    
    private void atualizarComboFiltroDisciplina() {
        String selecionado = comboFiltroDisciplina.getValue();
        comboFiltroDisciplina.getItems().clear();
        comboFiltroDisciplina.getItems().add("Todas");
        
        for (Disciplina d : disciplinas) {
            comboFiltroDisciplina.getItems().add(d.getNome());
        }
        
        if (selecionado != null && comboFiltroDisciplina.getItems().contains(selecionado)) {
            comboFiltroDisciplina.setValue(selecionado);
        } else {
            comboFiltroDisciplina.setValue("Todas");
        }
    }
    
    private void atualizarTelaInicial() {
        lblTotalDisciplinas.setText(disciplinas.size() + " disciplinas cadastradas");
        
        // Calcular horas estudadas hoje
        double horasHoje = sessoes.stream()
            .filter(s -> s.getDataHora().toLocalDate().equals(LocalDate.now()))
            .mapToDouble(SessaoEstudo::getDuracao)
            .sum();
        
        int horas = (int) horasHoje;
        int minutos = (int) ((horasHoje - horas) * 60);
        lblHorasHoje.setText(horas + "h " + minutos + "min estudadas hoje");
        
        // Contar tarefas pendentes
        long tarefasPendentes = tarefas.stream()
            .filter(t -> !t.isConcluida())
            .count();
        
        lblTarefasPendentes.setText(tarefasPendentes + " tarefas pendentes");
    }
    
    private void atualizarEstatisticas() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioSemana = hoje.with(WeekFields.of(Locale.getDefault()).dayOfWeek(), 1);
        
        // Calcular total de horas da semana
        double totalSemana = sessoes.stream()
            .filter(s -> !s.getDataHora().toLocalDate().isBefore(inicioSemana))
            .mapToDouble(SessaoEstudo::getDuracao)
            .sum();
        
        int horasSemana = (int) totalSemana;
        int minutosSemana = (int) ((totalSemana - horasSemana) * 60);
        lblTotalHorasSemana.setText("Total: " + horasSemana + "h " + minutosSemana + "min esta semana");
        
        // Calcular média diária
        double mediaDiaria = totalSemana / 7;
        int horasMedia = (int) mediaDiaria;
        int minutosMedia = (int) ((mediaDiaria - horasMedia) * 60);
        lblMediaDiaria.setText("Média diária: " + horasMedia + "h " + minutosMedia + "min");
        
        // Encontrar disciplina mais estudada
        Optional<Disciplina> topDisciplina = disciplinas.stream()
            .max(Comparator.comparing(Disciplina::getTotalHorasEstudadas));
        
        if (topDisciplina.isPresent() && topDisciplina.get().getTotalHorasEstudadas() > 0) {
            lblDisciplinaTop.setText(topDisciplina.get().getNome() + 
                " (" + String.format("%.1f", topDisciplina.get().getTotalHorasEstudadas()) + "h)");
        } else {
            lblDisciplinaTop.setText("Nenhuma disciplina ainda");
        }
        
        // Atualizar lista de estatísticas por disciplina
        List<String> estatisticas = disciplinas.stream()
            .filter(d -> d.getTotalHorasEstudadas() > 0)
            .sorted((d1, d2) -> Double.compare(d2.getTotalHorasEstudadas(), d1.getTotalHorasEstudadas()))
            .map(d -> d.getNome() + " - " + String.format("%.1f", d.getTotalHorasEstudadas()) + "h")
            .collect(Collectors.toList());
        
        listaEstatisticasDisciplinas.setItems(FXCollections.observableArrayList(estatisticas));
    }
    
    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
    
    // Método para salvar dados ao fechar a aplicação
    public void aoFechar() {
        salvarDados();
    }
}
