package com.vpapro.library_api.user;

import com.vpapro.library_api.user.dto.requests.CreateUserRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserMapperTests {

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private UserMapper mapper;

    private CreateUserRequestDTO dto;

    @BeforeEach
    void setUp() {
        dto = new CreateUserRequestDTO("firstName", "lastName", "test@test.com", "password");
    }

    @Test
    void mapFromCreateUserRequestDTOToUserEntity_whenUserIsCreated_setsUserRole() {
        UserEntity user = mapper.mapFromCreateUserRequestDTOToUserEntity(dto);

        assertThat(user.getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    void mapFromCreateUserRequestDTOToUserEntity_whenUserIsCreated_savesHashedPassword() {
        when(encoder.encode("password")).thenReturn("hash");

        UserEntity user = mapper.mapFromCreateUserRequestDTOToUserEntity(dto);

        assertThat(user.getPasswordHash()).isEqualTo("hash");
    }
}
