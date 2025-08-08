package util;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Disciplina;
import model.SessaoEstudo;
import model.Tarefa;

/**
 * Classe responsável por gerenciar a persistência dos dados em arquivos simples
 */
public class FileHandler {
    private static final String DATA_DIR = "data/";
    private static final String DISCIPLINAS_FILE = DATA_DIR + "disciplinas.txt";
    private static final String SESSOES_FILE = DATA_DIR + "sessoes.txt";
    private static final String TAREFAS_FILE = DATA_DIR + "tarefas.txt";
    
    public FileHandler() {
        criarDiretorioData();
    }

    private void criarDiretorioData() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    // Métodos para Disciplinas
    public void salvarDisciplinas(List<Disciplina> disciplinas) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DISCIPLINAS_FILE))) {
            for (Disciplina d : disciplinas) {
                writer.println(d.getNome() + "|" + d.getCor() + "|" + d.getIcone() + "|" + d.getTotalHorasEstudadas());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar disciplinas: " + e.getMessage());
        }
    }

    public List<Disciplina> carregarDisciplinas() {
        List<Disciplina> disciplinas = new ArrayList<>();
        File file = new File(DISCIPLINAS_FILE);
        
        if (!file.exists()) {
            return disciplinas;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] partes = linha.split("\\|");
                if (partes.length >= 4) {
                    Disciplina d = new Disciplina(partes[0], partes[1], partes[2]);
                    d.setTotalHorasEstudadas(Double.parseDouble(partes[3]));
                    disciplinas.add(d);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar disciplinas: " + e.getMessage());
        }
        
        return disciplinas;
    }

    // Métodos para Sessões de Estudo
    public void salvarSessoes(List<SessaoEstudo> sessoes, List<Disciplina> disciplinas) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SESSOES_FILE))) {
            for (SessaoEstudo s : sessoes) {
                writer.println(s.getDataHora().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "|" +
                             s.getDuracao() + "|" +
                             s.getDisciplina().getNome() + "|" +
                             s.getTipoTarefa() + "|" +
                             s.getObservacoes());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar sessões: " + e.getMessage());
        }
    }

    public List<SessaoEstudo> carregarSessoes(List<Disciplina> disciplinas) {
        List<SessaoEstudo> sessoes = new ArrayList<>();
        File file = new File(SESSOES_FILE);
        
        if (!file.exists()) {
            return sessoes;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] partes = linha.split("\\|");
                if (partes.length >= 5) {
                    LocalDateTime dataHora = LocalDateTime.parse(partes[0]);
                    double duracao = Double.parseDouble(partes[1]);
                    Disciplina disciplina = encontrarDisciplinaPorNome(disciplinas, partes[2]);
                    String tipoTarefa = partes[3];
                    String observacoes = partes[4];
                    
                    if (disciplina != null) {
                        sessoes.add(new SessaoEstudo(dataHora, duracao, disciplina, tipoTarefa, observacoes));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar sessões: " + e.getMessage());
        }
        
        return sessoes;
    }

    // Métodos para Tarefas
    public void salvarTarefas(List<Tarefa> tarefas) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TAREFAS_FILE))) {
            for (Tarefa t : tarefas) {
                String dataLimite = t.getDataLimite() != null ? t.getDataLimite().format(DateTimeFormatter.ISO_LOCAL_DATE) : "";
                writer.println(t.getTitulo() + "|" +
                             t.getDescricao() + "|" +
                             t.getDisciplina().getNome() + "|" +
                             dataLimite + "|" +
                             t.isConcluida() + "|" +
                             t.getPrioridade());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar tarefas: " + e.getMessage());
        }
    }

    public List<Tarefa> carregarTarefas(List<Disciplina> disciplinas) {
        List<Tarefa> tarefas = new ArrayList<>();
        File file = new File(TAREFAS_FILE);
        
        if (!file.exists()) {
            return tarefas;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] partes = linha.split("\\|");
                if (partes.length >= 6) {
                    String titulo = partes[0];
                    String descricao = partes[1];
                    Disciplina disciplina = encontrarDisciplinaPorNome(disciplinas, partes[2]);
                    LocalDate dataLimite = !partes[3].isEmpty() ? LocalDate.parse(partes[3]) : null;
                    boolean concluida = Boolean.parseBoolean(partes[4]);
                    String prioridade = partes[5];
                    
                    if (disciplina != null) {
                        Tarefa tarefa = new Tarefa(titulo, descricao, disciplina, dataLimite, prioridade);
                        tarefa.setConcluida(concluida);
                        tarefas.add(tarefa);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar tarefas: " + e.getMessage());
        }
        
        return tarefas;
    }

    private Disciplina encontrarDisciplinaPorNome(List<Disciplina> disciplinas, String nome) {
        for (Disciplina d : disciplinas) {
            if (d.getNome().equals(nome)) {
                return d;
            }
        }
        return null;
    }
}
