package com.example.bank_rest.service;

import com.example.bank_rest.dto.CardDTO;
import com.example.bank_rest.dto.UserBehaviorProfile;
import com.example.bank_rest.entity.Card;
import com.example.bank_rest.entity.UserBehaviorProfileEntity;
import com.example.bank_rest.repository.UserBehaviorProfileRepository;
import com.example.bank_rest.repository.redis.UserBehaviorProfileRedisRepository;
import com.example.bank_rest.util.converter.DTOConverterFactory;
import com.example.bank_rest.util.converter.EntityConverter;
import com.example.bank_rest.util.converter.UserBehaviorProfileConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBehaviorProfileService {


    private final UserBehaviorProfileRepository profileRepository;
    private final UserBehaviorProfileRedisRepository redisRepository;
    private final DTOConverterFactory converterFactory;
    private final CardService cardService;

    public UserBehaviorProfile getProfile(Long cardId)
    {
        EntityConverter<UserBehaviorProfileEntity, UserBehaviorProfile> converter = converterFactory
                .getConverter(UserBehaviorProfileEntity.class, UserBehaviorProfile.class);

        Optional<UserBehaviorProfile> cachedProfile = redisRepository.findByCardId(cardId);
        if (cachedProfile.isPresent()) {
            log.debug("Retrieved profile from Redis cache for card: {}", cardId);
            return cachedProfile.get();
        }

        Optional<UserBehaviorProfileEntity> dbProfile = profileRepository.findByCardId(cardId);
        if (dbProfile.isPresent()) {
            UserBehaviorProfile dto = converter.toDto(dbProfile.get());
            redisRepository.add(dto);
            log.debug("Retrieved profile from database and cached in Redis for card: {}", cardId);
            return dto;
        }

        log.debug("Creating new profile for card: {}", cardId);
        return createDefaultProfile(cardId);
    }

    public void saveProfile(UserBehaviorProfile profile) {
        redisRepository.add(profile);
        log.info("Profile saved to cache for card: {}", profile.getCardId());
    }

    private UserBehaviorProfile createDefaultProfile(Long cardId) {
        EntityConverter<Card, CardDTO> card_converter = converterFactory.getConverter(Card.class, CardDTO.class);
        EntityConverter<UserBehaviorProfileEntity, UserBehaviorProfile> profile_converter = converterFactory
                .getConverter(UserBehaviorProfileEntity.class, UserBehaviorProfile.class);

        UserBehaviorProfile profile = new UserBehaviorProfile(cardId);
        redisRepository.add(profile);

        UserBehaviorProfileEntity entity = profile_converter.toEntity(profile);
        entity.setCard(card_converter.toEntity(cardService.getCard(cardId)));
        profileRepository.save(entity);

        return profile;
    }
}
