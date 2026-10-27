# Biblioteca Digital CloudTech Solutions

API REST desenvolvida com Spring Boot para consultar e gerenciar livros do acervo.

## Requisitos

- Java 25 ou superior
- Maven 3.9 ou superior

## Executar

Na pasta do projeto:

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

## Endpoints

| Método | Endpoint | Descrição |
| --- | --- | --- |
| GET | `/` | Mensagem de boas-vindas |
| GET | `/livros` | Lista os livros cadastrados |
| POST | `/livros/cadastrar` | Cadastra um livro |
| PUT | `/livros/alterar/{id}` | Altera um livro existente |
| GET | `/livros/{id}` | Consulta um livro pelo ID |
| GET | `/documentacao` | Lista os endpoints disponíveis |

O cadastro e a alteração recebem JSON com `titulo`, `autor`, `editora`, `ano`, `categoria` e `status`. A resposta inclui o `id` gerado. Campos de texto são obrigatórios e o ano deve estar entre 0 e 9999.

Exemplo de cadastro:

```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

Os dados ficam em memória e são reiniciados quando a aplicação é encerrada. Dois livros de exemplo são carregados na inicialização.

## Testes

```bash
mvn test
```

Os testes cobrem boas-vindas, documentação, cadastro, consulta, listagem, alteração, livro inexistente e validação de dados.

## Publicação

Para publicar o código e a aplicação, configure um repositório GitHub e uma plataforma de hospedagem Java. Este workspace ainda não está associado a um repositório remoto ou ambiente de deploy.