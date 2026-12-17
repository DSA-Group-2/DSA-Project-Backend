package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Media;
import java.util.List;

public interface MediaManager {
    List<Media> findAllVideos();
}