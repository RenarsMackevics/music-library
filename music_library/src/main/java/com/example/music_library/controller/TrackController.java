package com.example.music_library.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.music_library.entity.Track;
import com.example.music_library.repository.TrackRepository;


@RestController
@RequestMapping("/tracks")
@CrossOrigin(origins = "*")
public class TrackController {
	
	 private final TrackRepository trackRepo;

	    public TrackController(TrackRepository trackRepo) {
	        this.trackRepo = trackRepo;
	    }

	    @GetMapping
	    public List<Track> getAll() {
	        return trackRepo.findAll();
	    }

	    @PostMapping
	    public Track create(@RequestBody Track track) {
	        return trackRepo.save(track);
	    }

	    @DeleteMapping("/{id}")
	    public void delete(@PathVariable Long id) {
	        trackRepo.deleteById(id);
	    }

}
