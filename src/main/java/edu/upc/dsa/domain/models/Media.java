package edu.upc.dsa.domain.models;

public class Media {

    private String video;
    private String description;

    public Media() {
    }

    public Media(String video, String description) {
        this.video = video;
        this.description = description;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

