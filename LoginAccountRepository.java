package com.pmpml.pmpml_smartpass;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoginAccountRepository
        extends JpaRepository<LoginAccount, Long> {

    Optional<LoginAccount> findByEmailIgnoreCase(String email);

    Optional<LoginAccount> findByMobile(String mobile);
}
