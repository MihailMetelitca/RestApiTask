package mapper;

import dto.UserRequestDTO;
import dto.UserResponseDTO;
import entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orders", ignore = true)
    User toEntity(UserRequestDTO userRequest);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orders", ignore = true)
    void updateEntity(UserRequestDTO request, @MappingTarget User user);

    @Mapping(source = "orders", target = "orders")
    UserResponseDTO toResponseDTO(User user);

}
