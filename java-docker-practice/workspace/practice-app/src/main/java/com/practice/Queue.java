package com.practice;

import java.util.NoSuchElementException;

public class Queue {
    static class CircularQueue<T>{
        private T[] data;
        private int front, rear, size;


        @SuppressWarnings("unchecked")
        public CircularQueue(int capacity){
            data = (T[]) new Object[capacity];
            front = rear = size = 0;
        }

        public void enqueue(T value){
            if(size == data.length) return; // Queue is full
            data[rear] = value;
            rear = (rear + 1) % data.length;
            size++;
        }

        public T dequeue(){
            if (size == 0) throw new NoSuchElementException("Queue is empty");
            T result = data[front];
            front = (front + 1) % data.length;
            size--;
            return result;
        }

        public T peek(){
            if(size == 0) throw new NoSuchElementException("Queue is empty");
            return data[front];
        }
        public boolean  isEmpty(){
            return size == 0;
        }

    }
}
