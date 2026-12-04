package com.qiao.usermanagement.security;

import com.qiao.usermanagement.entity.AccountEntity;
import com.qiao.usermanagement.repository.AccountRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("accountUserDetailsService")
public class AccountUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    public AccountUserDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String username
    ) throws UsernameNotFoundException {


        AccountEntity account =
                accountRepository
                        .findByUsername(username)
                        .orElseThrow(
                                () -> new UsernameNotFoundException(
                                        "User not found: " + username
                                )
                        );


        GrantedAuthority authority = new SimpleGrantedAuthority(
                account.getRole().name()
        );

        return User.builder()
                .username(account.getUsername())
                .password(account.getPassword())
                .authorities(List.of(authority))
                .build();

    }

}
