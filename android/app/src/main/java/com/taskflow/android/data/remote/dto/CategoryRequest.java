package com.taskflow.android.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class CategoryRequest {
    @SerializedName("name")
    private String name;

    @SerializedName("color")
    private String color;

    @SerializedName("icon")
    private String icon;

    public CategoryRequest() {}

    public CategoryRequest(String name, String color, String icon) {
        this.name = name;
        this.color = color;
        this.icon = icon;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
