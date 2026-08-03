package memory;

import java.util.concurrent.locks.ReadWriteLock;

public class SharedVector {

    private double[] vector;
    private VectorOrientation orientation;
    private ReadWriteLock lock = new java.util.concurrent.locks.ReentrantReadWriteLock();

    public SharedVector(double[] vector, VectorOrientation orientation) {
        // TODO: store vector data and its orientation
        this.vector = vector;
        this.orientation = orientation;
    }

    public double get(int index) {
        // TODO: return element at index (read-locked)
        readLock();
        try {
            return this.vector[index];
        } finally {
            readUnlock();
        }
    }

    public int length() {
        // TODO: return vector length
        readLock();
        try {
            return vector.length;
        } finally {
            readUnlock();
        }
    }

    public VectorOrientation getOrientation() {
        // TODO: return vector orientation
        readLock();
        try{
            VectorOrientation currentOrientation = orientation; 
            return currentOrientation;
        }finally{
        readUnlock();
        }
    }

    public void writeLock() {
        // TODO: acquire write lock
        this.lock.writeLock().lock();
    }

    public void writeUnlock() {
        // TODO: release write lock
        this.lock.writeLock().unlock();
    }

    public void readLock() {
        // TODO: acquire read lock
        this.lock.readLock().lock();
    }

    public void readUnlock() {
        // TODO: release read lock
        this.lock.readLock().unlock();
        ;
    }

    public void transpose() {
        // TODO: transpose vector
        writeLock();
        try {
            if (orientation == VectorOrientation.ROW_MAJOR) {
                orientation = VectorOrientation.COLUMN_MAJOR;
            } else {
                orientation = VectorOrientation.ROW_MAJOR;
            }
        } finally {
            writeUnlock();
        }
    }

    public void add(SharedVector other) {
        // TODO: add two vectors
        if (this == other) {
            this.writeLock();
            try {
                for (int i = 0; i < vector.length; i++) {
                    vector[i] += vector[i];
                }
            } finally {
                this.writeUnlock();
            }
            return;
        }

        if (System.identityHashCode(this) > System.identityHashCode(other)) {

            this.writeLock();
            other.readLock();
            try {
                for (int i = 0; i < vector.length; i++) {
                    vector[i] = vector[i] + other.get(i);
                }
            } finally {
                other.readUnlock();
                this.writeUnlock();
            }
        } else {
            other.readLock();
            this.writeLock();

            try {
                for (int i = 0; i < vector.length; i++) {
                    vector[i] = vector[i] + other.get(i);
                }
            } finally {
                other.readUnlock();
                this.writeUnlock();
            }
        }

    }

    public void negate() {
        // TODO: negate vector
        this.writeLock();
        try {
            for (int i = 0; i < vector.length; i++) {
                vector[i] = -vector[i];
            }
        } finally {
            this.writeUnlock();
        }
    }

    public double dot(SharedVector other) {
        // TODO: compute dot product (row · column)
        if (System.identityHashCode(this) > System.identityHashCode(other)) {

            this.readLock();
            other.readLock();
            try {
                double res = 0;
                for (int i = 0; i < vector.length; i++) {
                    res = res + vector[i] * other.get(i);

                }
                return res;
            } finally {
                other.readUnlock();
                this.readUnlock();
            }
        } else {
            other.readLock();
            this.readLock();
            try {
                double res = 0;
                for (int i = 0; i < vector.length; i++) {
                    res = res + vector[i] * other.get(i);

                }
                return res;
            } finally {
                this.readUnlock();
                other.readUnlock();
            }
        }
    }


    public void vecMatMul(SharedMatrix matrix) {
        // TODO: compute row-vector × matrix
        if (this.vector.length == matrix.length()) {
            double[] tmpVector = new double[matrix.get(0).length()];

            // SharedVector tmp = new SharedVector(tmpVector, this.orientation);

            for (int i = 0; i < tmpVector.length; i++) {
                double sum = 0.0;
                for (int j = 0; j < this.vector.length; j++) {
                    // sum += this.vector[j] * matrix.get(j).vector[i];
                    sum += this.vector[j] * matrix.get(j).get(i);

                }
                tmpVector[i] = sum;
            }

            this.writeLock();
            this.vector = tmpVector;
            this.writeUnlock();
        }
    }

    public void setDirect(int index, double value) {
        this.vector[index] = value;
    }

}
