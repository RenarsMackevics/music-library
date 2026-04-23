package com.example.music_library.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.music_library.entity.Album;

public interface AlbumRepository extends JpaRepository<Album, Long> {}