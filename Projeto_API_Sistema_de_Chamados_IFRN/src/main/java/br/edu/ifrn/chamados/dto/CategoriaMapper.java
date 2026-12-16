package br.edu.ifrn.chamados.dto;
import br.edu.ifrn.chamados.model.Categoria;
import br.edu.ifrn.chamados.dto.Dtos.CategoriaResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;
@Mapper(componentModel = "spring")
public interface CategoriaMapper {
    @Mapping(target="setorNome", source="setor.nome") CategoriaResponse toResponse(Categoria e);
    List<CategoriaResponse> toResponseList(List<Categoria> e);
}
