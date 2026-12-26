package com.taskflow.android.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class UpdateUserRequest {
    @SerializedName("name")
    private String name;

    @SerializedName("profilePictureUrl")
    private String profilePictureUrl;

    public UpdateUserRequest() {}

    public UpdateUserRequest(String name, String profilePictureUrl) {
        this.name = name;
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String url) { this.profilePictureUrl = url; }
}
