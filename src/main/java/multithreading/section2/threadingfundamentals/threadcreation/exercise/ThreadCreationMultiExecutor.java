package multithreading.section2.threadingfundamentals.threadcreation.exercise;

import java.util.ArrayList;
import java.util.List;

/**
 * Thread Creation - MultiExecutor
 * In this exercise, we are going to implement a  MultiExecutor .
 * The client of this class will create a list of Runnable tasks and provide that list into MultiExecutor's constructor.
 * When the client runs the  executeAll(),  the MultiExecutor,  will execute all the given tasks.
 * To take full advantage of our multicore CPU, we would like the MultiExecutor to execute all the tasks in parallel by passing each task to a different thread.
 *
 * Please implement the MultiExecutor below
 */
public class ThreadCreationMultiExecutor {
    public static void main(String[] args) throws InterruptedException {
        // implemented
    }

    public static class MultiExecutor {

        // Add any necessary member variables here
        List<Thread> executionThreads = new ArrayList<>();

        /*
         * @param tasks to executed concurrently
         */
        public MultiExecutor(List<Runnable> tasks) {
            // Complete your code here
            for (int i = 0; i < tasks.size(); i++) {
                executionThreads.add(new Thread(tasks.get(i)));
            }
        }

        /**
         * Starts and executes all the tasks concurrently
         */
        public void executeAll() {
            // complete your code here
            for (int i = 0; i < executionThreads.size(); i++) {
                executionThreads.get(i).start();
            }
        }
    }
}
