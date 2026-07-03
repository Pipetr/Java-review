package com.practice;

public class StackQueue {

    public static void main(String[] args) {
//        Stack.LinkedListStack<Book> stack = new Stack.LinkedListStack<>();
//        System.out.println("Stack is empty? " + stack.isEmpty());
//        stack.push(new Book("1234567890", "The first Book", "Myself"));
//        stack.push(new Book("0987654321", "The second Book", "Someone Else"));
//        stack.push(new Book("0987654321", "The third book", "A. Third Author"));
//
//        System.out.println("Stack is empty? " + stack.isEmpty());
//        System.out.println("Stack size: " + stack.size());
//        System.out.println("Stack peek: " + stack.peek());
//
//        // Print the stack
//        System.out.println("poping stack out...");
//        while (!stack.isEmpty()) {
//            System.out.println("Peek before pop: " + stack.peek());
//            System.out.println("Popped: " + stack.pop());
//        }
//        System.out.println("Stack is empty? " + stack.isEmpty());

        Queue<Book> queue = new Queue<>();
        System.out.println("Queue is empty? " + queue.isEmpty());
        System.out.println("queueing...");
        System.out.println("First element...");
        queue.enqueue(new Book("1234567890", "The first Book", "Myself"));
        System.out.println("Second element...");
        queue.enqueue(new Book("0987654321", "The second Book", "Someone Else"));
        System.out.println("Third element...");
        queue.enqueue(new Book("0987654321", "The third book", "A. Third Author"));
        System.out.println("try to enqueue another element...");
        queue.enqueue(new Book("1111111111", "The fourth Book", "Another Author"));
        System.out.println("Queue peek: "+ queue.peek());
        System.out.println("Queue bottom: "+ queue.bottom());
        System.out.println("Start dequeuing...");
        System.out.println(queue.dequeue());
        System.out.println(queue.dequeue());
        System.out.println(queue.dequeue());
        System.out.println(queue.dequeue());
        System.out.println("Let's see if there is a fifth Book");
        try{
            System.out.println(queue.dequeue());
        }catch (Exception e){
            System.out.println("error = " + e);
        }
    }
}
