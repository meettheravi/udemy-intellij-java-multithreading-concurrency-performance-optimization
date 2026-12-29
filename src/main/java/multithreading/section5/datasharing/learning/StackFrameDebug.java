package multithreading.section5.datasharing.learning;
public class StackFrameDebug {
    public static void main(String[] args) {
        int x = 1;
        int y = 2;
        int result = sum(x, y);
    }

    private static int sum(int a, int b) {
        int s = a + b;
        return s;
    }
}
