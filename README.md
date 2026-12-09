# Biblioteca com microsserviços

Projeto Maven com três aplicações Spring Boot. Cada serviço de dados usa
seu próprio banco H2 em arquivo no diretório `dados/`.

| Serviço | Porta | Recurso |
| --- | --- | --- |
| Gateway | 8080 | `/livros` e `/emprestimos` |
| Livros | 8081 | `/livros` |
| Empréstimos | 8082 | `/emprestimos` |

## Executar no Windows, Linux ou macOS

Instale Java 17 ou superior e Maven 3.9 ou superior. Na raiz do projeto, rode:

```sh
mvn clean package
```

Abra três terminais na raiz. Execute um comando em cada terminal, na ordem
abaixo, deixando os três processos abertos:

```sh
java -jar livros/target/livros-1.0.0.jar
java -jar emprestimos/target/emprestimos-1.0.0.jar
java -jar gateway/target/gateway-1.0.0.jar
```

## Testar pelo gateway

Use `http://localhost:8080` como URL base para todas as requisições.
No Postman, selecione **Body → raw → JSON** nas operações POST e PUT.

| Ação | Método | Livros | Empréstimos | Sucesso |
| --- | --- | --- | --- | --- |
| Cadastrar | POST | `/livros` | `/emprestimos` | 201 |
| Listar | GET | `/livros` | `/emprestimos` | 200 |
| Consultar | GET | `/livros/{id}` | `/emprestimos/{id}` | 200 |
| Editar | PUT | `/livros/{id}` | `/emprestimos/{id}` | 200 |
| Excluir | DELETE | `/livros/{id}` | `/emprestimos/{id}` | 204 |

Envie este corpo para cadastrar um livro com `POST /livros`. O mesmo formato
serve para editar um livro com `PUT /livros/{id}`.

```json
{
  "titulo": "Dom Casmurro",
  "autor": "Machado de Assis",
  "disponivel": true
}
```

Pegue o `id` devolvido pelo cadastro e use-o no campo `livroId` de
`POST /emprestimos`. O mesmo formato serve para editar um empréstimo
com `PUT /emprestimos/{id}`.

```json
{
  "livroId": 1,
  "leitor": "Diogo"
}
```

## Regras de disponibilidade

- No cadastro e na edição do empréstimo, o serviço usa OpenFeign para fazer
  `GET http://localhost:8081/livros/{id}`.
- O campo `disponivel` indica se o catálogo permite emprestar o livro.
  O banco de empréstimos também garante um único empréstimo ativo por livro.
  Editar o leitor de um empréstimo pode manter o mesmo livro, desde que o
  catálogo continue permitindo o empréstimo.
- Um livro inexistente retorna **404**. Livro marcado como indisponível ou
  já emprestado retorna **409**. Se a consulta remota falhar, a operação
  retorna **503**.
- Excluir um empréstimo libera sua vaga para um novo cadastro. Edite ou
  exclua o empréstimo antes de excluir o livro correspondente para evitar
  que o empréstimo fique apontando para um livro que saiu do catálogo.

## Filtros na listagem de livros

`GET /livros` aceita filtros opcionais, que podem ser combinados:

| Parâmetro | Exemplo | Efeito |
| --- | --- | --- |
| `titulo` | `/livros?titulo=casmurro` | Livros cujo título contém o texto, sem diferenciar maiúsculas |
| `disponivel` | `/livros?disponivel=true` | Apenas livros disponíveis (`true`) ou indisponíveis (`false`) |
| ambos | `/livros?titulo=dom&disponivel=true` | Combina os dois filtros |

Sem parâmetros, a listagem continua devolvendo todos os livros.