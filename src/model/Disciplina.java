package model;

import java.util.Objects;

/**
 * Representa uma disciplina no sistema StudyTrackr
 */
public class Disciplina {
    private String nome;
    private String cor;
    private String icone;
    private double totalHorasEstudadas;

    public Disciplina() {
        this.totalHorasEstudadas = 0.0;
    }

    public Disciplina(String nome, String cor, String icone) {
        this.nome = nome;
        this.cor = cor;
        this.icone = icone != null ? icone : "";
        this.totalHorasEstudadas = 0.0;
    }

    // Getters
    public String getNome() {
        return nome;
    }

    public String getCor() {
        return cor;
    }

    public String getIcone() {
        return icone;
    }

    public double getTotalHorasEstudadas() {
        return totalHorasEstudadas;
    }

    // Setters
    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public void setIcone(String icone) {
        this.icone = icone;
    }

    public void setTotalHorasEstudadas(double totalHorasEstudadas) {
        this.totalHorasEstudadas = totalHorasEstudadas;
    }

    // Métodos úteis
    public void adicionarHorasEstudo(double horas) {
        this.totalHorasEstudadas += horas;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Disciplina that = (Disciplina) obj;
        return Objects.equals(nome, that.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome);
    }

    @Override
    public String toString() {
        return nome;
    }
}
