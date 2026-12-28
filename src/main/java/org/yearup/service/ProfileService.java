package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Get one user's profile
    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    // Save the user's changes to their profile
    public Profile update(int userId, Profile profile)
    {
        // Make sure it saves to the logged-in user's row
        profile.setUserId(userId);
        return profileRepository.save(profile);
    }
}
