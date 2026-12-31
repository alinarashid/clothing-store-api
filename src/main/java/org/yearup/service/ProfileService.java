package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

// ProfileService: does the work for user profiles.
//
// What it does: create a profile at sign-up, view it, and update it.
// Good to know: checkout uses the address saved here.
@Service
public class ProfileService
{
    // Finds and saves profiles in the database
    private final ProfileRepository profileRepository;

    // Spring hands us the repository when the app starts
    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    // Create a profile when someone registers
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Get one user's profile, or null if there isn't one
    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    // Save the user's changes to their profile
    public Profile update(int userId, Profile profile)
    {
        // Use the logged-in user's ID, whatever ID was sent.
        // This way nobody can change someone else's profile.
        profile.setUserId(userId);

        return profileRepository.save(profile);
    }
}