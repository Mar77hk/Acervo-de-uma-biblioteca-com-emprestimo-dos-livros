# Sistema Web de Gerenciamento de Biblioteca

Projeto acadêmico desenvolvido em Java 21 com Spring Boot 3.5.16, Spring MVC, Thymeleaf, Spring Data JPA, Spring Security e MySQL 8.4.

## Como executar no Windows com Visual Studio Code

### 1. Pré-requisitos

- JDK 21 instalado. Confira no terminal com `java -version`.
- Docker Desktop instalado e aberto.
- Visual Studio Code instalado.
- Internet na primeira execução para baixar o Maven e as dependências do projeto.

No VS Code, recomenda-se instalar as extensões **Extension Pack for Java** e **Spring Boot Extension Pack**.

### 2. Abrir a pasta correta

No GitHub, acesse a branch `Entrega-Final-Limpa`, clique em **Code → Download ZIP** e aguarde o download.

Extraia o arquivo ZIP em uma pasta do computador.

Abra o Visual Studio Code e selecione **File → Open Folder**.

Escolha a pasta extraída que contém diretamente os arquivos `pom.xml`, `compose.yaml`, `mvnw.cmd` e a pasta `src`.

**Importante:** não abra apenas a pasta `src`. O terminal precisa estar na raiz do projeto, onde está localizado o arquivo `pom.xml`.

### 3. Iniciar o banco de dados MySQL

Abra o terminal integrado do VS Code (`Terminal > New Terminal`) e confirme que ele está na pasta `\Acervo-de-uma-biblioteca-com-emprestimo-dos-livros-Entrega-Final-Limpa\Acervo-de-uma-biblioteca-com-emprestimo-dos-livros-Entrega-Final-Limpa`. Exemplo do caminho na minha máquina: "C:\Users\eduba\Downloads\Acervo-de-uma-biblioteca-com-emprestimo-dos-livros-Entrega-Final-Limpa\Acervo-de-uma-biblioteca-com-emprestimo-dos-livros-Entrega-Final-Limpa". 

Antes de executar qualquer coisa, abra o software `Docker Desktop` e certifique de que, no canto inferior esquerdo, esteja indicando `Engine running`.

Execute:

```powershell
docker compose up -d mysql
```
--------------------------------
Caso dê algum erro devido à já existir um container chamado `biblioteca-mysql` no seu computador, provavelmente criado quando executamos as versões anteriores do projeto, basta abrir o PowerShell e executar:

```powershell
docker ps -a --filter "name=biblioteca-mysql"
```
, encontrando o container que está causando o conflito.

Como ele pertence à versão antiga, não precisa manter esse container, portanto execute:

```powershell
docker rm -f biblioteca-mysql
```
Agora, execute novamente o MySQL. Na pasta do projeto que você acabou de baixar, execute:

```powershell
docker compose up -d mysql
```
Continue o processo abaixo.
--------------------------------
Confira o estado do banco:

```powershell
docker compose ps
```

Espere o serviço `mysql` ficar como `healthy` antes de iniciar a aplicação. Na primeira inicialização, o MySQL pode levar alguns instantes para preparar o banco.

O Docker cria automaticamente:

- Banco: `biblioteca`
- Usuário: `biblioteca`
- Senha local: `biblioteca_dev_2026`
- Porta local: `3306`
- Volume persistente: `biblioteca_mysql_data`

### 4. Executar os testes

Ainda na pasta do projeto, execute:

```powershell
.\mvnw.cmd clean test
```

Os testes usam H2 em memória, separado do banco MySQL. Portanto, **os testes não precisam que o Docker ou o MySQL estejam ligados**. Na primeira execução, o Maven e as dependências serão baixados pela internet.

### 5. Iniciar o sistema

Execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Quando aparecer a mensagem de inicialização do Spring Boot/Tomcat, abra no navegador:

```text
http://localhost:8080
```

Para encerrar o servidor, volte ao terminal e pressione `Ctrl + C`.

Também é possível iniciar pela tela **Run and Debug** do VS Code, usando a configuração **Executar Biblioteca**.

## Contas de demonstração

Na primeira inicialização com o banco vazio, o sistema cria automaticamente uma conta de funcionário e dois usuários comuns. As senhas são armazenadas com BCrypt.

**Funcionário (acesso administrativo)**

- E-mail: `admin@biblioteca.local`
- CPF: `00000000000`
- Senha: `Biblioteca123!`

**Usuários comuns (pesquisa do acervo)**

- E-mail: `maria@biblioteca.local` ou `joao@biblioteca.local`
- Senha: `Usuario123!`

Essas credenciais são destinadas exclusivamente à demonstração local. Não as reutilize em uma implantação pública.

## Controle de acesso

