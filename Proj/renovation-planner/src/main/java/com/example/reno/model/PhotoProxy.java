package com.example.reno.model;

// PROXY virtual: tine doar url-ul; Photo (costisitor) se creeaza abia la render(), o singura data
public class PhotoProxy extends Leaf {
    private final String url;
    private Photo realPhoto;

    public PhotoProxy(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public boolean isLoaded() {
        return realPhoto != null;
    }

    private Photo load() {
        if (realPhoto == null) {
            realPhoto = new Photo(url);
        }
        return realPhoto;
    }

    @Override
    public String render() {
        return load().render();
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "PhotoProxy";
    }
}
