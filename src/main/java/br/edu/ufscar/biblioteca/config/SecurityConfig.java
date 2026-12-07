package br.edu.ufscar.biblioteca.config;

import br.edu.ufscar.biblioteca.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return identificador -> usuarios.findByEmailIgnoreCaseOrCpf(identificador, identificador)
            .map(u -> User.withUsername(u.getEmail())
                .password(u.getSenha())
                .roles(u.getTipoUsuario().name())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Unicas rotas liberadas sem login: tela de login, auto cadastro (necessario para
                // criar a primeira conta), arquivos estaticos e a pagina de erro.
                .requestMatchers(
                    "/login", "/cadastro", "/css/**", "/js/**", "/images/**", "/error", "/favicon.ico"
                ).permitAll()
                // Operacoes administrativas exigem perfil FUNCIONARIO.
                .requestMatchers(
                    "/admin/**", "/editoras/**", "/exemplares/**", "/emprestimos/**", "/historico/**"
                ).hasRole("FUNCIONARIO")
                // Pagina inicial (/), consulta ao acervo (/livros/**) e qualquer rota nova: exigem login.
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("identificador")
                .passwordParameter("senha")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?erro=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?saiu=true")
                .permitAll()
            );

        return http.build();
    }
}
