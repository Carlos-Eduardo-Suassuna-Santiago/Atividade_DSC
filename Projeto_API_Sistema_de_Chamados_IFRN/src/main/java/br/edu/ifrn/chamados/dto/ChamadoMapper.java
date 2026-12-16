package br.edu.ifrn.chamados.dto;
import br.edu.ifrn.chamados.model.Chamado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import java.util.List;
@Mapper(componentModel = "spring", uses = InteracaoMapper.class)
public interface ChamadoMapper {
    @Mapping(target="categoriaNome", source="categoria.nome")
    @Mapping(target="setorNome", source="categoria.setor.nome")
    @Mapping(target="solicitanteNome", source="solicitante.nome")
    @Mapping(target="tecnicoNome", source="tecnico.nome")
    @Mapping(target="solicitanteId", source="solicitante.id") @Mapping(target="categoriaId", source="categoria.id")
    @Mapping(target="setorId", source="categoria.setor.id") @Mapping(target="tecnicoId", source="tecnico.id")
    Dtos.ChamadoResponse toResponse(Chamado e);
    List<Dtos.ChamadoResponse> toResponseList(List<Chamado> e);
    @Mapping(target="id", ignore=true) @Mapping(target="status", ignore=true)
    @Mapping(target="dataAbertura", ignore=true) @Mapping(target="dataFechamento", ignore=true)
    @Mapping(target="solucao", ignore=true) @Mapping(target="solicitante", ignore=true)
    @Mapping(target="categoria", ignore=true) @Mapping(target="tecnico", ignore=true)
    @Mapping(target="interacoes", ignore=true) Chamado toEntity(Dtos.ChamadoRequest r);
    @Mapping(target="id", ignore=true) @Mapping(target="status", ignore=true)
    @Mapping(target="dataAbertura", ignore=true) @Mapping(target="dataFechamento", ignore=true)
    @Mapping(target="solucao", ignore=true) @Mapping(target="solicitante", ignore=true)
    @Mapping(target="categoria", ignore=true) @Mapping(target="tecnico", ignore=true)
    @Mapping(target="interacoes", ignore=true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(Dtos.ChamadoUpdateRequest r, @MappingTarget Chamado e);
}
