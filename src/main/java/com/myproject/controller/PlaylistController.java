package com.myproject.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.myproject.model.Playlist;
import com.myproject.service.PlaylistService;

import java.util.List;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    // 1️⃣ Create playlist
    @PostMapping
    public ResponseEntity<Playlist> createPlaylist(@RequestParam Long userId,
                                                   @RequestParam String name) {
        Playlist playlist = playlistService.createPlaylist(userId, name);
        return ResponseEntity.ok(playlist);
    }

    // 2️⃣ Add song to playlist
    @PostMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<Playlist> addSong(@PathVariable Long playlistId,
                                            @PathVariable Long songId) {
        Playlist updated = playlistService.addSongToPlaylist(playlistId, songId);
        return ResponseEntity.ok(updated);
    }

    // 3️⃣ Remove song from playlist
    @DeleteMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<Playlist> removeSong(@PathVariable Long playlistId,
                                               @PathVariable Long songId) {
        Playlist updated = playlistService.removeSongFromPlaylist(playlistId, songId);
        return ResponseEntity.ok(updated);
    }

    // 4️⃣ Get all playlists for a user
    @GetMapping("/users/{ownerId}")
    public ResponseEntity<List<Playlist>> getOwnersPlaylists(@PathVariable Long ownerId) {
        List<Playlist> playlists = playlistService.getPlaylistsByOwnerId(ownerId);
        return ResponseEntity.ok(playlists);
    }
}

