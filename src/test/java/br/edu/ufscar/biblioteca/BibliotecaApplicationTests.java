package br.edu.ufscar.biblioteca;

import br.edu.ufscar.biblioteca.domain.TipoUsuario;
import br.edu.ufscar.biblioteca.repository.UsuarioRepository;
import br.edu.ufscar.biblioteca.service.spec.IEditoraService;
import br.edu.ufscar.biblioteca.service.spec.ILivroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class BibliotecaApplicationTests {

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ILivroService livroService;

    @Autowired
    private IEditoraService editoraService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextoInicia() {
        // A inicializacao do contexto confirma que os componentes Spring foram carregados.
    }

    @Test
    void senhaDoFuncionarioInicialEhArmazenadaComHashBcrypt() {
        var funcionario = usuarios.findByEmailIgnoreCaseOrCpf(
            "admin@biblioteca.local", "00000000000"
        ).orElseThrow();

        assertNotNull(funcionario.getSenha());
        assertNotEquals("Biblioteca123!", funcionario.getSenha());
        assertTrue(funcionario.getSenha().startsWith("$2"));
        assertTrue(passwordEncoder.matches("Biblioteca123!", funcionario.getSenha()));
        assertTrue(funcionario.getTipoUsuario() == TipoUsuario.FUNCIONARIO);
    }

    @Test
    void bancoEPopuladoComDadosDeTesteNaInicializacao() {
        assertTrue(livroService.contar() >= 5);
        assertTrue(editoraService.listar().size() >= 3);

        // Tambem verifica que autores e editora continuam acessiveis fora da transacao
        // interna do servico (evita erro de LazyInitializationException nos testes).
        var livros = livroService.buscar(null, "machado", null, null);
        assertEquals(2, livros.size());
        assertTrue(livros.get(0).getAutores().contains("Machado de Assis"));
        assertNotNull(livros.get(0).getEditora().getRazaoSocial());
    }

    @Test
    void consultaAoAcervoExigeAutenticacao() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/livros"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/livros/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void paginaDeLoginECadastroContinuamPublicas() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/cadastro")).andExpect(status().isOk());
    }

    @Test
    void rotasAdministrativasTambemExigemAutenticacao() throws Exception {
        mockMvc.perform(get("/editoras"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/admin/usuarios"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "usuario@biblioteca.local", roles = "COMUM")
    void usuarioComumNaoAcessaOperacoesDeFuncionario() throws Exception {
        mockMvc.perform(get("/editoras")).andExpect(status().isForbidden());
        mockMvc.perform(get("/exemplares")).andExpect(status().isForbidden());
        mockMvc.perform(get("/emprestimos")).andExpect(status().isForbidden());
        mockMvc.perform(get("/historico")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/usuarios")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/livros/novo")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "funcionario@biblioteca.local", roles = "FUNCIONARIO")
    void funcionarioConsegueAcessarAsAreasAdministrativas() throws Exception {
        mockMvc.perform(get("/editoras")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/usuarios")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/livros/novo")).andExpect(status().isOk());
    }
}
