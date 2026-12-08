package br.edu.biblioteca.emprestimos;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "livros", url = "${biblioteca.livros.url}")
public interface LivrosClient {
    @GetMapping("/livros/{id}")
    LivroConsultado buscar(@PathVariable("id") Long id);

    record LivroConsultado(boolean disponivel) {}
}
