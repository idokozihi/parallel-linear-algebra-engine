package spl.lae;

import parser.*;
import memory.*;
import scheduling.*;

import java.util.ArrayList;
import java.util.List;

public class LinearAlgebraEngine {

    private SharedMatrix leftMatrix = new SharedMatrix();
    private SharedMatrix rightMatrix = new SharedMatrix();
    private TiredExecutor executor;

    public LinearAlgebraEngine(int numThreads) {
        // TODO: create executor with given thread count
        this.executor = new TiredExecutor(numThreads);
    }

   
    public ComputationNode run(ComputationNode computationRoot) {
        // TODO: resolve computation tree step by step until final matrix is produced
        if (computationRoot.getNodeType() == ComputationNodeType.MATRIX) {
            return computationRoot;
        }
        while (computationRoot.getNodeType() != ComputationNodeType.MATRIX) {
            ComputationNode resolvNode = computationRoot.findResolvable();
            if (resolvNode == null) {
                throw new IllegalStateException();
            }
            loadAndCompute(resolvNode);
        }
        return computationRoot;
    }

    public void loadAndCompute(ComputationNode node) {
        // TODO: load operand matrices
        // TODO: create compute tasks & submit tasks to executor

        ComputationNodeType opr = node.getNodeType();

        if (opr == ComputationNodeType.ADD) {
            if (node.getChildren().size() < 2) {
                throw new IllegalArgumentException("ADD operator requires at least 2 operands");
            }
            leftMatrix = new SharedMatrix(node.getChildren().get(0).getMatrix());
            rightMatrix = new SharedMatrix(node.getChildren().get(1).getMatrix());

            if (leftMatrix.length() != rightMatrix.length()
                    || leftMatrix.get(0).length() != rightMatrix.get(0).length()) {
              throw new IllegalArgumentException("Matrix dimensions mismatch for ADD ");
            }

            try {
                executor.submitAll(createAddTasks());
                for (int i = 2; i < node.getChildren().size(); i++) {
                    rightMatrix = new SharedMatrix(node.getChildren().get(i).getMatrix());
                    if (leftMatrix.length() != rightMatrix.length()
                            || leftMatrix.get(0).length() != rightMatrix.get(0).length()) {
                        throw new IllegalArgumentException();
                    }
                    executor.submitAll(createAddTasks());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }

            node.resolve(leftMatrix.readRowMajor());
            return;
        }

        if (opr == ComputationNodeType.MULTIPLY) {
            if (node.getChildren().size() < 2) {
                throw new IllegalArgumentException("MULTIPLY operator requires at least 2 operands");
            }
            leftMatrix = new SharedMatrix(node.getChildren().get(0).getMatrix());
            rightMatrix = new SharedMatrix(node.getChildren().get(1).getMatrix());
            if (leftMatrix.get(0).length() != rightMatrix.length()) {
                throw new IllegalArgumentException("Matrix dimensions mismatch for multiplication");
            }
            try {
                executor.submitAll(createMultiplyTasks());
                for (int i = 2; i < node.getChildren().size(); i++) {
                    rightMatrix = new SharedMatrix(node.getChildren().get(i).getMatrix());
                    if (leftMatrix.get(0).length() != rightMatrix.length()) {
                        throw new IllegalArgumentException();
                    }
                    executor.submitAll(createMultiplyTasks());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }

            node.resolve(leftMatrix.readRowMajor());
            return;
        }

        if (opr == ComputationNodeType.NEGATE) {
            if (node.getChildren().size() == 1) {

                leftMatrix = new SharedMatrix(node.getChildren().get(0).getMatrix());
                try {
                    executor.submitAll(createNegateTasks());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }

                node.resolve(leftMatrix.readRowMajor());
                return;
            } else {
                throw new IllegalArgumentException();
            }
        }
        if (opr == ComputationNodeType.TRANSPOSE) {
            if (node.getChildren().size() == 1) {
                leftMatrix = new SharedMatrix(node.getChildren().get(0).getMatrix());

                int rows = leftMatrix.length();
                int cols = leftMatrix.get(0).length();
                rightMatrix = new SharedMatrix(new double[cols][rows]);

                try {
                    executor.submitAll(createTransposeTasks());
                    leftMatrix = rightMatrix;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
                node.resolve(leftMatrix.readRowMajor());
                return;
            } else {
                throw new IllegalArgumentException();
            }
        }
    }

    public List<Runnable> createAddTasks() {
        // TODO: return tasks that perform row-wise addition
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            int row = i;
            Runnable task = () -> {
                SharedVector left = leftMatrix.get(row);
                SharedVector right = rightMatrix.get(row);
                left.add(right);
            };
            tasks.add(task);
        }
        return tasks;
    }

    public List<Runnable> createMultiplyTasks() {
        // TODO: return tasks that perform row × matrix multiplication
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            int row = i;
            Runnable task = () -> {
                SharedVector left = leftMatrix.get(row);
                left.vecMatMul(rightMatrix);
            };
            tasks.add(task);
        }
        return tasks;
    }

    public List<Runnable> createNegateTasks() {
        // TODO: return tasks that negate rows
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            int row = i;
            Runnable task = () -> {
                SharedVector left = leftMatrix.get(row);
                left.negate();
            };
            tasks.add(task);
        }
        return tasks;
    }

    public List<Runnable> createTransposeTasks() {
        // TODO: return tasks that transpose rows

        List<Runnable> tasks = new ArrayList<>();
        int rows = leftMatrix.length();
        int cols = leftMatrix.get(0).length();

        for (int i = 0; i < rows; i++) {
            int row = i;
            Runnable task = () -> {
                for (int j = 0; j < cols; j++) {
                    double value = leftMatrix.get(row).get(j);
                    rightMatrix.get(j).setDirect(row, value);
                }
            };
            tasks.add(task);
        }
        return tasks;
    }

    public String getWorkerReport() {
        // TODO: return summary of worker activity
        String rep = new String();
        if (executor != null) {
            rep = executor.getWorkerReport();
        }
        return rep;
    }

    public void shutdown() throws InterruptedException {
        executor.shutdown();
    }

}
