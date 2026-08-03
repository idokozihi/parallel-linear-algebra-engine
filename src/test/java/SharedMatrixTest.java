import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import memory.SharedMatrix;
import memory.SharedVector;
import memory.VectorOrientation;

public class SharedMatrixTest {

    @Test
    public void testconstruct() {
        double[][] matrix = { { 1, 2 }, { 3, 4 } };
        SharedMatrix sm = new SharedMatrix(matrix);

        assertEquals(2, sm.length());

        assertEquals(1.0, sm.get(0).get(0), 1e-9);
        assertEquals(2.0, sm.get(0).get(1), 1e-9);
        assertEquals(3.0, sm.get(1).get(0), 1e-9);
        assertEquals(4.0, sm.get(1).get(1), 1e-9);
    }

    @Test
    public void testreadRowMajor() {
        double[][] matrix = { { 1, 2, 3 }, { 4, 5, 6 } };
        SharedMatrix sm = new SharedMatrix(matrix);
        double[][] out = sm.readRowMajor();

        assertEquals(2, out.length);
        assertEquals(3, out[0].length);

        assertEquals(1.0, out[0][0], 1e-9);
        assertEquals(2.0, out[0][1], 1e-9);
        assertEquals(3.0, out[0][2], 1e-9);
        assertEquals(4.0, out[1][0], 1e-9);
        assertEquals(5.0, out[1][1], 1e-9);
        assertEquals(6.0, out[1][2], 1e-9);
    }

    @Test
    public void testloadRowMajor() {
        double[][] matrixA = { { 1, 2, 3 }, { 4, 5, 6 } };
        SharedMatrix sm = new SharedMatrix(matrixA);

        double[][] matrixB = { { 3, 3 }, { 4, 5 } };

        sm.loadRowMajor(matrixB);
        double[][] out = sm.readRowMajor();
        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(3.0, out[0][0], 1e-9);
        assertEquals(3.0, out[0][1], 1e-9);
        assertEquals(4.0, out[1][0], 1e-9);
        assertEquals(5.0, out[1][1], 1e-9);
    }

    @Test
    public void testloadcolumnMajor() {
        double[][] matrixA = { { 1, 2, 3 }, { 4, 5, 6 } };
        SharedMatrix sm = new SharedMatrix(matrixA);

        double[][] matrixB = { { 3, 3 }, { 4, 5 } };

        sm.loadColumnMajor(matrixB);
        double[][] out = sm.readRowMajor();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(3.0, out[0][0], 1e-9);
        assertEquals(4.0, out[0][1], 1e-9);
        assertEquals(3.0, out[1][0], 1e-9);
        assertEquals(5.0, out[1][1], 1e-9);

    }

}
