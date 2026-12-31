package org.yearup.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

// ProfileController: takes every request that starts with /profile.
//
// What it does: view and update the logged-in user's details.
// Who can use it: anyone who is logged in. The URL has no user number in it,
//                 so nobody can ask for someone else's profile.
// The path:     Request -> ProfileController -> ProfileService -> Repository -> MySQL
@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    // The services this controller asks for help
    private final ProfileService profileService;
    private final UserService userService;

    // Spring hands us both services when the app starts
    public ProfileController(ProfileService profileService, UserService userService)
    {
        this.profileService = profileService;
        this.userService = userService;
    }

    // GET /profile
    // View the logged-in user's profile
    @GetMapping("")
    public Profile getProfile(Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        return profileService.getByUserId(user.getId());
    }

    // PUT /profile
    // Save changes to the logged-in user's profile. The body has the new details.
    @PutMapping("")
    public Profile updateProfile(@RequestBody Profile profile, Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        return profileService.update(user.getId(), profile);
    }
}