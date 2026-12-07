package br.edu.ufscar.biblioteca.config;

import br.edu.ufscar.biblioteca.domain.Editora;
import br.edu.ufscar.biblioteca.domain.TipoUsuario;
import br.edu.ufscar.biblioteca.service.spec.IEditoraService;
import br.edu.ufscar.biblioteca.service.spec.ILivroService;
import br.edu.ufscar.biblioteca.service.spec.IUsuarioService;
import br.edu.ufscar.biblioteca.web.LivroForm;
import br.edu.ufscar.biblioteca.web.UsuarioForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Popula o banco com dados de teste antes de a aplicação ficar disponível.
 * Cada bloco só executa se ainda não houver dados, então reiniciar a aplicação não duplica registros.
 */
@Configuration
public class DataInitializer {

    private static final String RESPONSAVEL = "Sistema";

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IEditoraService editoraService;

    @Autowired
    private ILivroService livroService;

    @Bean
    CommandLineRunner popularBanco() {
        return args -> {
            criarUsuarios();
            criarEditoras();
            criarLivros();
        };
    }

    private void criarUsuarios() {
        if (usuarioService.contarPorTipo(TipoUsuario.FUNCIONARIO) == 0) {
            usuarioService.cadastrar(usuario("Administrador da Biblioteca", "admin@biblioteca.local",
                "00000000000", "13560000", "Biblioteca123!"), TipoUsuario.FUNCIONARIO, RESPONSAVEL);
        }
        if (usuarioService.contarPorTipo(TipoUsuario.COMUM) == 0) {
            usuarioService.cadastrar(usuario("Maria Souza", "maria@biblioteca.local",
                "11144477735", "13565905", "Usuario123!"), TipoUsuario.COMUM, RESPONSAVEL);
            usuarioService.cadastrar(usuario("João Pereira", "joao@biblioteca.local",
                "52998224725", "13560970", "Usuario123!"), TipoUsuario.COMUM, RESPONSAVEL);
        }
    }

    private void criarEditoras() {
        List<Editora> existentes = editoraService.listar();
        if (existentes.stream().noneMatch(e -> e.getRazaoSocial().equalsIgnoreCase("Pearson Prentice Hall"))) {
            editoraService.salvar(editora("Pearson Prentice Hall", "11222333000181", "Rua Nelson Francisco, 26", "São Paulo"), RESPONSAVEL);
        }
        if (existentes.stream().noneMatch(e -> e.getRazaoSocial().equalsIgnoreCase("Addison-Wesley"))) {
            editoraService.salvar(editora("Addison-Wesley", "22333444000172", "Avenida Paulista, 1000", "São Paulo"), RESPONSAVEL);
        }
        if (existentes.stream().noneMatch(e -> e.getRazaoSocial().equalsIgnoreCase("Companhia das Letras"))) {
            editoraService.salvar(editora("Companhia das Letras", "33444555000163", "Rua Bandeira Paulista, 702", "São Paulo"), RESPONSAVEL);
        }
    }

    private void criarLivros() {
        if (livroService.contar() > 0) return;
        List<Editora> editoras = editoraService.listar();
        Long pearson = idEditora(editoras, "Pearson Prentice Hall");
        Long addison = idEditora(editoras, "Addison-Wesley");
        Long companhia = idEditora(editoras, "Companhia das Letras");

        livroService.salvar(livro("Clean Code", 1, "9780132350884", pearson, "Robert C. Martin", 3), RESPONSAVEL);
        livroService.salvar(livro("Effective Java", 1, "9780134685991", addison, "Joshua Bloch", 2), RESPONSAVEL);
        livroService.salvar(livro("Design Patterns", 1, "9780201633610", addison,
            "Erich Gamma; Richard Helm; Ralph Johnson; John Vlissides", 2), RESPONSAVEL);
        livroService.salvar(livro("Dom Casmurro", 1, "9788535911664", companhia, "Machado de Assis", 4), RESPONSAVEL);
        livroService.salvar(livro("Memórias Póstumas de Brás Cubas", 1, "9788535911671", companhia, "Machado de Assis", 2), RESPONSAVEL);
    }

    private UsuarioForm usuario(String nome, String email, String cpf, String cep, String senha) {
        UsuarioForm f = new UsuarioForm();
        f.setNome(nome); f.setEmail(email); f.setCpf(cpf); f.setCep(cep); f.setSenha(senha);
        return f;
    }

    private Editora editora(String razaoSocial, String cnpj, String endereco, String cidade) {
        Editora e = new Editora();
        e.setRazaoSocial(razaoSocial); e.setCnpj(cnpj); e.setEndereco(endereco); e.setCidade(cidade);
        return e;
    }

    private LivroForm livro(String titulo, int volume, String isbn, Long editoraId, String autores, int exemplares) {
        LivroForm f = new LivroForm();
        f.setTitulo(titulo); f.setNumeroVolume(volume); f.setIsbn(isbn);
        f.setEditoraId(editoraId); f.setAutores(autores); f.setQuantidadeExemplares(exemplares);
        return f;
    }

    private Long idEditora(List<Editora> editoras, String razaoSocial) {
        return editoras.stream().filter(e -> e.getRazaoSocial().equals(razaoSocial)).findFirst().orElseThrow().getId();
    }
}
