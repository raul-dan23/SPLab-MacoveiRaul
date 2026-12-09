package com.example.reno.model;

import java.util.concurrent.TimeUnit;

public class Photo extends Leaf {
    private final String url;

    public Photo(String url) {
        this.url = url;
        // simuleaza incarcarea costisitoare a unei imagini
        try {
            TimeUnit.MILLISECONDS.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String getUrl() {
        return url;
    }

    @Override
    public String render() {
        return "[photo] " + url;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "Photo";
    }
}
