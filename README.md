# MindLog — Gerenciador de Emoções

Diário emocional feito como trabalho da disciplina de **Programação Orientada a Objetos (POO)**. A aplicação permite registrar o que você está sentindo, com que intensidade e por quê, e depois acompanhar o histórico e um resumo do período.

O projeto é um **CRUD completo**, com back-end em **Java + Spring Boot** (API REST) e front-end em **HTML, CSS e JavaScript puro**.

---

## Funcionalidades

- **Registrar uma emoção**, informando:
  - emoção (Alegria, Tristeza, Raiva, Medo, Ansiedade, Calma, Cansaço ou Gratidão)
  - intensidade, de 1 (muito fraca) a 5 (muito forte)
  - gatilho, ou seja, o que causou a emoção (opcional, até 100 caracteres)
  - nota livre (opcional, até 500 caracteres)
- **Listar o histórico**, do registro mais recente para o mais antigo
- **Filtrar** por emoção e por período (hoje, últimos 7 dias, últimos 30 dias ou todo o histórico)
- **Editar** e **excluir** registros
- **Resumo do período**: total de registros, emoção mais frequente e intensidade média
- **Ver mais**: abre uma janela com o texto completo quando a nota é longa
- **Validação** dos dados no back-end, com mensagens de erro claras no formulário
- **Dados salvos em arquivo** (banco H2), então nada se perde ao fechar a aplicação

---

## Tecnologias

| Camada     | Tecnologias |
|------------|-------------|
| Back-end   | Java 17, Spring Boot 3.3.5 (Web, Data JPA, Validation), Maven |
| Banco      | H2 Database (modo arquivo) |
| Front-end  | HTML5, CSS3, JavaScript (Fetch API) |

---

## Estrutura do projeto

```
mindlog/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/mindlog/
│       │   ├── MindLogApplication.java   # Classe principal
│       │   ├── config/                   # Configuração de CORS
│       │   ├── controller/               # Endpoints da API
│       │   ├── dto/                      # Objetos de entrada e saída (records)
│       │   ├── exception/                # Exceção própria e tratamento global de erros
│       │   ├── mapper/                   # Conversão entre entidade e DTO
│       │   ├── model/                    # Entidade RegistroEmocao e enum Emocao
│       │   ├── repository/               # Acesso ao banco (Spring Data JPA)
│       │   └── service/                  # Regras de negócio
│       └── resources/
│           └── application.properties
└── frontend/
    ├── index.html
    ├── css/style.css
    └── js/
        ├── api.js                        # Única camada que chama o back-end
        └── app.js                        # Lógica da tela
```

---

## Conceitos de POO aplicados

- **Classes e objetos**: `RegistroEmocao` representa cada registro feito pelo usuário.
- **Encapsulamento**: os atributos da entidade são `private`. Eles só mudam pelo construtor ou pelo método `atualizar()`, e a `dataHora` não pode ser alterada depois de criada.
- **Enum com atributo**: `Emocao` guarda o código (`GRATIDAO`) e o nome de exibição (`"Gratidão"`).
- **Herança**: `RegistroNaoEncontradoException` estende `RuntimeException`, e `RegistroEmocaoRepository` estende `JpaRepository`.
- **Interfaces e polimorfismo**: `CorsConfig` implementa `WebMvcConfigurer`, e o repositório é uma interface cuja implementação o Spring gera.
- **Abstração e separação de responsabilidades**: arquitetura em camadas (Controller → Service → Repository), com DTOs e um Mapper para não expor a entidade diretamente.
- **Injeção de dependência pelo construtor**: o Service recebe o Repository e o Mapper, e o Controller recebe o Service.
- **Records**: os DTOs são `record`s imutáveis do Java.
- **Tratamento de exceções**: `GlobalExceptionHandler` (`@RestControllerAdvice`) devolve todos os erros num formato padrão.

---

## Como executar

### Pré-requisitos

- **Java 17** ou superior
- **Maven** instalado
- Um navegador

### 1. Rodar o back-end

```bash
cd mindlog/backend
mvn spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

### 2. Abrir o front-end

Abra o arquivo `mindlog/frontend/index.html` no navegador. Também dá para usar a extensão **Live Server** do VS Code.

> O back-end precisa estar rodando. Se não estiver, a tela mostra o aviso: *"Não foi possível conectar ao servidor. O backend está rodando?"*

### Console do banco (opcional)

Para ver as tabelas, acesse `http://localhost:8080/h2-console`:

- **JDBC URL:** `jdbc:h2:file:./data/mindlog`
- **Usuário:** `sa`
- **Senha:** (vazia)

---

## Endpoints da API

Base: `http://localhost:8080/api`

| Método | Rota                  | Descrição |
|--------|-----------------------|-----------|
| GET    | `/emocoes`            | Lista as emoções disponíveis |
| GET    | `/registros`          | Lista os registros (filtros opcionais: `emocao`, `dias`) |
| GET    | `/registros/resumo`   | Resumo do período (filtro opcional: `dias`) |
| GET    | `/registros/{id}`     | Busca um registro pelo id |
| POST   | `/registros`          | Cria um registro |
| PUT    | `/registros/{id}`     | Atualiza um registro |
| DELETE | `/registros/{id}`     | Exclui um registro |

O parâmetro `dias=1` significa "hoje", e `dias=7` significa os últimos 7 dias contando com hoje.

### Exemplo de requisição (POST/PUT)

```json
{
  "emocao": "ALEGRIA",
  "intensidade": 4,
  "gatilho": "Passei na prova",
  "nota": "Estudei bastante e deu certo."
}
```

### Exemplo de resposta

```json
{
  "id": 1,
  "emocao": "ALEGRIA",
  "emocaoNome": "Alegria",
  "intensidade": 4,
  "gatilho": "Passei na prova",
  "nota": "Estudei bastante e deu certo.",
  "dataHora": "2026-12-13T19:30:00"
}
```

### Exemplo de erro de validação

```json
{
  "status": 400,
  "mensagem": "Dados inválidos",
  "campos": {
    "intensidade": "A intensidade máxima é 5"
  }
}
```

---

## Autor

Desenvolvido por **[Seu nome]** para a disciplina de Programação Orientada a Objetos (POO) do curso de Análise e Desenvolvimento de Sistemas (ADS) do IFBA, campus Eunápolis.
