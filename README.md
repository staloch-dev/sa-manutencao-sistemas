# EllemVeigaOficial
Projeto de TCC para a empresa Ellem Veiga

# 🛠️ Troubleshooting: Erro ao iniciar a aplicação (MySQL + JPA)

## Problema

Ao iniciar o projeto, o Spring Boot falhava ao subir o contexto da aplicação, exibindo uma cadeia longa de exceptions relacionadas a JPA/Hibernate que dificultavam identificar a causa raiz. Os erros ocorreram em sequência, sendo corrigidos um a um.

## Causas identificadas e soluções

### 1. Acesso negado ao MySQL

```
Access denied for user 'root'@'localhost' (using password: YES)
```

**Causa:** a senha configurada em `application.properties` não correspondia à senha real do usuário `root` no MySQL.

**Solução:** atualizar a propriedade com a senha correta:

```properties
spring.datasource.username=root
spring.datasource.password=SUA_SENHA_CORRETA
```

---

### 2. Query JPQL inválida no `VendaRepository`

```
Could not resolve attribute 'produtos' of 'com.tcc2.ellemVeigaOficial.models.Venda'
```

**Causa:** o método `buscarVendas` referenciava um atributo `produtos` que não existia na entidade `Venda`.

**Solução:** corrigir a query para usar o nome correto do relacionamento (`itensVenda`):

```java
@Query("SELECT v FROM Venda v LEFT JOIN v.itensVenda p WHERE " +
       "(:idVenda IS NULL OR v.id = :idVenda) AND " +
       "(:nomeCliente IS NULL OR (v.cliente IS NOT NULL AND LOWER(v.cliente.nome) LIKE LOWER(CONCAT('%', :nomeCliente, '%')))) AND " +
       "(:idPedido IS NULL OR v.pedido.id = :idPedido) AND " +
       "(:dataInicial IS NULL OR v.data >= :dataInicial) AND " +
       "(:dataFinal IS NULL OR v.data <= :dataFinal)")
List<Venda> buscarVendas(Long idVenda, String nomeCliente, Long idPedido, Date dataInicial, Date dataFinal);
```

---

### 3. Entidade `ItemVenda` inexistente

```
Caused by: java.lang.ClassNotFoundException: ItemVenda
```

**Causa:** a entidade `Venda` referenciava uma classe `ItemVenda` que nunca havia sido criada no projeto — um placeholder deixado no código como alternativa a um `@ManyToMany`, sem implementação real:

```java
@ManyToMany
private List<Produto> itens;
// ou
@OneToMany
private List<ItemVenda> itensVenda;
```

**Solução:** em vez de criar uma nova entidade do zero, foi reaproveitada a entidade `ProdutoVenda` já existente no projeto, que cumpre o papel de tabela associativa entre `Venda` e `Produto` (armazenando quantidade, valor unitário, desconto, tamanho, etc.).

---

### 4. Ajuste do mapeamento de relacionamento em `Venda.java`

**Antes:**

```java
@ManyToMany
private List<Produto> itens;
// ou
@OneToMany
private List<ItemVenda> itensVenda;
```

**Depois:**

```java
@OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<ProdutoVenda> itensVenda;
```

O `mappedBy = "venda"` reaproveita a foreign key já existente em `ProdutoVenda` (`@JoinColumn(name = "codven_pv")`), evitando a criação de tabelas de junção duplicadas ou desnecessárias no banco.

---

## Resultado

Após as correções, a aplicação inicializa normalmente:

```
Tomcat started on port 8080 (http) with context path '/'
Started EllemVeigaOficialApplication in 5.009 seconds
```

## Resumo rápido

| # | Erro | Causa | Correção |
|---|------|-------|----------|
| 1 | `Access denied for user 'root'@'localhost'` | Senha do MySQL incorreta no `application.properties` | Atualizar `spring.datasource.password` |
| 2 | `Could not resolve attribute 'produtos' of Venda` | Query JPQL referenciando atributo inexistente | Corrigir join para `v.itensVenda` |
| 3 | `ClassNotFoundException: ItemVenda` | Entidade nunca criada, apenas referenciada | Reaproveitar entidade `ProdutoVenda` já existente |
| 4 | Mapeamento de relacionamento ambíguo/duplicado em `Venda.java` | `@ManyToMany` e `@OneToMany` conflitantes | Usar `@OneToMany(mappedBy = "venda")` apontando para `ProdutoVenda` |