# Biblioteca Digital CloudTech Solutions

API REST em Java 25 e Spring Boot 4 para gerenciar o acervo de uma biblioteca.

## Executar

Requisitos: Java 25 e Maven 3.9 ou superior.

```bash
mvn spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

| Variável de ambiente | Padrão | Uso |
| --- | --- | --- |
| `PORT` | `8080` | Porta HTTP |
| `BIBLIOTECA_ARQUIVO` | `dados/livros.json` | Arquivo JSON do acervo |

## Endpoints

| Método | Endpoint | Descrição | Respostas |
| --- | --- | --- | --- |
| GET | `/` | Mensagem de boas-vindas | 200 |
| GET | `/livros` | Lista os livros | 200 |
| GET | `/livros/{id}` | Consulta um livro | 200, 400, 404 |
| POST | `/livros/cadastrar` | Cadastra um livro | 201, 400 |
| PUT | `/livros/alterar/{id}` | Altera um livro | 200, 400, 404 |
| GET | `/documentacao` | Lista os endpoints | 200 |

Abrir no navegador os endpoints de POST ou PUT retorna 405, pois o navegador envia GET. Para testá-los, use o Thunder Client.

Corpo do cadastro e da alteração:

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

Todos os campos são obrigatórios. `ano` vai de 0 a 9999 e `status` aceita apenas `Disponível` ou `Emprestado`.

Os livros são gravados em arquivo JSON e recarregados quando a aplicação reinicia. Se o arquivo não existir, dois livros de exemplo são criados.

## Estrutura

```text
src/main/java/com/cloudtech/biblioteca/
├── controller/   endpoints HTTP
├── service/      regras da aplicação
├── repository/   leitura e escrita do arquivo JSON
├── model/        Livro e LivroRequest
└── exception/    respostas de erro
```

## Testes

```bash
mvn test
```

São 15 testes com JUnit 5: 14 usam MockMvc nos endpoints e 1 verifica a persistência em arquivo.

## Integração contínua

O workflow [pipeline.yml](.github/workflows/pipeline.yml) roda a cada push e pull request: baixa o código, configura o Java, instala as dependências, compila, testa e gera o JAR.

## Deploy na Railway

1. Em **New Project**, escolha **Deploy from GitHub repo** e selecione o repositório. O `railway.json` indica o uso do `Dockerfile`.
2. Em **Settings > Networking**, use **Generate Domain** para obter a URL pública.
3. Em **Settings > Source**, ative **Wait for CI** para publicar somente após a aprovação do pipeline.
4. Para manter os livros entre deploys, adicione um **Volume** montado em `/app/dados`.
