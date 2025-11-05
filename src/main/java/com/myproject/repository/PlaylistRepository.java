package com.myproject.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.myproject.model.Playlist;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    List<Playlist> findByOwnerId(Long ownerId);
}
