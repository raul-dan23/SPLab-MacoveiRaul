package com.example.reno.command;

// COMMAND: o operatie impachetata ca obiect; T e tipul rezultatului
public interface Command<T> {
    T execute();
}
