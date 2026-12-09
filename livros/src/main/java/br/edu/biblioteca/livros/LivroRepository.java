package br.edu.biblioteca.livros;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    List<Livro> findByDisponivel(Boolean disponivel);

    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    List<Livro> findByTituloContainingIgnoreCaseAndDisponivel(String titulo, Boolean disponivel);
}