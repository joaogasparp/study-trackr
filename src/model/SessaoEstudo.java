package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa uma sessão de estudo no sistema StudyTrackr
 */
public class SessaoEstudo {
    private LocalDateTime dataHora;
    private double duracao; // em horas
    private Disciplina disciplina;
    private String tipoTarefa;
    private String observacoes;

    public SessaoEstudo() {}

    public SessaoEstudo(LocalDateTime dataHora, double duracao, Disciplina disciplina, String tipoTarefa) {
        this.dataHora = dataHora;
        this.duracao = duracao;
        this.disciplina = disciplina;
        this.tipoTarefa = tipoTarefa;
        this.observacoes = "";
    }

    public SessaoEstudo(LocalDateTime dataHora, double duracao, Disciplina disciplina, 
                       String tipoTarefa, String observacoes) {
        this.dataHora = dataHora;
        this.duracao = duracao;
        this.disciplina = disciplina;
        this.tipoTarefa = tipoTarefa;
        this.observacoes = observacoes;
    }

    // Getters
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public double getDuracao() {
        return duracao;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public String getTipoTarefa() {
        return tipoTarefa;
    }

    public String getObservacoes() {
        return observacoes;
    }

    // Setters
    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public void setDuracao(double duracao) {
        this.duracao = duracao;
    }

    public void setDisciplina(Disciplina disciplina) {
        this.disciplina = disciplina;
    }

    public void setTipoTarefa(String tipoTarefa) {
        this.tipoTarefa = tipoTarefa;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    // Métodos úteis
    public String getDataFormatada() {
        return dataHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getDuracaoFormatada() {
        int horas = (int) duracao;
        int minutos = (int) ((duracao - horas) * 60);
        
        if (horas > 0 && minutos > 0) {
            return horas + "h " + minutos + "min";
        } else if (horas > 0) {
            return horas + "h";
        } else {
            return minutos + "min";
        }
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s) - %s", 
                           getDataFormatada(), 
                           disciplina.getNome(), 
                           getDuracaoFormatada(), 
                           tipoTarefa);
    }
}
