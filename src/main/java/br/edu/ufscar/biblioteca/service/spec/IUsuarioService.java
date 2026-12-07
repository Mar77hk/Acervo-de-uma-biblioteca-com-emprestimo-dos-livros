package br.edu.ufscar.biblioteca.service.spec;

import br.edu.ufscar.biblioteca.domain.TipoUsuario;
import br.edu.ufscar.biblioteca.domain.Usuario;
import br.edu.ufscar.biblioteca.web.UsuarioForm;
import java.util.List;

public interface IUsuarioService {
    Usuario cadastrar(UsuarioForm form, TipoUsuario tipo, String responsavel);
    List<Usuario> listar();
    long contarPorTipo(TipoUsuario tipo);
}
