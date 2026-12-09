package br.edu.biblioteca.livros;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;



@RestController
@RequestMapping("/livros")
public class LivroController {
    private final LivroRepository repositorio;

    public LivroController(LivroRepository repositorio) {
        this.repositorio = repositorio;

    }

    @GetMapping
    public List<Livro> listar(@RequestParam(required = false) String titulo,
                              @RequestParam(required = false) Boolean disponivel) {
        boolean filtraTitulo = titulo != null && !titulo.isBlank();
        if (filtraTitulo && disponivel != null) {
            return repositorio.findByTituloContainingIgnoreCaseAndDisponivel(titulo, disponivel);
        }
        if (filtraTitulo) {
            return repositorio.findByTituloContainingIgnoreCase(titulo);
        }
        if (disponivel != null) {
            return repositorio.findByDisponivel(disponivel);
        }
        return repositorio.findAll();
    }

    @GetMapping("/{id}")
    public Livro buscar(@PathVariable Long id) {
        return repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livro cadastrar(@Valid @RequestBody Dados dados) {

        return repositorio.save(new Livro(dados.titulo(), dados.autor(), dados.disponivel()));
    }

    @PutMapping("/{id}")
    public Livro editar(@PathVariable Long id, @Valid @RequestBody Dados dados) {
        Livro registro = buscar(id);

        registro.atualizar(dados.titulo(), dados.autor(), dados.disponivel());
        return repositorio.save(registro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        repositorio.delete(buscar(id));
    }

    record Dados(@NotBlank @Size(max = 255) String titulo, @NotBlank @Size(max = 255) String autor, @NotNull Boolean disponivel) {}
}