- Sem autenticação, ficam disponíveis somente a tela de login, o cadastro público de usuário e os arquivos estáticos necessários à interface.
- A página inicial e a pesquisa/detalhes dos livros exigem login.
- Cadastro e pesquisa do acervo ficam disponíveis para usuários autenticados.
- Cadastros administrativos, editoras, exemplares, empréstimos e histórico exigem perfil `FUNCIONARIO`.
- Usuário comum não consegue acessar rotas administrativas digitando o endereço diretamente; o Spring Security bloqueia essas requisições.

## Dados iniciais

Ao iniciar em um banco vazio, o sistema insere automaticamente:

- 3 editoras;
- 5 livros de demonstração;
- exemplares físicos para os livros;
- 1 funcionário e 2 usuários comuns.

A carga é executada na inicialização e evita inserir novamente os dados de demonstração quando eles já existem. O H2 é usado exclusivamente pelos testes automatizados; a aplicação normal utiliza MySQL.

## Organização do projeto

- `domain/`: entidades JPA.
- `repository/`: interfaces Spring Data JPA (DAOs).
- `service/spec/`: contratos dos serviços.
- `service/impl/`: regras de negócio, com `@Transactional` e acesso aos repositórios.
- `controller/`: controladores MVC, que acessam os serviços e não os repositórios diretamente.
- `config/`: segurança e carga inicial de dados.
- `web/`: objetos de formulário e atributos globais das páginas.
- `src/main/resources/templates/`: páginas Thymeleaf.
- `src/main/resources/static/`: CSS e JavaScript.
- `docs/EXECUCAO_LOCAL.md`: roteiro de execução.
- `docs/VALIDACAO_FEEDBACK.md`: conferência dos pontos apontados pelo professor.

Os autores dos livros são armazenados como uma lista de nomes (`List<String>`) associada ao livro. Não existe mais entidade `Autor` nem relacionamento N-N entre livros e autores.

## Problemas comuns

**O Docker não inicia ou o MySQL não fica `healthy`**

Abra o Docker Desktop e aguarde a inicialização. Confira com `docker compose ps`. Se a porta `3306` já estiver ocupada por outro MySQL, encerre o outro serviço ou altere o mapeamento no `compose.yaml` e a porta correspondente em `src/main/resources/application.properties`.

**Erro `Communications link failure` ao iniciar o Spring Boot**

O aplicativo não conseguiu alcançar o MySQL. Confirme que o container está `healthy` e que a porta, o usuário e a senha estão iguais em `compose.yaml` e `application.properties`.

**Erro ao baixar Maven ou dependências**

A primeira execução precisa de internet. Verifique a conexão e execute novamente `.\mvnw.cmd clean test`.

**Porta 8080 ocupada**

Encerre o outro processo que usa a porta 8080 ou altere `server.port` em `src/main/resources/application.properties`.

## Parar o banco sem apagar os dados

```powershell
docker compose down
```

Os dados continuam salvos no volume `biblioteca_mysql_data`.

**Atenção:** `docker compose down -v` remove o volume e apaga os dados do banco. Use esse comando somente quando realmente quiser recriar a base do zero.

## Configurar outro servidor MySQL

A aplicação aceita as variáveis de ambiente `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. Exemplo no PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/biblioteca?useSSL=true&serverTimezone=America/Sao_Paulo"
$env:DB_USERNAME = "seu_usuario"
$env:DB_PASSWORD = "sua_senha"
.\mvnw.cmd spring-boot:run
```

## Publicação no GitHub e commits da equipe

O ZIP não inclui a pasta `.git` e, portanto, não contém histórico de commits. Para atender à observação do professor, cada integrante deve entrar no repositório compartilhado usando sua própria conta Git, fazer commits das alterações pelas quais foi responsável e enviá-los ao GitHub.

Comandos úteis:

```powershell
git log --all --oneline --graph --decorate
git shortlog -sne --all
git log --all --author="Nome do integrante" --oneline
```

No GitHub, prefira manter este arquivo como `README.md`, pois ele é exibido automaticamente na página principal do repositório. O arquivo `README.txt` também acompanha o projeto como cópia em texto simples.

## Limitações conhecidas

- A interface de acessibilidade oferece seletor de idioma, leitura por voz do navegador, modo escuro, alto contraste e ajuste de fonte, mas nem todo o texto das páginas está traduzido.
- A leitura em voz depende do suporte e das vozes disponíveis no navegador/sistema.
- O requisito de resposta inferior a 10 segundos não foi medido; precisa ser testado no ambiente de demonstração.
- O banco local não é compartilhado automaticamente entre computadores diferentes. Para uma base comum, o MySQL precisa estar hospedado em um endereço acessível a todos.
- Antes de uso real, ainda seriam necessários reforço de validações, política de senhas, backup, privacidade e revisão de segurança.
