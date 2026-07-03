package com.practice;

import java.util.EmptyStackException;

public class Stack<T> {

    private Node<T> top;
    private int size = 0;

    static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    public void push(T value) {
        Node<T> newNode = new Node<T>(value);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public T pop() {
        if (top == null) throw new EmptyStackException();
        T result = top.data;
        top = top.next;
        size--;
        return result;
    }

    public T peek() {
        if (top == null) throw new EmptyStackException();
        return top.data;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

}

