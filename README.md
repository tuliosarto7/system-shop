# Sistema de Gestão de Vendas - API REST

API REST desenvolvida com **Java e Spring Boot** para gerenciamento de produtos, clientes, vendas e controle de estoque.

O projeto foi desenvolvido com foco em **boas práticas de arquitetura backend**, separação de responsabilidades e organização de código.

---

# Tecnologias

- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- REST API
- Postman

---
# Regras de Negócio Implementadas

- Cadastro de produtos
- Cadastro de clientes
- Registro de vendas
- Vendas com múltiplos itens
- Cálculo automático do total da venda
- Controle automático de estoque
- Validação para impedir estoque negativo
- Atualização de estoque ao cancelar venda

---
# Arquitetura

O projeto segue uma arquitetura em camadas com separação clara de responsabilidades.

Camadas da aplicação:

- Controller
- Service
- Repository
- Model (Entities)
- DTO
- Exception Handler

Fluxo da requisição:

Client → Controller → Service → Repository → Database

---

# Boas Práticas Aplicadas

### Clean Architecture 

- Separação clara entre camadas
- Regras de negócio isoladas na camada de Service
- Controllers responsáveis apenas por requisições HTTP
- Repositories responsáveis apenas pelo acesso ao banco

---

### SOLID

Aplicação de princípios fundamentais de design de software:

- **Single Responsibility Principle**  
  Cada classe possui apenas uma responsabilidade.

- **Dependency Injection**  
  Uso de injeção de dependência do Spring para reduzir acoplamento.

---

### DTO Pattern

Utilização de **DTOs (Data Transfer Objects)** para:

- evitar exposição direta das entidades
- controlar dados enviados e recebidos pela API
- facilitar evolução da aplicação

Exemplo:

ProdutoDTO  
VendaDTO  
ItemVendaDTO  

---

### Repository Pattern

Uso do **Spring Data JPA** para abstração da camada de persistência.

Benefícios:

- redução de código boilerplate
- operações CRUD simplificadas
- integração com Hibernate

---

### Tratamento Global de Exceções

Implementação de tratamento centralizado utilizando:

- `@RestControllerAdvice`
- Exceptions customizadas

---

# Modelagem de Domínio

Principais entidades:

- Produto
- Cliente
- Venda
- ItemVenda

Relacionamentos:

Cliente → Vendas  
Venda → Itens  
ItemVenda → Produto  

---

# Features possíveis

- Spring Security
- JWT Authentication
- Microsserviços
- Mensageria (Kafka / RabbitMQ)
- Docker
- Testes automatizados
