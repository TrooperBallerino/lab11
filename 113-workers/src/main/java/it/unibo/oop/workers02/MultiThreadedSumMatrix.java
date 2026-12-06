package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * MultiThreadedSumMatrix is a standard implementation of the concurrent calculation.
 * 
 */
public final class MultiThreadedSumMatrix implements SumMatrix {

    private final int nthread;

    /**
     * Builds a mutlithreaded matrix sum.
     * 
     * @param n
     *          no. of threads performing the sum.
     */
    public MultiThreadedSumMatrix(final int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Number of threads to use must be positive integer");
        }
        this.nthread = n;
    }

    @Override
    public double sum(final double[][] matrix) {
        final int rows = matrix.length / nthread;

        final List<Worker> workers = new ArrayList<>(nthread);
        for (int start = 0; start < matrix.length; start += rows) {
            workers.add(new Worker(matrix, start, rows));
        }

        for (final var worker : workers) {
            worker.start();
        }

        double res = 0;
        for (final var worker : workers) {
            try {
                worker.join();
                res += worker.getResult();
                IO.println("MatrixSum temporary result: " + Double.toString(res));
            } catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }

        return res;
    }

    private static class Worker implements Runnable {
        private final double[][] matrix;
        private final int startpos;
        private final int rows;
        private final Thread thread;
        private double result;

        /**
         * Builds a new worker.
         * 
         * @param matrix matrix which elements must be summed up.
         * @param startpos the first row to sum.
         * @param rows number of rows to sum.
         */
        Worker(final double[][] matrix, final int startpos, final int rows) {
            this.matrix = Arrays.copyOf(matrix, matrix.length);
            this.startpos = startpos;
            this.rows = rows;
            this.thread = new Thread(this);
        }

        void start() {
            this.thread.start();
        }

        void join() throws InterruptedException {
            this.thread.join();
        }

        /**
         * Returns the result of summing up the rows of the matrix.
         *
         * @return the sum of every element in every row of the matrix
         *      selected in the constructor.
         */
        synchronized double getResult() {
            return this.result;
        }

        @Override
        public synchronized void run() {
            for (int i = startpos; i < startpos + rows; ++i) {
                result += Arrays.stream(matrix[i]).reduce((a, b) -> a + b).getAsDouble();
            } 
        }
    }
}
