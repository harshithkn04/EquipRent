package com.equiprent.user;

import com.equiprent.auth.ChallengeService;
import com.equiprent.auth.dto.PasswordChangeRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users")
public class ProfileController {
    private final ProfileService profiles;
    private final AvatarStorage avatars;
    private final ChallengeService challenges;
    public ProfileController(ProfileService profiles,AvatarStorage avatars,ChallengeService challenges) {
        this.profiles=profiles; this.avatars=avatars; this.challenges=challenges;
    }
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.me(id(jwt)));
    }
    @PatchMapping(value="/me",consumes="application/json")
    public ResponseEntity<ProfileResponse> update(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.update(id(jwt),request));
    }
    @PostMapping(value="/me/avatar",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponse> avatar(@AuthenticationPrincipal Jwt jwt,@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.avatar(id(jwt),avatars.save(file)));
    }
    @GetMapping("/{id}/public-profile")
    public PublicProfileResponse publicProfile(@PathVariable long id) { return profiles.publicProfile(id); }
    @GetMapping("/avatars/{name}")
    public ResponseEntity<Resource> avatar(@PathVariable String name) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).header("X-Content-Type-Options","nosniff").body(avatars.read(name));
    }
    @PatchMapping(value="/me/password",consumes="application/json")
    public ResponseEntity<Void> password(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody PasswordChangeRequest request) {
        challenges.changePassword(id(jwt),request.currentPassword(),request.newPassword());
        return ResponseEntity.noContent().build();
    }
    private static long id(Jwt jwt) { return Long.parseLong(jwt.getSubject()); }
}
