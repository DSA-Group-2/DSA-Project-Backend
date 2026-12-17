package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Media;

import java.util.ArrayList;
import java.util.List;

public class MediaManagerImpl implements MediaManager {

    private static MediaManagerImpl instance;
    private List<Media> videos;

    private MediaManagerImpl() {
        this.videos = new ArrayList<>();
        this.videos.add(new Media("https://youtu.be/aqz-KE-bpKQ", "Video de prueba examen 1"));
        this.videos.add(new Media("https://youtu.be/jNQXAC9IVRw", "Video de prueba examen 2"));
    }

    public static MediaManagerImpl getInstance() {
        if (instance == null) instance = new MediaManagerImpl();
        return instance;
    }

    @Override
    public List<Media> findAllVideos() {
        return this.videos;
    }
}
