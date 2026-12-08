package br.edu.biblioteca.emprestimos;

import jakarta.persistence.*;

@Entity
public class Emprestimo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long livroId;

    @Column(nullable = false)
    private String leitor;

    protected Emprestimo() {}

    public Emprestimo(Long livroId, String leitor) {
        atualizar(livroId, leitor);
    }

    public void atualizar(Long livroId, String leitor) {
        this.livroId = livroId;
        this.leitor = leitor;
    }

    public Long getId() {
        return id;
    }

    public Long getLivroId() {
        return livroId;
    }

    public String getLeitor() {
        return leitor;
    }
}
