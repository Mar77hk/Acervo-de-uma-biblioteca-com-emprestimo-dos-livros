# Conferência das correções solicitadas pelo professor

Esta lista registra o que foi verificado no código-fonte do projeto e o que permanece como tarefa da equipe.

| Apontamento do professor | Situação no código | Evidência |
|---|---|---|
| Substituir H2 por um SGBD mais robusto | Corrigido na aplicação | MySQL 8.4 em `compose.yaml` e `application.properties`; H2 está apenas no escopo `test` do Maven. |
| Restringir acesso às páginas com Spring Security | Corrigido e coberto por testes | `SecurityConfig` libera login, cadastro público e arquivos estáticos; demais rotas exigem autenticação; rotas administrativas exigem `FUNCIONARIO`. |
| Popular o banco com dados de teste | Implementado | `DataInitializer` cria funcionário, usuários comuns, editoras, livros e exemplares no início, se necessário. |
| Remover a entidade `Autor` e guardar somente nomes | Corrigido | Não há entidade `Autor`; `Livro` usa `List<String>` com `@ElementCollection`, e o formulário aceita nomes separados por ponto e vírgula. |
| Controladores devem acessar serviços e serviços devem acessar DAOs | Corrigido na estrutura observada | Controladores injetam interfaces em `service/spec`; implementações em `service/impl` usam repositórios. Nenhum controlador injeta diretamente um repositório. |
| Usar injeção de dependência do Spring | Implementado | Componentes recebem dependências pelo Spring com `@Autowired`. Serviços usam `@Transactional`. |
| Commits de todos os integrantes | Não é possível resolver dentro do ZIP | Cada integrante precisa fazer commits e push no repositório GitHub usando sua própria conta. O ZIP não inclui `.git`. |

## Ajuste adicional relacionado aos testes

A busca de livros devolvia entidades com autores e editora associados de forma preguiçosa (`LAZY`). Isso pode causar `LazyInitializationException` quando um teste acessa essas informações depois que a transação do serviço terminou. A consulta em `LivroRepository` agora usa `@EntityGraph` para carregar `autores` e `editora` junto com os livros. O teste de carga inicial acessa esses dados fora do serviço para cobrir esse caso.

Também foram adicionados testes de segurança para verificar redirecionamento de usuários não autenticados, bloqueio de usuários comuns nas rotas administrativas e acesso permitido a funcionários.

## Limite da validação nesta entrega

A estrutura, as configurações e os caminhos do código foram inspecionados. Não foi possível executar `mvnw clean test` nem subir o MySQL neste ambiente de edição: o Maven não estava instalado, o download do wrapper foi bloqueado pela indisponibilidade de DNS/rede, e o comando Docker não está instalado. Portanto, os testes adicionados precisam ser executados localmente no computador da equipe, seguindo o `README.md`.
