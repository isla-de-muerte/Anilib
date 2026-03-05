package com.example.anilib.data.model;

import java.util.List;

public class AnimeFull extends AnimeShort {
    public String status;       // released/ongoing/anons
    public String url;          // относительный путь /animes/...
    public String description;  // часто RU
    public List<Genre> genres;

    public static class Genre {
        public String name;
        public String russian;
    }
}
