package com.example.reno.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// COMPOZITUL: are copii; Renovation, Room si Task il extind
public abstract class Section extends Element {
    private final String name;
    private final List<Element> children = new ArrayList<>();

    protected Section(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Element> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void add(Element element) {
        // un element poate apartine unei singure sectiuni
        if (element.getParent() != null) {
            throw new IllegalStateException(
                    element + " already belongs to " + element.getParent() + "; remove it first");
        }
        children.add(element);
        element.setParent(this);
    }

    @Override
    public void remove(Element element) {
        if (children.remove(element)) {
            element.setParent(null);
        }
    }

    @Override
    public Element get(int index) {
        return children.get(index);
    }

    // dupa visit(this), subclasele apeleaza acest helper ca sa viziteze copiii
    protected void acceptChildren(Visitor visitor) {
        for (Element child : children) {
            child.accept(visitor);
        }
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " \"" + name + "\"";
    }
}
