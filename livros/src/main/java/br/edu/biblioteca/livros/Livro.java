package br.edu.biblioteca.livros;

import jakarta.persistence.*;

@Entity
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(nullable = false)
    private Boolean disponivel;

    protected Livro() {}

    public Livro(String titulo, String autor, Boolean disponivel) {
        atualizar(titulo, autor, disponivel);
    }

    public void atualizar(String titulo, String autor, Boolean disponivel) {
        this.titulo = titulo;
        this.autor = autor;
        this.disponivel = disponivel;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public Boolean getDisponivel() {
        return disponivel;
    }
}
