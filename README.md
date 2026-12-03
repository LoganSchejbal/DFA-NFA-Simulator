# DFA/NFA Simulator
This simulator uses a CLI to preform actions. It can read graph definitions from a .txt file or a string. The program can then either run the graph as a DFA (Single-Threaded) or an NFA (Multi-Threaded), and reject or accept a string.

## Run
Use the command ```java main.java``` to compile and run the program

## Use
To create a graph, each string must be in the format
```q0,q1,q2f,q3,q0-a->q1,q1-b->q2,q2-a->q3```
Where q0 serves as the starting state and q2f signals an accept state.
In a file, each graph must be on a new line.
