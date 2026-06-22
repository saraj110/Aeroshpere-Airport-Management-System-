package com.example.aerosphere;

import java.io.Serializable;

public class Node implements Serializable {
    Node next;
    Flight flight;
    private static final long serialVersionUID = 1L;

    public Node(Flight flight) {
        this.next = null;
        this.flight = flight;
    }
}
