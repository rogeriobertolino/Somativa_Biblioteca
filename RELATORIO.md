# Relatório do Exercício 2

## Projeto

API REST de gerenciamento do acervo da Biblioteca CloudTech Solutions, desenvolvida com Java 25 e Spring Boot 4.1.2.

## Funcionalidades entregues

- `GET /`: mensagem de boas-vindas.
- `GET /livros`: lista os livros cadastrados.
- `POST /livros/cadastrar`: cadastra um livro e retorna `201 Created`.
- `PUT /livros/alterar/{id}`: atualiza os dados de um livro.
- `GET /livros/{id}`: consulta um livro pelo identificador.
- `GET /documentacao`: retorna a lista dos endpoints.
- Validação de campos obrigatórios e retorno `404` para livro inexistente.

## Testes

Suíte de integração executada no VS Code: 5 testes passaram, 0 falharam. A cobertura inclui os endpoints, cadastro/consulta/alteração, validação de entrada e livro inexistente.

## Versionamento e publicação

- Repositório local Git: criado na branch `master`, com commit inicial registrado.
- Repositório GitHub: pendente de criação e configuração de um remoto autenticado; nenhum link público foi gerado.
- Aplicação hospedada na web: pendente de configuração de uma plataforma de deploy.

## Execução local

```bash
mvn spring-boot:run
```

Após iniciar, a API estará em `http://localhost:8080`. Para executar os testes, use `mvn test`.