package multithreading.section2.threadingfundamentals.threadcreation.learning;
public class ThreadCreationByInheritance {
    public static void main(String[] args) throws InterruptedException {
        Thread thread = new NewThread();

        thread.start();
    }

    private static class NewThread extends Thread {
        @Override
        public void run() {
            // code that executes on the new thread
            System.out.println("Hello from " + this.getName());
        }
    }
}
