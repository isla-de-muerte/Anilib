package com.example.sonomi.data.model;

public class AnimeShort {
    public int id;
    public String name;     // romaji
    public String russian;  // RU
    public String kind;     // tv/ova/movie...
    public Integer episodes;
    public String score;    // строка
    public Image image;

    public static class Image {
        public String original;
        public String preview;
        public String x96;
        public String x48;
    }
}
