package com.practice;

import java.util.EmptyStackException;

public class Stack {

    static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    static class LinkedListStack<T> {
        private Node<T> top;

        public void push(T value) {
            Node<T> newNode = new Node<T>(value);
            newNode.next = top;
            top = newNode;
        }

        public T pop() {
            if (top == null) throw new EmptyStackException();
            T result = top.data;
            top = top.next;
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
            int count = 0;
            Node<T> current = top;
            while (current != null) {
                count++;
                current = current.next;
            }
            return count;
        }
    }
}

