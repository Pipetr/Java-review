package com.practice;

import java.util.NoSuchElementException;

public class Queue<T> {

    private Node<T> head;
    private Node<T> tail;
    private int size = 0;

    static class Node<T>{
        T data;
        Node<T> next;

        Node(T data){
            this.data = data;
        }

    }

    public void enqueue(T value){
        Node<T> newNode = new Node<>(value);
        if(tail != null){
            tail.next = newNode;
        }
        tail = newNode;
        if(head == null){
            head = tail;
        }
        size++;
    }

    public T dequeue(){
        if(isEmpty()){
            throw new NoSuchElementException("Queue is Empty");
        }
        T data = head.data;
        head = head.next;
        // if head becomes null, the queue is empty.
        if (head == null){
            tail = null;
        }
        size--;
        return data;
    }

    public T peek(){
        if(isEmpty()){
            throw new NoSuchElementException("Queue is empty");
        }
        return head.data;
    }

    public T bottom(){
        if(isEmpty()){
            throw new NoSuchElementException("Queue is empty");
        }
        return tail.data;
    }

    public boolean  isEmpty(){
        return size == 0;
    }

    public int size(){
        return size;
    }
}
