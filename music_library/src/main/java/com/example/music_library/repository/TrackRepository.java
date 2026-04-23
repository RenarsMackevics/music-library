package com.example.music_library.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.music_library.entity.Track;

import java.util.List;

public interface TrackRepository extends JpaRepository<Track, Long> {
    List<Track> findByAlbumId(Long albumId);
}