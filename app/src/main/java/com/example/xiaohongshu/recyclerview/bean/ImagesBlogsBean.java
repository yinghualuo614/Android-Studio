package com.example.xiaohongshu.recyclerview.bean;

public class ImagesBlogsBean {
    private Long id;
    private Long blogId;
    private String imageUrl;
    private Long createdAt;
    public ImagesBlogsBean(Long id, Long blogId, String imageUrl, Long createdAt) {
        this.id = id;
        this.blogId = blogId;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }
    public ImagesBlogsBean( Long blogId, String imageUrl, Long createdAt) {
        this.blogId = blogId;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBlogId() {
        return blogId;
    }

    public void setBlogId(Long blogId) {
        this.blogId = blogId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }
}
