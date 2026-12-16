package br.edu.ifrn.chamados.dto;
import br.edu.ifrn.chamados.model.Setor;
import org.mapstruct.Mapper;
import java.util.List;
@Mapper(componentModel = "spring")
public interface SetorMapper { Dtos.SetorResponse toResponse(Setor e); List<Dtos.SetorResponse> toResponseList(List<Setor> e); }
