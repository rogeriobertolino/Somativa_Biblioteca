# Relatório – Biblioteca CloudTech Solutions

API REST de gerenciamento do acervo, em Java 25 e Spring Boot 4.1.2. Os itens marcados com **[PREENCHER]** dependem da publicação e das capturas de tela.

- Repositório GitHub: **[PREENCHER: link]**
- URL pública na Railway: **[PREENCHER: link]**

## 1. Endpoints

| Método | Endpoint | Função | Sucesso | Erros |
| --- | --- | --- | --- | --- |
| GET | `/` | Boas-vindas | 200 | – |
| GET | `/livros` | Listar livros | 200 | – |
| GET | `/livros/{id}` | Consultar por ID | 200 | 400 ID inválido, 404 inexistente |
| POST | `/livros/cadastrar` | Cadastrar | 201 | 400 dados inválidos |
| PUT | `/livros/alterar/{id}` | Alterar | 200 | 400 dados inválidos, 404 inexistente |
| GET | `/documentacao` | Listar endpoints | 200 | – |

O acervo é lido e gravado em um arquivo JSON, portanto permanece após reiniciar a aplicação.

## 2. Testes manuais – Thunder Client

Corpo do POST:

```json
{"titulo":"Banco de Dados para Iniciantes","autor":"Maria Souza","editora":"EduTech","ano":2023,"categoria":"Informática","status":"Disponível"}
```

Corpo do PUT:

```json
{"titulo":"Banco de Dados Essencial","autor":"Maria Souza","editora":"EduTech","ano":2024,"categoria":"Banco de Dados","status":"Emprestado"}
```

| Nº | Requisição | Esperado | Print local | Print Railway |
| --- | --- | --- | --- | --- |
| 1 | GET `/` | 200 | **[PREENCHER]** | **[PREENCHER]** |
| 2 | GET `/livros` | 200 | **[PREENCHER]** | **[PREENCHER]** |
| 3 | POST `/livros/cadastrar` | 201 | **[PREENCHER]** | **[PREENCHER]** |
| 4 | GET `/livros/{id}` (ID retornado no POST) | 200 | **[PREENCHER]** | **[PREENCHER]** |
| 5 | PUT `/livros/alterar/{id}` (mesmo ID) | 200 | **[PREENCHER]** | **[PREENCHER]** |
| 6 | GET `/livros/999999` | 404 | **[PREENCHER]** | **[PREENCHER]** |
| 7 | GET `/documentacao` | 200 | **[PREENCHER]** | **[PREENCHER]** |

## 3. Testes automatizados – JUnit 5 e MockMvc

Resultado local de `mvn package`: **12 testes executados, 0 falhas, 0 erros**.

| Nº | Requisito | Teste |
| --- | --- | --- |
| 1 | Página inicial | `deveExibirPaginaInicial` |
| 2 | Listagem | `deveListarLivros` |
| 3 | Cadastro | `deveCadastrarLivro` |
| 4 | Consulta por ID | `deveConsultarLivroPorId` |
| 5 | Atualização | `deveAtualizarLivro` |
| 6 | Livro inexistente | `deveRetornar404AoConsultarLivroInexistente` |
| 7 | Documentação | `deveDocumentarOsEndpoints` |
| + | Alteração de livro inexistente | `deveRetornar404AoAlterarLivroInexistente` |
| + | Campos vazios | `deveRejeitarCamposVazios` |
| + | Status inválido | `deveRejeitarStatusInvalido` |
| + | Ano ausente | `deveRejeitarAnoAusente` |
| + | Persistência em arquivo | `deveManterOsLivrosNoArquivoAposReiniciar` |

Código-fonte: [BibliotecaApplicationTests.java](src/test/java/com/cloudtech/biblioteca/BibliotecaApplicationTests.java) e [LivroRepositoryTests.java](src/test/java/com/cloudtech/biblioteca/repository/LivroRepositoryTests.java).

Print da execução: **[PREENCHER]**

## 4. Versionamento – Git e GitHub

Print do repositório e do histórico de commits: **[PREENCHER]**

## 5. Integração contínua – GitHub Actions

```text
push → download do código → Java 25 → dependências → compilação → testes → JAR
```

Print da execução com sucesso: **[PREENCHER]**

## 6. Deploy – Railway

A Railway constrói a imagem pelo `Dockerfile`. A aplicação usa a porta da variável `PORT`, e a rota `/` serve de verificação de saúde.

Print do deploy: **[PREENCHER]**

## 7. CI/CD no projeto

- **Integração contínua:** cada push é compilado e testado, o que revela erros logo após a alteração.
- **Entrega contínua:** o pipeline gera um JAR testado, pronto para ser publicado.
- **Deploy automatizado:** a Railway, conectada ao GitHub, publica cada alteração da branch principal. Com **Wait for CI** ativado, somente alterações aprovadas nos testes.

## 8. Análise e melhorias

| Limitação | Melhoria proposta |
| --- | --- |
| O arquivo JSON atende apenas uma instância | Usar banco de dados, como PostgreSQL, para escalar |
| Sem volume, os dados se perdem a cada deploy | Montar um volume em `/app/dados` |
| A API não tem autenticação | Adicionar Spring Security |
