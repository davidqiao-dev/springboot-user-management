package com.qiao.usermanagement.repository;

import com.qiao.usermanagement.dto.UserSearchRequest;
import com.qiao.usermanagement.entity.UserEntity;
import com.qiao.usermanagement.repository.specification.UserSpecification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class UserSpecificationTest {

    @Test
    @SuppressWarnings("unchecked")
    void shouldBuildSpecificationWithAllConditions() {

        UserSearchRequest request =
                new UserSearchRequest(
                        "david",
                        18,
                        29,
                        "david@example.com"
                );

        Specification<UserEntity> specification =
                UserSpecification.search(request);

        Root<UserEntity> root =
                mock(Root.class);

        CriteriaQuery<?> query =
                mock(CriteriaQuery.class);

        CriteriaBuilder cb =
                mock(CriteriaBuilder.class);

        Path<String> namePath =
                mock(Path.class);

        Path<String> emailPath =
                mock(Path.class);

        Path<String> mobilePath =
                mock(Path.class);

        Path<Integer> agePath =
                mock(Path.class);

        Predicate predicate =
                mock(Predicate.class);

        when(root.<String>get("name"))
                .thenReturn(namePath);

        when(root.<String>get("email"))
                .thenReturn(emailPath);

        when(root.<String>get("mobile"))
                .thenReturn(mobilePath);

        when(root.<Integer>get("age"))
                .thenReturn(agePath);

        when(cb.lower(any()))
                .thenReturn(
                        mock(
                                jakarta.persistence.criteria.Expression.class
                        )
                );

        when(cb.like(any(), anyString()))
                .thenReturn(predicate);

        when(cb.equal(any(), any()))
                .thenReturn(predicate);

        when(cb.greaterThanOrEqualTo(
                        any()
                        , any(Integer.class)
                )
        )
                .thenReturn(predicate)
        ;

        when(cb.lessThanOrEqualTo(
                        any(),
                        any(Integer.class)
                )
        )
                .thenReturn(predicate)
        ;

        when(
                cb.and(any(Predicate[].class))
        )
                .thenReturn(predicate)
        ;

        Predicate result =
                specification.toPredicate(
                        root,
                        query,
                        cb
                );

        assertThat(result)
                .isNotNull()
        ;

        verify(cb)
                .like(any(), contains("david"));

        verify(cb)
                .equal(
                        any()
                        , eq("david@example.com")
                );

        verify(cb)
                .greaterThanOrEqualTo(
                        any()
                        , eq(18)
                );

        verify(cb)
                .lessThanOrEqualTo(
                        any()
                        , eq(29)
                );
    }
}
