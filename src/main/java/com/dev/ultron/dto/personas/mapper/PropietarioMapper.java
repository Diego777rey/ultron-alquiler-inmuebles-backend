package com.dev.ultron.dto.personas.mapper;

import com.dev.ultron.domain.personas.Persona;
import com.dev.ultron.domain.personas.Propietario;
import com.dev.ultron.dto.personas.input.PropietarioInput;
import com.dev.ultron.dto.personas.output.PropietarioOutput;
import com.dev.ultron.generic.mapper.BaseMapper;
import com.dev.ultron.generic.mapper.MapStructConfig;
import com.dev.ultron.generic.mapper.MappingHelper;
import com.dev.ultron.generic.mapper.UpdatableMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapStructConfig.class, uses = PersonaMapper.class)
public interface PropietarioMapper extends BaseMapper<Propietario, PropietarioInput, PropietarioOutput>,
        UpdatableMapper<Propietario, PropietarioInput> {

    @Mapping(target = "id_propietario", ignore = true)
    @Mapping(target = "persona", source = "persona")
    @Mapping(target = "ruc", source = "input.ruc", qualifiedByName = MappingHelper.TO_UPPER_CASE)
    @Mapping(target = "tipoPropietario", source = "input.tipoPropietario", qualifiedByName = MappingHelper.TO_UPPER_CASE)
    @Mapping(target = "observaciones", source = "input.observaciones", qualifiedByName = MappingHelper.TO_UPPER_CASE)
    @Mapping(target = "estado", source = "input.estado", qualifiedByName = MappingHelper.DEFAULT_BOOLEAN_TRUE)
    Propietario toEntity(PropietarioInput input, Persona persona);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = org.mapstruct.NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id_propietario", ignore = true)
    @Mapping(target = "persona", ignore = true)
    @Mapping(target = "ruc", source = "ruc", qualifiedByName = MappingHelper.TO_UPPER_CASE)
    @Mapping(target = "tipoPropietario", source = "tipoPropietario", qualifiedByName = MappingHelper.TO_UPPER_CASE)
    @Mapping(target = "observaciones", source = "observaciones", qualifiedByName = MappingHelper.TO_UPPER_CASE)
    void updateEntity(@MappingTarget Propietario propietario, PropietarioInput input);

    @Override
    @Mapping(target = "usuario", ignore = true)
    PropietarioOutput toOutput(Propietario propietario);
}
