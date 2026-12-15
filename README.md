# Vendas Online: cadastro de clientes na web

Atividade do curso Desenvolvedor Back-End Java (EBAC), Módulo 38: uma aplicação web completa, da tela ao banco. Uma página JSF cadastra, lista, altera e exclui clientes, que ficam gravados no PostgreSQL.

**Autora:** Clarisse Montenegro

![Tela com dois clientes fictícios cadastrados e o formulário](docs/cadastro.png)

## Objetivo

| O que a atividade pede | Onde está |
|---|---|
| Uma página JSF | [list.xhtml](src/main/webapp/cliente/list.xhtml) |
| Um controller, que recebe as informações da página | [ClienteController](src/main/java/br/com/rpires/controller/ClienteController.java) |
| Um serviço, com as regras de negócio | [ClienteService](src/main/java/br/com/rpires/service/ClienteService.java) |
| Um repositório com JPA | [GenericDAO](src/main/java/br/com/rpires/dao/GenericDAO.java) e [ClienteDAO](src/main/java/br/com/rpires/dao/ClienteDAO.java) |
| Uma entidade mapeada com JPA | [Cliente](src/main/java/br/com/rpires/domain/Cliente.java) |
| O cadastro gravado no PostgreSQL | Tabela `tb_cliente`, criada pelo Hibernate |

## Como funciona

```mermaid
flowchart LR
    N[Navegador] --> P[list.xhtml]
    P --> C[ClienteController]
    C --> S[ClienteService]
    S --> D[ClienteDAO]
    D --> DS[Data source do WildFly]
    DS --> B[(PostgreSQL: vendas_web)]
```

Não há um método `main`. O Maven gera o arquivo `VendasOnline.war`, e quem o executa é o servidor WildFly. É o servidor que:

- cria os objetos e liga uns aos outros (`@Inject`);
- entrega o `EntityManager` pronto (`@PersistenceContext`);
- abre e termina a transação de cada método do serviço (`@Stateless`);
- guarda o endereço, o usuário e a senha do banco, que assim ficam fora do projeto.

### As regras

Estão todas no serviço:

| Regra | Mensagem na tela |
|---|---|
| O CPF precisa ser válido, pelos dígitos verificadores | `CPF inválido` |
| Dois clientes não podem ter o mesmo CPF | `Já existe um cliente com esse CPF` |
| O telefone tem DDD e 8 ou 9 números | `Telefone inválido: digite o DDD e o número` |
| O número do endereço é maior que zero | `O número precisa ser maior que zero` |
| Um campo só com espaços conta como vazio | `Nome: preencha este campo`, com o nome de cada campo |
| Um cliente já excluído não pode ser alterado | `Este cliente já foi excluído` |

Antes de chegar ao serviço, a própria página confere se os campos foram preenchidos, o formato do e-mail e se o número só tem algarismos:

![Mensagens ao lado dos campos com erro](docs/validacao.png)

## Ambiente

| Item | Versão |
|---|---|
| Java (JDK) | 11 ou superior para compilar |
| JDK usado nos testes | 21.0.13, com o código compilado para o Java 11 (`maven.compiler.release`) |
| Maven | 3.9 ou superior (testado com o 3.10.2) |
| WildFly | 26.1.3.Final |
| PrimeFaces | 11.0.0 |
| PostgreSQL | 19 |
| Driver JDBC do PostgreSQL | 42.7.15, instalado no servidor |
| JUnit | 4.13.2 |

O WildFly 26 é a última versão com os pacotes `javax`. A partir da 27, eles passam a se chamar `jakarta`, e este código não funciona. O WildFly 26 é indicado para o Java 8, 11 e 17; nos meus testes, também funcionou com o 21.

## Instalação

```powershell
git clone https://github.com/MontenegroEngComp/VendasOnline_Mod38.git
cd VendasOnline_Mod38
```

### 1. O banco

No pgAdmin, com o usuário `postgres`, execute **um comando por vez**. O primeiro, só se o usuário `ebac` ainda não existir:

