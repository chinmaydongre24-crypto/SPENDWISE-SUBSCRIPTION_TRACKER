package com.spendwise.user.repository;

import java.util.Optional;
import java.util.UUID;

import com.spendwise.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            select u.id as id, u.email as email, u.passwordHash as passwordHash, u.status as status
            from User u
            where lower(u.email) = lower(:email)
            """)
    Optional<UserCredentials> findCredentialsByEmail(@Param("email") String email);

    interface UserCredentials {
        UUID getId();

        String getEmail();

        String getPasswordHash();

        com.spendwise.common.enums.UserStatus getStatus();
    }
}
