package com.myproject.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.myproject.exception.PlaybackNotFoundException;
import com.myproject.exception.SongNotFoundException;
import com.myproject.exception.UserNotFoundException;
import com.myproject.model.Playback;
import com.myproject.model.Song;
import com.myproject.model.User;
import com.myproject.repository.PlaybackRepository;
import com.myproject.repository.SongRepository;
import com.myproject.repository.UserRepository;

@Service
public class PlaybackService {

    private final PlaybackRepository playbackRepo;
    private final SongRepository songRepo;
    private final UserRepository userRepo;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private final ConcurrentMap<Long, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();

    public PlaybackService(PlaybackRepository playbackRepo, SongRepository songRepo, UserRepository userRepo) {
        this.playbackRepo = playbackRepo;
        this.songRepo = songRepo;
        this.userRepo = userRepo;
    }

    // ▶️ PLAY a song
    public void play(Long userId, Long songId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        Song song = songRepo.findById(songId)
                .orElseThrow(() -> new SongNotFoundException("Song not found with ID: " + songId));

        Playback playback = playbackRepo.findByUser(user).orElse(new Playback());
        playback.setUser(user);
        playback.setSong(song);
        playback.setPositionSec(0);
        playback.setStatus("PLAYING");
        playback.setUpdatedAt(System.currentTimeMillis());
        playbackRepo.save(playback);

        startTicker(user.getId(), playback, song.getDurationSec());
    }

    // ⏸ PAUSE playback
    public void pause(Long userId) {
        Playback playback = getPlaybackForUser(userId);
        playback.setStatus("PAUSED");
        playback.setUpdatedAt(System.currentTimeMillis());
        playbackRepo.save(playback);
        stopTickerIfExists(userId);
    }

    // ▶️ RESUME playback
    public void resume(Long userId) {
        Playback playback = getPlaybackForUser(userId);
        if ("PAUSED".equals(playback.getStatus())) {
            playback.setStatus("PLAYING");
            playback.setUpdatedAt(System.currentTimeMillis());
            playbackRepo.save(playback);
            startTicker(userId, playback, playback.getSong().getDurationSec());
        }
    }

    // ⏹ STOP playback
    public void stop(Long userId) {
        Playback playback = getPlaybackForUser(userId);
        playback.setStatus("STOPPED");
        playback.setUpdatedAt(System.currentTimeMillis());
        playbackRepo.save(playback);
        stopTickerIfExists(userId);
    }

    // 🎧 Get current playback state
    public Playback getCurrent(Long userId) {
        return getPlaybackForUser(userId);
    }

    private Playback getPlaybackForUser(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        return playbackRepo.findByUser(user)
                .orElseThrow(() -> new PlaybackNotFoundException("No playback found for user ID: " + userId));
    }

    // --- Helper Methods ---
    private void startTicker(Long userId, Playback playback, int durationSec) {
        stopTickerIfExists(userId);
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> {
            try {
                Playback cur = playbackRepo.findById(playback.getId()).orElse(null);
                if (cur == null || !"PLAYING".equals(cur.getStatus())) return;

                cur.setPositionSec(cur.getPositionSec() + 1);
                cur.setUpdatedAt(System.currentTimeMillis());

                if (cur.getPositionSec() >= durationSec) {
                    cur.setStatus("STOPPED");
                    playbackRepo.save(cur);
                    stopTickerIfExists(userId);
                } else {
                    playbackRepo.save(cur);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 1, 1, TimeUnit.SECONDS);

        tasks.put(userId, future);
    }

    private void stopTickerIfExists(Long userId) {
        ScheduledFuture<?> f = tasks.remove(userId);
        if (f != null) f.cancel(false);
    }
}
