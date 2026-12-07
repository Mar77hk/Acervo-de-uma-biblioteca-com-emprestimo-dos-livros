# Roteiro de execução local — Biblioteca

Este roteiro descreve como executar o projeto no Windows usando Visual Studio Code, Java 21, Maven Wrapper, Docker Desktop e MySQL 8.4.

## 1. Pré-requisitos

- Windows 10/11.
- JDK 21 instalado e disponível no PATH (`java -version`).
- Docker Desktop instalado e em execução.
- Visual Studio Code.
- Internet na primeira compilação para baixar o Maven e as dependências.
- Extensões recomendadas: Extension Pack for Java e Spring Boot Extension Pack.

## 2. Abrir o projeto

Extraia o ZIP e abra no VS Code a pasta `biblioteca-projeto-completo`, que contém `pom.xml`, `compose.yaml`, `mvnw.cmd` e `src`.

## 3. Subir o MySQL

No terminal integrado do VS Code, execute:

```powershell
docker compose up -d mysql
docker compose ps
```

Espere o serviço `mysql` apresentar o estado `healthy`. Na primeira inicialização, o MySQL pode levar alguns instantes.

O Compose cria o banco `biblioteca`, o usuário `biblioteca`, a senha local `biblioteca_dev_2026` e o volume persistente `biblioteca_mysql_data`.

## 4. Executar os testes

```powershell
.\mvnw.cmd clean test
```

Os testes usam H2 em memória. Eles não precisam que o MySQL esteja em execução. A primeira execução precisa de internet para baixar Maven e as dependências.

## 5. Iniciar a aplicação

```powershell
.\mvnw.cmd spring-boot:run
```

Acesse `http://localhost:8080`. Para encerrar, pressione `Ctrl + C` no terminal.

Também é possível usar **Run and Debug** do VS Code com a configuração `Executar Biblioteca`.

## 6. Contas iniciais

Na primeira execução em banco vazio, o sistema cria automaticamente uma conta de funcionário e duas contas comuns:

| Perfil | E-mail | CPF | Senha |
|---|---|---|---|
| Funcionário | `admin@biblioteca.local` | `00000000000` | `Biblioteca123!` |
| Usuário comum | `maria@biblioteca.local` | `11144477735` | `Usuario123!` |
| Usuário comum | `joao@biblioteca.local` | `52998224725` | `Usuario123!` |

As credenciais são apenas para demonstração local.

## 7. Controle de acesso

Sem login, ficam disponíveis apenas `/login`, `/cadastro`, os recursos estáticos e `/error`. A página inicial e a pesquisa de livros exigem autenticação. As rotas `/admin/**`, `/editoras/**`, `/exemplares/**`, `/emprestimos/**` e `/historico/**` exigem o perfil `FUNCIONARIO`.

## 8. Parar o banco

Para parar o container sem apagar os dados:

```powershell
docker compose down
```

Não use `docker compose down -v` a menos que queira apagar o volume do banco e recriar a base do zero.

## 9. Solução de problemas

- **`Communications link failure`:** confirme que o Docker Desktop está ativo, o serviço `mysql` está `healthy` e a porta 3306 está livre.
- **Porta 3306 ocupada:** encerre o outro servidor MySQL ou altere a porta no `compose.yaml` e a porta correspondente em `src/main/resources/application.properties`.
- **Porta 8080 ocupada:** encerre o processo que usa a porta ou altere `server.port` em `application.properties`.
- **Falha ao baixar Maven/dependências:** verifique a conexão com a internet e execute novamente o comando Maven.

## 10. Commits no GitHub

O ZIP não inclui `.git`. Para comprovar participação individual, cada integrante deve usar sua própria conta Git, criar commits das próprias alterações e enviar as alterações ao repositório remoto.

```powershell
git log --all --oneline --graph --decorate
git shortlog -sne --all
git log --all --author="Nome do integrante" --oneline
```

## 11. Observações sobre o banco e os autores

A aplicação normal utiliza MySQL 8.4. O H2 existe exclusivamente em memória para os testes automatizados. Os autores ficam armazenados como nomes (`List<String>`) na coleção `livro_autores`; não há mais entidade `Autor`.

A base H2 antiga não é convertida automaticamente para MySQL. Caso exista uma base MySQL criada por uma versão anterior do projeto, faça backup antes de qualquer reset. O comando `docker compose down -v` apaga os dados persistidos no volume.
