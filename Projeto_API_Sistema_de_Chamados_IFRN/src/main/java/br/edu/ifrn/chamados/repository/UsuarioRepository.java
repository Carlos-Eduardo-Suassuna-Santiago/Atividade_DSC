package br.edu.ifrn.chamados.repository;
import br.edu.ifrn.chamados.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface UsuarioRepository extends JpaRepository<Usuario,Long>, JpaSpecificationExecutor<Usuario> {
    boolean existsByEmailIgnoreCase(String email);
    java.util.Optional<Usuario> findByEmailIgnoreCase(String email);
}
