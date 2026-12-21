package com.equiprent.user;

import com.equiprent.common.exception.BadRequestException;
import com.equiprent.common.exception.ResourceConflictException;
import com.equiprent.common.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.Clock;
import java.util.Objects;

@Service
public class ProfileService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    public ProfileService(UserRepository users,UserProfileRepository profiles,JdbcTemplate jdbc,Clock clock) {
        this.users=users; this.profiles=profiles; this.jdbc=jdbc; this.clock=clock;
    }
    @Transactional(readOnly=true)
    public ProfileResponse me(long id) {
        User u=users.findById(id).orElseThrow(ProfileService::missing);
        return response(u,profiles.findByUser_Id(id).orElse(null));
    }
    @Transactional(readOnly=true)
    public PublicProfileResponse publicProfile(long id) {
        User u=users.findById(id).filter(x->x.getAccountStatus()==AccountStatus.ACTIVE).orElseThrow(ProfileService::missing);
        UserProfile p=profiles.findByUser_Id(id).orElse(null);
        return new PublicProfileResponse(u.getId(),u.getName(),p==null?null:p.getProfileImageUrl(),
                p==null?null:p.getBio(),p==null?null:p.getCity(),p==null?null:p.getLocality(),
                u.isEmailVerified(),u.isPhoneVerified(),u.getCreatedAt());
    }
    @Transactional
    public ProfileResponse update(long id,ProfileUpdateRequest request) {
        User u=users.lockById(id).orElseThrow(ProfileService::missing);
        UserProfile p=profiles.findByUser_Id(id).orElseGet(()->new UserProfile(u,null,null,null,null));
        if (request.name()!=null) {
            if (request.name().isBlank()) throw new BadRequestException("Name cannot be blank.");
            u.updateName(request.name().strip());
        }
        if (request.phone()!=null) {
            String phone=clean(request.phone());
            if (!Objects.equals(phone,u.getPhone())) {
                if (phone!=null && users.existsByPhone(phone))
                    throw new ResourceConflictException("An account with these contact details already exists.");
                u.updatePhone(phone);
                jdbc.update("UPDATE verification_tokens SET consumed_at=? WHERE user_id=? AND purpose='PHONE_VERIFY' AND consumed_at IS NULL",
                        LocalDateTime.ofInstant(clock.instant(),ZoneOffset.UTC),id);
            }
        }
        p.updateDetails(request.bio()==null?p.getBio():clean(request.bio()),
                request.city()==null?p.getCity():clean(request.city()),
                request.locality()==null?p.getLocality():clean(request.locality()));
        try { users.saveAndFlush(u); profiles.saveAndFlush(p); }
        catch (DataIntegrityViolationException ex) {
            throw new ResourceConflictException("An account with these contact details already exists.");
        }
        return response(u,p);
    }
    @Transactional
    public ProfileResponse avatar(long id,String url) {
        User u=users.lockById(id).orElseThrow(ProfileService::missing);
        UserProfile p=profiles.findByUser_Id(id).orElseGet(()->new UserProfile(u,null,null,null,null));
        p.updateImage(url);
        profiles.saveAndFlush(p);
        return response(u,p);
    }
    private static String clean(String value) { return value.isBlank()?null:value.strip(); }
    private static ResourceNotFoundException missing() { return new ResourceNotFoundException("User profile not found."); }
    private static ProfileResponse response(User u,UserProfile p) {
        return new ProfileResponse(u.getId(),u.getName(),u.getEmail(),u.getPhone(),u.getRole(),u.getAccountStatus(),
                u.isEmailVerified(),u.isPhoneVerified(),p==null?null:p.getProfileImageUrl(),p==null?null:p.getBio(),
                p==null?null:p.getCity(),p==null?null:p.getLocality(),u.getCreatedAt());
    }
}
