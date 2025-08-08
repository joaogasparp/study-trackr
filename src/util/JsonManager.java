package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import model.Disciplina;
import model.SessaoEstudo;
import model.Tarefa;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsável por gerenciar a persistência dos dados em JSON
 */
public class JsonManager {
    private static final String DATA_DIR = "data/";
    private static final String DISCIPLINAS_FILE = DATA_DIR + "disciplinas.json";
    private static final String SESSOES_FILE = DATA_DIR + "sessoes.json";
    private static final String TAREFAS_FILE = DATA_DIR + "tarefas.json";
    
    private Gson gson;

    public JsonManager() {
        // Configurar Gson com adaptadores para LocalDateTime e LocalDate
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) 
                (src, typeOfSrc, context) -> context.serialize(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) 
                (json, typeOfT, context) -> LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) 
                (src, typeOfSrc, context) -> context.serialize(src.format(DateTimeFormatter.ISO_LOCAL_DATE)))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) 
                (json, typeOfT, context) -> LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE))
            .setPrettyPrinting()
            .create();
        
        criarDiretorioData();
    }

    private void criarDiretorioData() {
        java.io.File dataDir = new java.io.File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    // Métodos para Disciplinas
    public void salvarDisciplinas(List<Disciplina> disciplinas) {
        try (FileWriter writer = new FileWriter(DISCIPLINAS_FILE)) {
            gson.toJson(disciplinas, writer);
        } catch (IOException e) {
            System.err.println("Erro ao salvar disciplinas: " + e.getMessage());
        }
    }

    public List<Disciplina> carregarDisciplinas() {
        try (FileReader reader = new FileReader(DISCIPLINAS_FILE)) {
            Disciplina[] disciplinasArray = gson.fromJson(reader, Disciplina[].class);
            if (disciplinasArray != null) {
                List<Disciplina> disciplinas = new ArrayList<>();
                for (Disciplina d : disciplinasArray) {
                    disciplinas.add(d);
                }
                return disciplinas;
            }
        } catch (IOException e) {
            System.out.println("Arquivo de disciplinas não encontrado. Criando nova lista.");
        }
        return new ArrayList<>();
    }

    // Métodos para Sessões de Estudo
    public void salvarSessoes(List<SessaoEstudo> sessoes) {
        try (FileWriter writer = new FileWriter(SESSOES_FILE)) {
            gson.toJson(sessoes, writer);
        } catch (IOException e) {
            System.err.println("Erro ao salvar sessões: " + e.getMessage());
        }
    }

    public List<SessaoEstudo> carregarSessoes() {
        try (FileReader reader = new FileReader(SESSOES_FILE)) {
            SessaoEstudo[] sessoesArray = gson.fromJson(reader, SessaoEstudo[].class);
            if (sessoesArray != null) {
                List<SessaoEstudo> sessoes = new ArrayList<>();
                for (SessaoEstudo s : sessoesArray) {
                    sessoes.add(s);
                }
                return sessoes;
            }
        } catch (IOException e) {
            System.out.println("Arquivo de sessões não encontrado. Criando nova lista.");
        }
        return new ArrayList<>();
    }

    // Métodos para Tarefas
    public void salvarTarefas(List<Tarefa> tarefas) {
        try (FileWriter writer = new FileWriter(TAREFAS_FILE)) {
            gson.toJson(tarefas, writer);
        } catch (IOException e) {
            System.err.println("Erro ao salvar tarefas: " + e.getMessage());
        }
    }

    public List<Tarefa> carregarTarefas() {
        try (FileReader reader = new FileReader(TAREFAS_FILE)) {
            Tarefa[] tarefasArray = gson.fromJson(reader, Tarefa[].class);
            if (tarefasArray != null) {
                List<Tarefa> tarefas = new ArrayList<>();
                for (Tarefa t : tarefasArray) {
                    tarefas.add(t);
                }
                return tarefas;
            }
        } catch (IOException e) {
            System.out.println("Arquivo de tarefas não encontrado. Criando nova lista.");
        }
        return new ArrayList<>();
    }
}
