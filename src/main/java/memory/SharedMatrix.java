package memory;

public class SharedMatrix {

    private volatile SharedVector[] vectors = {}; // underlying vectors

    public SharedMatrix() {
        // TODO: initialize empty matrix
        vectors = new SharedVector[0];
    }

    public SharedMatrix(double[][] matrix) {
        // TODO: construct matrix as row-major SharedVectors
        vectors = new SharedVector[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            double[] copy = new double[matrix[i].length];
            for (int j = 0; j < matrix[i].length; j++) {
                copy[j] = matrix[i][j];
            }
            vectors[i] = vectors[i] = new SharedVector(copy, VectorOrientation.ROW_MAJOR);
        }
    }

    public void loadRowMajor(double[][] matrix) {
        // TODO: replace internal data with new row-major matrix
        vectors = new SharedVector[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            SharedVector tmp = new SharedVector(matrix[i], VectorOrientation.ROW_MAJOR);
            vectors[i] = tmp;
        }
    }

    public void loadColumnMajor(double[][] matrix) {
        // TODO: replace internal data with new column-major matrix
        this.vectors = new SharedVector[matrix[0].length];
        for (int i = 0; i < matrix[0].length; i++) {
            double[] allVector = new double[matrix.length];
            for (int j = 0; j < matrix.length; j++) {
                allVector[j] = matrix[j][i];
            }
            SharedVector tmp = new SharedVector(allVector, VectorOrientation.ROW_MAJOR);
            vectors[i] = tmp;
        }

    }

    public double[][] readRowMajor() {
        // TODO: return matrix contents as a row-major double[][]
        if (vectors[0].getOrientation() == VectorOrientation.ROW_MAJOR) {
            double[][] res = new double[this.vectors.length][vectors[0].length()];
            for (int i = 0; i < res[0].length; i++) {
                for (int j = 0; j < res.length; j++) {
                    res[j][i] = this.vectors[j].get(i);
                }
            }
            return res;
        } else {
            double[][] res = new double[vectors[0].length()][vectors.length];
            for (int i = 0; i < res.length; i++) {
                for (int j = 0; j < res[0].length; j++) {
                    res[i][j] = this.vectors[j].get(i);
                }
            }
            return res;
        }
    }

    public SharedVector get(int index) {
        // TODO: return vector at index
        return vectors[index];
    }

    public int length() {
        // TODO: return number of stored vectors
        return vectors.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return orientation
        return VectorOrientation.ROW_MAJOR;
    }

    private void acquireAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: acquire read lock for each vector
        for (int i = 0; i < vecs.length; i++) {
            vecs[i].readLock();
        }
    }

    private void releaseAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: release read locks
        for (int i = 0; i < vecs.length; i++) {
            vecs[i].readUnlock();
        }
    }

    private void acquireAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: acquire write lock for each vector
        for (int i = 0; i < vecs.length; i++) {
            vecs[i].writeLock();
        }
    }

    private void releaseAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: release write locks
        for (int i = 0; i < vecs.length; i++) {
            vecs[i].writeUnlock();
        }
    }

    
}
