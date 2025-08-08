package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Representa uma tarefa no sistema StudyTrackr
 */
public class Tarefa {
    private String titulo;
    private String descricao;
    private Disciplina disciplina;
    private LocalDate dataLimite;
    private boolean concluida;
    private String prioridade; // "Alta", "Média", "Baixa"

    public Tarefa() {
        this.concluida = false;
        this.prioridade = "Média";
    }

    public Tarefa(String titulo, String descricao, Disciplina disciplina, LocalDate dataLimite) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.disciplina = disciplina;
        this.dataLimite = dataLimite;
        this.concluida = false;
        this.prioridade = "Média";
    }

    public Tarefa(String titulo, String descricao, Disciplina disciplina, 
                  LocalDate dataLimite, String prioridade) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.disciplina = disciplina;
        this.dataLimite = dataLimite;
        this.concluida = false;
        this.prioridade = prioridade;
    }

    // Getters
    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public LocalDate getDataLimite() {
        return dataLimite;
    }

    public boolean isConcluida() {
        return concluida;
    }

    public String getPrioridade() {
        return prioridade;
    }

    // Setters
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setDisciplina(Disciplina disciplina) {
        this.disciplina = disciplina;
    }

    public void setDataLimite(LocalDate dataLimite) {
        this.dataLimite = dataLimite;
    }

    public void setConcluida(boolean concluida) {
        this.concluida = concluida;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    // Métodos úteis
    public void marcarComoConcluida() {
        this.concluida = true;
    }

    public void marcarComoPendente() {
        this.concluida = false;
    }

    public String getDataLimiteFormatada() {
        if (dataLimite != null) {
            return dataLimite.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return "Sem data limite";
    }

    public long getDiasRestantes() {
        if (dataLimite != null) {
            return LocalDate.now().until(dataLimite).getDays();
        }
        return 0;
    }

    public boolean isAtrasada() {
        return dataLimite != null && LocalDate.now().isAfter(dataLimite) && !concluida;
    }

    @Override
    public String toString() {
        String status = concluida ? "[✓]" : "[ ]";
        return String.format("%s %s - %s (%s)", 
                           status, 
                           titulo, 
                           disciplina.getNome(), 
                           getDataLimiteFormatada());
    }
}
