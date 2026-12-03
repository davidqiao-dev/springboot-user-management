package com.qiao.usermanagement.repository;

import com.qiao.usermanagement.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository
        extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByUsername(String username);

}