```sql
CREATE ROLE ebac LOGIN PASSWORD 'ebac';
```

```sql
CREATE DATABASE vendas_web OWNER ebac;
```

A senha `ebac` só serve para este exercício, em um banco local. O Hibernate cria a tabela quando a aplicação sobe.

### 2. O servidor e o data source

1. Baixe o [wildfly-26.1.3.Final.zip](https://github.com/wildfly/wildfly/releases/download/26.1.3.Final/wildfly-26.1.3.Final.zip) e extraia em uma pasta. Nos exemplos, `C:\servidores`.
2. Com o servidor **parado**, crie a pasta `modules\org\postgresql\main` dentro do WildFly.
3. Coloque nela o [driver do PostgreSQL](https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar) e este arquivo `module.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="org.postgresql">
    <resources>
        <resource-root path="postgresql-42.7.15.jar"/>
    </resources>
    <dependencies>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
```

4. Faça uma cópia de `standalone\configuration\standalone.xml` e abra o original. Dentro de `<datasources>`, depois do `</datasource>` que já existe, cole:

```xml
<datasource jndi-name="java:/PostgresDS" pool-name="PostgresDS" enabled="true">
    <connection-url>jdbc:postgresql://localhost:5432/vendas_web</connection-url>
    <driver>postgresql</driver>
    <security>
        <user-name>ebac</user-name>
        <password>ebac</password>
    </security>
</datasource>
```

5. Logo abaixo, dentro de `<drivers>`, cole:

```xml
<driver name="postgresql" module="org.postgresql">
    <driver-class>org.postgresql.Driver</driver-class>
</driver>
```

## Como rodar

**Só os testes**, sem servidor e sem banco:

```powershell
mvn test
```

O resultado esperado termina com:

```text
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

**A aplicação.** Em um terminal separado, inicie o servidor e espere a linha com `WildFly Full 26.1.3.Final` e `started`:

```powershell
C:\servidores\wildfly-26.1.3.Final\bin\standalone.bat
```

Na pasta do projeto, gere o `.war` e copie para o servidor:

```powershell
mvn clean package
Copy-Item target\VendasOnline.war C:\servidores\wildfly-26.1.3.Final\standalone\deployments\
```

Abra http://localhost:8080/VendasOnline. Para testar, use um CPF fictício válido, como `529.982.247-25`.

### Se algo der errado

Comece pela **primeira** mensagem `ERROR` no terminal do servidor.

| Sintoma | O que verificar |
|---|---|
| Aparece `VendasOnline.war.failed`, citando `PostgresDS` | O nome do data source ou o módulo do driver está diferente do que foi mostrado acima |
| Erro ao conectar ao banco | PostgreSQL parado, banco `vendas_web` não criado ou senha diferente |
| O servidor não inicia depois de mexer no `standalone.xml` | Uma tag ficou errada. Volte à cópia |
| Página 404 | O endereço diferencia maiúsculas: `/VendasOnline` |
| A porta 8080 está em uso | Inicie com `standalone.bat "-Djboss.socket.binding.port-offset=100"` e use a 8180 |

## Os testes

São 13 testes em JUnit 4. O serviço é testado com um DAO falso, que guarda os clientes em uma lista, e por isso não precisa do servidor nem do banco.

| Classe | Testes | O que verifica |
|---|---|---|
| [CpfUtilTest](src/test/java/br/com/rpires/util/CpfUtilTest.java) | 3 | CPF válido, inválido e formatado |
| [ClienteServiceTest](src/test/java/br/com/rpires/service/ClienteServiceTest.java) | 10 | Cada regra do serviço, ao cadastrar e ao alterar |

A página, o controller, o DAO e o banco foram conferidos juntos, com a aplicação publicada em um WildFly 26.1.3 e um PostgreSQL 19 temporários, e um navegador automatizado:

| Ação | Resultado |
|---|---|
| Cadastrar com tudo vazio | Uma mensagem ao lado de cada campo |
| CPF `111.111.111-11` | `CPF inválido` |
| Cadastrar com os dados certos | `Cliente cadastrado`, e a linha aparece na tabela |
| O mesmo CPF de novo | `Já existe um cliente com esse CPF` |
| Editar o nome e atualizar | O nome muda na tabela |
| Excluir e responder **Não** | Nada muda |
| Excluir e responder **Sim** | A linha some |
| Atualizar um cliente excluído durante a edição | Aviso, e nada é gravado |
| O banco recusa o cadastro | Aviso, e o botão continua sendo **Cadastrar** |

### Falhas provocadas

Para conferir se os testes encontram erros, alterei o código de propósito e desfiz cada alteração depois:

| Alteração | Testes que falham |
|---|---|
| Não conferir o CPF | 1 |
| Conferir só o primeiro dígito verificador | 2 |
| Aceitar CPF com todos os números iguais | 1 |
| Aceitar CPF repetido | 2 |
| Recusar o CPF do próprio cliente ao alterar | 1 |
| Guardar o CPF com a máscara | 2 |
| Alterar um cliente já excluído | 1 |
| Aceitar campo só com espaços | 1 |
| Não tirar os espaços das pontas | 1 |
| Aceitar só celular | 1 |
| Aceitar telefone de qualquer tamanho | 1 |
| Aceitar número zero | 1 |

## Melhorias aplicadas

Em relação à proposta inicial da atividade:

| Melhoria | Antes | Agora |
|---|---|---|
| Alterar um cliente já excluído, por exemplo, em outra aba | O `merge` da JPA cadastrava o cliente de novo, com outro id, e a tela dizia `Cliente atualizado` | O serviço avisa que ele já foi excluído |
| Cadastro recusado pelo banco | O botão virava **Atualizar**, porque o id é preenchido antes da gravação | O cliente continua sendo novo, e o botão, **Cadastrar** |
| Campos só com espaços | Eram gravados | São recusados, e os espaços das pontas são retirados |
| Número do endereço | Aceitava `-5` | Precisa ser maior que zero |
| Telefone | A máscara só aceitava celular | Aceita fixo e celular, e o serviço confere |
| Idioma das mensagens | Dependia do navegador | Sempre em português |
| Aparência | Títulos com outra fonte, e o aviso cobria os botões da tabela | Uma fonte só, botões separados e aviso embaixo da tela |

O ponto de partida é o [projeto do professor](https://github.com/digaomilleniun/backend-java-ebac/tree/main/mod38/VendasOnline), que tem também produto e venda. Aqui há só o cliente, como pede a atividade. O CPF e o telefone são guardados como texto, e não como número, para não perder o zero do começo.

## Organização do código

```text
pom.xml                     Bibliotecas e versão do Java
docs/                       Capturas de tela
src/main/java/br/com/rpires/
├── controller/             ClienteController: liga a página ao serviço
├── dao/                    GenericDAO, IClienteDAO e ClienteDAO
├── domain/                 Cliente
├── exceptions/             NegocioException: uma regra não foi cumprida
├── service/                IClienteService e ClienteService: as regras
└── util/                   CpfUtil: valida e formata o CPF
src/main/resources/META-INF/
└── persistence.xml         Configuração da JPA
src/main/webapp/
├── index.xhtml             Página inicial
├── cliente/list.xhtml      Tabela e formulário
├── resources/css/          Estilo da página
└── WEB-INF/                web.xml, beans.xml e faces-config.xml
src/test/java/br/com/rpires/
├── service/                ClienteServiceTest
└── util/                   CpfUtilTest
```

## Limites do projeto

- Não há login: quem abre o endereço pode alterar e excluir clientes.
- Se duas pessoas alteram o mesmo cliente ao mesmo tempo, vale a última gravação.
- Se a página fica aberta até a sessão terminar, os botões param de responder, sem aviso. É preciso recarregar.
- Ao editar, o telefone aparece só com os números, sem a máscara.
- O estado é um texto livre.
- A tabela mostra todos os clientes, sem paginação nem busca.
