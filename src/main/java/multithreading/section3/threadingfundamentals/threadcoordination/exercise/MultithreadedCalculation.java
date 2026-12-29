package multithreading.section3.threadingfundamentals.threadcoordination.exercise;

import java.math.BigInteger;

public class MultithreadedCalculation {
    public static void main(String[] args) throws InterruptedException {

        /**
         * Multithreaded Calculation
         * In this coding exercise, you will use all the knowledge from the previous lectures.
         * Before taking the exercise, make sure you review the following topics in particular:
         * 1. Thread Creation - how to create and start a thread using the Thread class and the start() method.
         * 2. Thread Join - how to wait for another thread using the Thread.join() method.
         *
         * In this exercise, we will efficiently calculate the following result = base1 ^ power1 + base2 ^ power2
         * Where a^b means: a raised to the power of b.
         * For example 10^2 = 100
         * We know that raising a number to a power is a complex computation, so we like to execute:
         * result1 = x1 ^ y1
         * result2 = x2 ^ y2
         * In parallel.
         * and combine the result in the end : result = result1 + result2
         * This way, we can speed up the entire calculation.
         *
         * Note :
         * base1 >= 0, base2 >= 0, power1 >= 0, power2 >= 0
         */
        long duration = System.currentTimeMillis();
        // parallel execution
        System.out.println(new ComplexCalculation().calculateResult(new BigInteger("20000"), new BigInteger("100000"),
                new BigInteger("30000"), new BigInteger("100000")));

        // single thread execution
//        System.out.println(new ComplexCalculationWithoutThreads().calculateResult(new BigInteger("20000"), new BigInteger("100000"),
//                new BigInteger("30000"), new BigInteger("100000")));

        // difference in performance check
        System.out.println("Duration: " + (System.currentTimeMillis()- duration));
    }

    public static class ComplexCalculation {
        public BigInteger calculateResult(BigInteger base1, BigInteger power1, BigInteger base2, BigInteger power2) throws InterruptedException {
            BigInteger result;
        /*
            Calculate result = ( base1 ^ power1 ) + (base2 ^ power2).
            Where each calculation in (..) is calculated on a different thread
        */
            PowerCalculatingThread result1Thread = new PowerCalculatingThread(base1, power1);
            PowerCalculatingThread result2Thread = new PowerCalculatingThread(base2, power2);

            result1Thread.start();
            result2Thread.start();

            result1Thread.join();
            result2Thread.join();

            result = result1Thread.getResult().add(result2Thread.getResult());

            return result;
        }

        private static class PowerCalculatingThread extends Thread {
            private BigInteger result = BigInteger.ONE;
            private BigInteger base;
            private BigInteger power;

            public PowerCalculatingThread(BigInteger base, BigInteger power) {
                this.base = base;
                this.power = power;
            }

            @Override
            public void run() {
           /*
           Implement the calculation of result = base ^ power
           */
                // equivalent to -> for (int i = 0; i < power; i++) i.e. no. of iterations will be equals to power
                for (BigInteger i = BigInteger.ZERO; i.compareTo(power) != 0; i = i.add(BigInteger.ONE)) {
                    result = result.multiply(base);
                }
            }

            public BigInteger getResult() { return result; }
        }
    }

    public static class ComplexCalculationWithoutThreads {
        public BigInteger calculateResult(BigInteger base1, BigInteger power1, BigInteger base2, BigInteger power2) {
            BigInteger result;
        /*
            Calculate result = ( base1 ^ power1 ) + (base2 ^ power2).
            Where each calculation in (..) is calculated on a different thread
        */
            PowerCalculatingNoThread result1Thread = new PowerCalculatingNoThread(base1, power1);
            PowerCalculatingNoThread result2Thread = new PowerCalculatingNoThread(base2, power2);

            result1Thread.run();
            result2Thread.run();

            result = result1Thread.getResult().add(result2Thread.getResult());

            return result;
        }

        private static class PowerCalculatingNoThread {
            private BigInteger result = BigInteger.ONE;
            private BigInteger base;
            private BigInteger power;

            public PowerCalculatingNoThread(BigInteger base, BigInteger power) {
                this.base = base;
                this.power = power;
            }

            public void run() {
           /*
           Implement the calculation of result = base ^ power
           */
                // equivalent to -> for (int i = 0; i < power; i++) i.e. no. of iterations will be equals to power
                for (BigInteger i = BigInteger.ZERO; i.compareTo(power) != 0; i = i.add(BigInteger.ONE)) {
                    result = result.multiply(base);
                }
            }

            public BigInteger getResult() { return result; }
        }
    }

}
