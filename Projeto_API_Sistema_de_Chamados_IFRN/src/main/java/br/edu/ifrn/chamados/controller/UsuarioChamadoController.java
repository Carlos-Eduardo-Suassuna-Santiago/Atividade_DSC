package br.edu.ifrn.chamados.controller;
import br.edu.ifrn.chamados.dto.Dtos.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.service.ChamadoService;
import br.edu.ifrn.chamados.dto.ChamadoMapper;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
@RestController @RequestMapping("/usuarios")
public class UsuarioChamadoController {
    private final ChamadoService service; private final ChamadoMapper mapper;
    public UsuarioChamadoController(ChamadoService s,ChamadoMapper m){service=s;mapper=m;}
    @GetMapping("/{id}/chamados") public Pagina<ChamadoResponse> listar(@PathVariable Long id,@RequestParam(required=false) StatusChamado status,Pageable p,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){var me=service.usuarioPorEmail(user.getUsername());if(!me.getId().equals(id)&&me.getTipo()!=TipoUsuario.ADMIN)throw new br.edu.ifrn.chamados.exception.Erros.AcessoNegado("Acesso negado.");Page<Chamado> page=service.doUsuario(id,status,p);return new Pagina<>(page.map(mapper::toResponse).getContent(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages());}
}
