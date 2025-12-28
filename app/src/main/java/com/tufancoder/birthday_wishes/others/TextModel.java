package com.tufancoder.birthday_wishes.others;

public class TextModel {
    private String type, bn_text, en_text;
    private int id;
    private boolean isFav;

    public TextModel(int id, String type, String bn_text, String en_text, int isFav) {
        this.id = id;
        this.type = type;
        this.bn_text = bn_text;
        this.en_text = en_text;
        this.isFav = isFav == 1;
    }

    public String getType() {
        return type;
    }

    public String getBn_text() {
        if (bn_text == null || bn_text == "") return "there is no data";
        else return bn_text;
    }

    public String getEn_text() {
        return en_text;
    }

    public int getId() {
        return id;
    }

    public boolean isFav() {
        return isFav;
    }
}
