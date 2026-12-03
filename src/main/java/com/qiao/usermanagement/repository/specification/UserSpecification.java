package com.qiao.usermanagement.repository.specification;

import com.qiao.usermanagement.dto.UserSearchRequest;
import com.qiao.usermanagement.entity.UserEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class UserSpecification {

    private UserSpecification() {
    }

    public static Specification<UserEntity> search(
            UserSearchRequest request
    ) {
        return (root
                , query
                , cb
        ) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (request.name() != null
                    && !request.name().isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(
                                        root.get("name")
                                ),
                                "%" + request.name()
                                        .toLowerCase()
                                        + "%"
                        )
                );
            }

            if (request.email() != null
                    && !request.email().isBlank()) {
                predicates.add(
                        cb.equal(root.get("email"), request.email())
                );
            }

            if (request.minAge() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("age")
                                , request.minAge()
                        )
                );
            }

            if (request.maxAge() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("age")
                                , request.maxAge()
                        )
                );
            }

            return cb.and(
                    predicates.toArray(
                            Predicate[]::new
                    )
            );
        };
    }
}
