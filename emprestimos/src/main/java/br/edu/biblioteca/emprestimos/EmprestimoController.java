package br.edu.biblioteca.emprestimos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {
    private final EmprestimoRepository repositorio;
    private final LivrosClient livros;
    public EmprestimoController(EmprestimoRepository repositorio, LivrosClient livros) {
        this.repositorio = repositorio;
        this.livros = livros;
    }

    @GetMapping
    public List<Emprestimo> listar() {
        return repositorio.findAll();
    }

    @GetMapping("/{id}")
    public Emprestimo buscar(@PathVariable Long id) {
        return repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Emprestimo não encontrado"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Emprestimo cadastrar(@Valid @RequestBody Dados dados) {
        consultarDisponibilidade(dados.livroId());
        return salvar(new Emprestimo(dados.livroId(), dados.leitor()));
    }

    @PutMapping("/{id}")
    public Emprestimo editar(@PathVariable Long id, @Valid @RequestBody Dados dados) {
        Emprestimo registro = buscar(id);
        consultarDisponibilidade(dados.livroId());
        registro.atualizar(dados.livroId(), dados.leitor());
        return salvar(registro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        repositorio.delete(buscar(id));
    }

    record Dados(@NotNull @Positive Long livroId, @NotBlank @Size(max = 255) String leitor) {}

    private void consultarDisponibilidade(Long livroId) {
        LivrosClient.LivroConsultado livro;
        try {
            livro = livros.buscar(livroId);
        } catch (FeignException.NotFound erro) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado", erro);
        } catch (FeignException erro) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Não foi possível consultar o serviço de livros", erro);
        }
        if (livro == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Resposta vazia do serviço de livros");
        }
        if (!livro.disponivel()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Livro indisponível");
        }
    }

    private Emprestimo salvar(Emprestimo emprestimo) {
        try {
            return repositorio.saveAndFlush(emprestimo);
        } catch (DataIntegrityViolationException erro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Livro já emprestado", erro);
        }
    }
}
