package com.myproject.service;

import com.myproject.model.Song;
import com.myproject.repository.SongRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class SongService {

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    // ✅ Admin adds a new song
    public Song addSong(Song song) {
        return songRepository.save(song);
    }

    // ✅ Get all songs or search by filters
    public List<Song> searchSongs(String title, String artist, String genre) {
        if (title != null && !title.isEmpty()) {
            return songRepository.findByTitleContainingIgnoreCase(title);
        } else if (artist != null && !artist.isEmpty()) {
            return songRepository.findByArtistContainingIgnoreCase(artist);
        } else if (genre != null && !genre.isEmpty()) {
            return songRepository.findByGenreContainingIgnoreCase(genre);
        }
        return songRepository.findAll();
    }

    // ✅ Get song by ID
    public Optional<Song> getSongById(Long id) {
        return songRepository.findById(id);
    }
}

