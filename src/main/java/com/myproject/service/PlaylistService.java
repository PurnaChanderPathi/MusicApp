package com.myproject.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.myproject.exception.PlaylistNotFoundException;
import com.myproject.exception.SongNotFoundException;
import com.myproject.exception.UserNotFoundException;
import com.myproject.model.Playlist;
import com.myproject.model.Song;
import com.myproject.model.User;
import com.myproject.repository.PlaylistRepository;
import com.myproject.repository.SongRepository;
import com.myproject.repository.UserRepository;

@Service
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;

    public PlaylistService(PlaylistRepository playlistRepository,
                           UserRepository userRepository,
                           SongRepository songRepository) {
        this.playlistRepository = playlistRepository;
        this.userRepository = userRepository;
        this.songRepository = songRepository;
    }

    // ✅ Create a new playlist for a user
    public Playlist createPlaylist(Long userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setOwner(user);

        return playlistRepository.save(playlist);
    }

    // ✅ Add song to playlist
    public Playlist addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found with ID: " + playlistId));

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new SongNotFoundException("Song not found with ID: " + songId));

        playlist.getSongs().add(song);
        return playlistRepository.save(playlist);
    }

    // ✅ Remove song from playlist
    public Playlist removeSongFromPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found with ID: " + playlistId));

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new SongNotFoundException("Song not found with ID: " + songId));

        playlist.getSongs().remove(song);
        return playlistRepository.save(playlist);
    }

    // ✅ Get all playlists for a specific owner
    public List<Playlist> getPlaylistsByOwnerId(Long ownerId) {
        if (!userRepository.existsById(ownerId)) {
            throw new UserNotFoundException("User not found with ID: " + ownerId);
        }

        return playlistRepository.findByOwnerId(ownerId);
    }
}
