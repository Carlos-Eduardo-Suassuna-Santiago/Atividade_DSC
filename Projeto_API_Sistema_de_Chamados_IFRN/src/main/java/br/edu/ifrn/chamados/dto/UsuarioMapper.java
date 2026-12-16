package br.edu.ifrn.chamados.dto;
import br.edu.ifrn.chamados.model.Usuario;
import br.edu.ifrn.chamados.dto.Dtos.UsuarioResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;
@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    @Mapping(target="setorId", source="setor.id") UsuarioResponse toResponse(Usuario e);
    List<UsuarioResponse> toResponseList(List<Usuario> e);
}
