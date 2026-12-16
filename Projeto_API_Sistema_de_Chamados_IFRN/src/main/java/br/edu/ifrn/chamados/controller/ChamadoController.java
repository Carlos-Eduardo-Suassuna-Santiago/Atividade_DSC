package br.edu.ifrn.chamados.controller;

import br.edu.ifrn.chamados.dto.Dtos.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestController @RequestMapping("/chamados")
public class ChamadoController {
    private final ChamadoService service; private final br.edu.ifrn.chamados.dto.ChamadoMapper mapper;
    public ChamadoController(ChamadoService s,br.edu.ifrn.chamados.dto.ChamadoMapper m){service=s;mapper=m;}
    private ChamadoResponse dto(Chamado c){return mapper.toResponse(c);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ChamadoResponse abrir(@Valid @RequestBody ChamadoRequest r, @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){var me=service.usuarioPorEmail(user.getUsername());return dto(service.abrir(new ChamadoRequest(r.titulo(),r.descricao(),r.local(),r.prioridade(),me.getId(),r.categoriaId())));}
    @GetMapping public Pagina<ChamadoResponse> listar(@RequestParam(required=false) StatusChamado status,@RequestParam(required=false) Prioridade prioridade,@RequestParam(required=false) Long setorId,@RequestParam(required=false) Long categoriaId,@RequestParam(required=false) Long solicitanteId,@RequestParam(required=false) Long tecnicoId,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,Pageable p,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){var me=service.usuarioPorEmail(user.getUsername());if(me.getTipo()==TipoUsuario.SOLICITANTE)solicitanteId=me.getId();if(me.getTipo()==TipoUsuario.TECNICO)setorId=me.getSetor().getId();Page<Chamado> page=service.listar(status,prioridade,setorId,categoriaId,solicitanteId,tecnicoId,dataInicio,dataFim,p);return new Pagina<>(page.map(this::dto).getContent(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages());}
    @GetMapping("/{id}") public ChamadoResponse detalhe(@PathVariable Long id,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){var c=service.detalhar(id);var me=service.usuarioPorEmail(user.getUsername());if(me.getTipo()==TipoUsuario.SOLICITANTE&&!c.getSolicitante().getId().equals(me.getId()))throw new br.edu.ifrn.chamados.exception.Erros.AcessoNegado("Você só pode consultar seus próprios chamados.");if(me.getTipo()==TipoUsuario.TECNICO&&!c.getCategoria().getSetor().getId().equals(me.getSetor().getId()))throw new br.edu.ifrn.chamados.exception.Erros.AcessoNegado("Você só pode consultar chamados do seu setor.");return dto(c);}
    @PatchMapping("/{id}") public ChamadoResponse atualizar(@PathVariable Long id,@RequestBody ChamadoUpdateRequest r,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){return dto(service.atualizar(id,r,service.usuarioPorEmail(user.getUsername()).getId()));}
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('TECNICO')") @PatchMapping("/{id}/assumir") public ChamadoResponse assumir(@PathVariable Long id,@Valid @RequestBody AcaoRequest r,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){return dto(service.assumir(id,service.usuarioPorEmail(user.getUsername()).getId()));}
    @PatchMapping("/{id}/resolver") public ChamadoResponse resolver(@PathVariable Long id,@Valid @RequestBody SolucaoRequest r,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){return dto(service.resolver(id,new SolucaoRequest(r.solucao(),service.usuarioPorEmail(user.getUsername()).getId())));}
    @PatchMapping("/{id}/cancelar") public ChamadoResponse cancelar(@PathVariable Long id,@Valid @RequestBody AcaoRequest r,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){return dto(service.cancelar(id,service.usuarioPorEmail(user.getUsername()).getId()));}
    @PostMapping("/{id}/interacoes") @ResponseStatus(HttpStatus.CREATED) public InteracaoResponse interacao(@PathVariable Long id,@Valid @RequestBody InteracaoRequest r,@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user){return service.adicionarInteracaoResponse(id,new InteracaoRequest(r.texto(),service.usuarioPorEmail(user.getUsername()).getId()));}
}
