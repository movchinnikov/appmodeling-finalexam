package com.example.identity.service;

import com.example.identity.domain.entity.User;
import com.example.identity.domain.uow.IdentityUnitOfWork;
import io.vavr.control.Either;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final IdentityUnitOfWork uow;

    public Either<String, User> createUser(User user) {
        log.info("Creating new user: {}", user.getUsername());
        return Try.of(() -> uow.userRepository().save(user))
                .toEither()
                .mapLeft(Throwable::getMessage);
    }

    public Either<String, List<User>> getAllUsers() {
        log.info("Fetching all users");
        return Try.of(() -> uow.userRepository().findAll())
                .toEither()
                .mapLeft(Throwable::getMessage);
    }

    public Either<String, User> getUserById(java.util.UUID id) {
        log.info("Fetching user with id: {}", id);
        return Try.of(() -> uow.userRepository().findById(id).orElseThrow(() -> new RuntimeException("User not found")))
                .toEither()
                .mapLeft(Throwable::getMessage);
    }
}
