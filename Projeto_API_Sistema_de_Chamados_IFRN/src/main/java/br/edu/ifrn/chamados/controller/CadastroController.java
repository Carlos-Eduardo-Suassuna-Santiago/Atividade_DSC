package br.edu.ifrn.chamados.controller;

import br.edu.ifrn.chamados.dto.Dtos.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.service.CadastroService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class CadastroController {
    private final CadastroService service;
    private final br.edu.ifrn.chamados.dto.SetorMapper setorMapper; private final br.edu.ifrn.chamados.dto.CategoriaMapper categoriaMapper; private final br.edu.ifrn.chamados.dto.UsuarioMapper usuarioMapper;
    public CadastroController(CadastroService s,br.edu.ifrn.chamados.dto.SetorMapper sm,br.edu.ifrn.chamados.dto.CategoriaMapper cm,br.edu.ifrn.chamados.dto.UsuarioMapper um){service=s;setorMapper=sm;categoriaMapper=cm;usuarioMapper=um;}
    private <T> Pagina<T> pagina(Page<T> p){return new Pagina<>(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages());}
    @PostMapping("/setores") public SetorResponse setor(@Valid @RequestBody SetorRequest r){return service.criarSetorDto(r);}
    @GetMapping("/setores") public Pagina<SetorResponse> setores(@RequestParam(required=false) String nome,Pageable p){var x=service.setoresDto(nome,p);return new Pagina<>(x.getContent(),x.getNumber(),x.getSize(),x.getTotalElements(),x.getTotalPages());}
    @GetMapping("/setores/{id}") public SetorResponse setor(@PathVariable Long id){return service.setorDto(id);}
    @PutMapping("/setores/{id}") public SetorResponse setor(@PathVariable Long id,@Valid @RequestBody SetorRequest r){return service.atualizarSetorDto(id,r);}
    @DeleteMapping("/setores/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void delSetor(@PathVariable Long id){service.excluirSetor(id);}
    @PostMapping("/categorias") public CategoriaResponse categoria(@Valid @RequestBody CategoriaRequest r){return service.criarCategoriaDto(r);}
    @GetMapping("/categorias") public Pagina<CategoriaResponse> categorias(@RequestParam(required=false) String nome,@RequestParam(required=false) Long setorId,Pageable p){var x=service.categoriasDto(nome,setorId,p);return new Pagina<>(x.getContent(),x.getNumber(),x.getSize(),x.getTotalElements(),x.getTotalPages());}
    @GetMapping("/setores/{id}/categorias") public Pagina<CategoriaResponse> categoriasDoSetor(@PathVariable Long id,Pageable p){return categorias(null,id,p);}
    @GetMapping("/categorias/{id}") public CategoriaResponse categoria(@PathVariable Long id){return service.categoriaDto(id);}
    @PutMapping("/categorias/{id}") public CategoriaResponse categoria(@PathVariable Long id,@Valid @RequestBody CategoriaRequest r){return service.atualizarCategoriaDto(id,r);}
    @DeleteMapping("/categorias/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void delCategoria(@PathVariable Long id){service.excluirCategoria(id);}
    @PostMapping("/usuarios") public UsuarioResponse usuario(@Valid @RequestBody UsuarioRequest r){return service.criarUsuarioDto(r);}
    @GetMapping("/usuarios") public Pagina<UsuarioResponse> usuarios(@RequestParam(required=false) String nome,@RequestParam(required=false) TipoUsuario tipo,@RequestParam(required=false) Long setorId,Pageable p){var x=service.usuariosDto(nome,tipo,setorId,p);return new Pagina<>(x.getContent(),x.getNumber(),x.getSize(),x.getTotalElements(),x.getTotalPages());}
    @GetMapping("/usuarios/{id}") public UsuarioResponse usuario(@PathVariable Long id){return service.usuarioDto(id);}
    @PutMapping("/usuarios/{id}") public UsuarioResponse usuario(@PathVariable Long id,@Valid @RequestBody UsuarioRequest r){return service.atualizarUsuarioDto(id,r);}
    @PatchMapping("/usuarios/{id}/desativar") public UsuarioResponse desativarTecnico(@PathVariable Long id){return service.desativarTecnicoDto(id);}
}
