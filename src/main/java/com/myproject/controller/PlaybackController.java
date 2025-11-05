package com.myproject.controller;

import com.myproject.model.Playback;
import com.myproject.service.PlaybackService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playback")
public class PlaybackController {

    private final PlaybackService playbackService;

    public PlaybackController(PlaybackService playbackService) {
        this.playbackService = playbackService;
    }

    // ▶️ Play a song
    @PostMapping("/play/{songId}")
    public ResponseEntity<String> play(@RequestParam Long userId, @PathVariable Long songId) {
        playbackService.play(userId, songId);
        return ResponseEntity.ok("Song started playing");
    }

    // ⏸ Pause playback
    @PostMapping("/pause")
    public ResponseEntity<String> pause(@RequestParam Long userId) {
        playbackService.pause(userId);
        return ResponseEntity.ok("Playback paused");
    }

    // ▶️ Resume playback
    @PostMapping("/resume")
    public ResponseEntity<String> resume(@RequestParam Long userId) {
        playbackService.resume(userId);
        return ResponseEntity.ok("Playback resumed");
    }

    // ⏹ Stop playback
    @PostMapping("/stop")
    public ResponseEntity<String> stop(@RequestParam Long userId) {
        playbackService.stop(userId);
        return ResponseEntity.ok("Playback stopped");
    }

    // 🎧 Get current playback info
    @GetMapping("/current")
    public ResponseEntity<Playback> current(@RequestParam Long userId) {
        return ResponseEntity.ok(playbackService.getCurrent(userId));
    }
}

