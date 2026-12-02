package com.onlinestore.auth.event;

import com.onlinestore.auth.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthEventPublisher {

    private static final String USER_REGISTERED_TOPIC = "user-registered";

    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    public void publishUserRegistered(UserEntity user) {
        UserRegisteredEvent event = new UserRegisteredEvent(
                user.getId(),
                user.getEmail(),
                user.getProvider(),
                user.getCreatedAt());
        kafkaTemplate.send(USER_REGISTERED_TOPIC, String.valueOf(user.getId()), event);
    }
}
