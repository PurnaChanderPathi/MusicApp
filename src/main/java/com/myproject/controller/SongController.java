package com.myproject.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.myproject.exception.SongNotFoundException;
import com.myproject.model.Song;
import com.myproject.service.SongService;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @PostMapping("/add")
    public ResponseEntity<Song> addSong(@RequestBody Song song) {
        Song saved = songService.addSong(song);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Song>> searchSongs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String artist,
            @RequestParam(required = false) String genre) {

        List<Song> songs = songService.searchSongs(title, artist, genre);
        if (songs.isEmpty()) {
            throw new SongNotFoundException("No songs found matching the search criteria");
        }
        return ResponseEntity.ok(songs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Song> getSongById(@PathVariable Long id) {
        Song song = songService.getSongById(id)
                .orElseThrow(() -> new SongNotFoundException("Song not found with ID: " + id));
        return ResponseEntity.ok(song);
    }
}
