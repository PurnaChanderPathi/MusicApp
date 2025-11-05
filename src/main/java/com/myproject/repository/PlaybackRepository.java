package com.myproject.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.myproject.model.Playback;
import com.myproject.model.User;

public interface PlaybackRepository extends JpaRepository<Playback, Long> {
    Optional<Playback> findByUser(User user);
}