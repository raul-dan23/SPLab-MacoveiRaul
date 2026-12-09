package com.example.reno.model;

// baza frunzelor: nu pot avea copii, deci add/remove/get arunca exceptie
public abstract class Leaf extends Element {

    @Override
    public void add(Element element) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " is a leaf and cannot have children");
    }

    @Override
    public void remove(Element element) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " is a leaf and cannot have children");
    }

    @Override
    public Element get(int index) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " is a leaf and cannot have children");
    }

    // fiecare frunza se poate randa ca text
    public abstract String render();
}
