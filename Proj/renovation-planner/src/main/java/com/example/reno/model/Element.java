package com.example.reno.model;

// COMPOSITE: componenta comuna pentru noduri (Section) si frunze (items)
public abstract class Element {
    // id-ul din baza de date; null pentru elementele create doar in memorie
    private Long id;
    // sectiunea care contine elementul; null cat timp nu e adaugat nicaieri
    private Section parent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Section getParent() {
        return parent;
    }

    // package-private: doar Section (din acelasi pachet) schimba parintele
    void setParent(Section parent) {
        this.parent = parent;
    }

    public abstract void add(Element element);

    public abstract void remove(Element element);

    public abstract Element get(int index);

    public abstract void accept(Visitor visitor);
}
