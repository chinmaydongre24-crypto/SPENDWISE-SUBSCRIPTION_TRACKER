package com.spendwise.user.service;

import java.util.Currency;
import java.util.Locale;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.UUID;

import com.spendwise.user.dto.UpdateProfileRequest;
import com.spendwise.user.dto.UserProfileResponse;
import com.spendwise.user.entity.User;
import com.spendwise.user.exception.InvalidProfileException;
import com.spendwise.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    private final UserRepository userRepository;

    public UserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        return UserProfileResponse.from(findUser(userId));
    }

    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        String[] nameParts = request.fullName().trim().split("\\s+", 2);
        String currencyCode = request.defaultCurrency().toUpperCase(Locale.ROOT);

        try {
            Currency.getInstance(currencyCode);
            ZoneId.of(request.timezone());
        } catch (IllegalArgumentException | DateTimeException exception) {
            throw new InvalidProfileException("Choose a valid ISO currency code and timezone.");
        }

        user.setFirstName(nameParts[0]);
        user.setLastName(nameParts.length > 1 ? nameParts[1] : "");
        user.setDefaultCurrency(currencyCode);
        user.setTimezone(request.timezone());
        return UserProfileResponse.from(user);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists."));
    }
}
