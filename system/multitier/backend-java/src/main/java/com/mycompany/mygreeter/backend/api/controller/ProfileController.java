package com.mycompany.mygreeter.backend.api.controller;

import com.mycompany.mygreeter.backend.core.dtos.CurrentUser;
import com.mycompany.mygreeter.backend.core.dtos.UpdateProfileRequest;
import com.mycompany.mygreeter.backend.core.dtos.ViewProfileResponse;
import com.mycompany.mygreeter.backend.core.services.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ViewProfileResponse> viewProfile() {
        return ResponseEntity.ok(profileService.getProfile(CurrentUser.PUBLIC));
    }

    @PutMapping
    public ResponseEntity<ViewProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(request, CurrentUser.PUBLIC));
    }
}
