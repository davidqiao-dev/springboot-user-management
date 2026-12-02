package com.qiao.usermanagement.repository;

import com.qiao.usermanagement.entity.UserEntity;
import jakarta.persistence.Column;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
public class UserRepositoryIntegrationTest {
    @Autowired
    private UserRepository repository;

    private UserEntity createdUser;

    @AfterEach
    public void tearDown() {

        if (createdUser != null) {

            repository.delete(createdUser);

        }
    }


    @Test
    void shouldPersistAndLoadUser() {
        UserEntity user = new UserEntity();

        user.setName("David");
        user.setEmail("david@example.com");
        user.setAge(45);

        createdUser = repository.save(user);

        Long id = createdUser.getId();

        UserEntity loadedUser = repository.findById(id).orElseThrow();

        assertThat(loadedUser.getId()).isEqualTo(id);

        assertThat(loadedUser.getName()).isEqualTo(user.getName());

        assertThat(loadedUser.getEmail()).isEqualTo(user.getEmail());

        assertThat(loadedUser.getAge()).isEqualTo(user.getAge());
    }

    @Test
    void shouldGenerateIdAutomatically() {
        UserEntity user = new UserEntity();

        user.setName("Tom");
        user.setEmail("tom@example.com");
        user.setAge(30);

        createdUser = repository.save(user);
        assertThat(createdUser.getId()).isNotNull();
    }

    @Test
    void shouldRejectDuplicateEmail() {
        UserEntity user1 = new UserEntity();
        user1.setName("David");
        user1.setEmail("duplicate@example.com");
        user1.setAge(45);
        UserEntity user2 = new UserEntity();
        user2.setName("Tom");
        user2.setEmail("duplicate@example.com");
        user2.setAge(30);

        createdUser = repository.save(user1);

        assertThrows(Exception.class, () -> repository.save(user2));
    }

    @Test
    void shouldVerifyNameColumnLength() {
        UserEntity user = new UserEntity();
        user.setName("A".repeat(100));
        user.setEmail("length@example.com");
        user.setAge(20);
        createdUser = repository.save(user);
        assertThat(createdUser).isNotNull();

    }

    @Test
    void shouldVerifyEntityMapping() throws NoSuchFieldException {

        Field emailField = UserEntity.class.getDeclaredField("email");

        Column column = emailField.getAnnotation(Column.class);

        assertThat(column.unique()).isTrue();
        assertThat(column.nullable()).isFalse();
    }

    @Test
    void shouldPopulateAuditFields() {
        UserEntity entity = new UserEntity();
        entity.setName("David");
        entity.setEmail("david" + System.nanoTime() + "@example.com");
        entity.setAge(45);

        createdUser = repository.save(entity);

        assertThat(createdUser.getCreatedAt()).isNotNull();
        assertThat(createdUser.getUpdatedAt()).isNotNull();
    }
}
