import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Array;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import memory.SharedMatrix;
import parser.ComputationNode;
import parser.ComputationNodeType;
import spl.lae.LinearAlgebraEngine;

public class LAETest {

    @Test
    public void runTest() {
        double[][] matrix = { { 1, 2 }, { 3, 4 } };
        ComputationNode test = new ComputationNode(matrix);
        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(test);
        assertNotNull(res);
        assertEquals(2, res.getMatrix().length);
        assertEquals(2, res.getMatrix()[0].length);

        assertEquals(1.0, res.getMatrix()[0][0], 1e-9);
        assertEquals(2.0, res.getMatrix()[0][1], 1e-9);
        assertEquals(3.0, res.getMatrix()[1][0], 1e-9);
        assertEquals(4.0, res.getMatrix()[1][1], 1e-9);
    }

    @Test
    public void AddTest() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2 }, { 5, 6 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        ComputationNode C = new ComputationNode(ComputationNodeType.ADD, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(C);

        assertNotNull(res);
        double[][] out = res.getMatrix();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(2.0, out[0][0], 1e-9);
        assertEquals(7.0, out[0][1], 1e-9);
        assertEquals(8.0, out[1][0], 1e-9);
        assertEquals(10.0, out[1][1], 1e-9);

    }

    @Test
    public void AddTestMoreThenTowChild() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2 }, { 5, 6 } };
        double[][] matrixC = { { 4, 2 }, { 8, 6 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        children.add(new ComputationNode(matrixC));
        ComputationNode C = new ComputationNode(ComputationNodeType.ADD, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(C);

        assertNotNull(res);
        double[][] out = res.getMatrix();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(6.0, out[0][0], 1e-9);
        assertEquals(9.0, out[0][1], 1e-9);
        assertEquals(16.0, out[1][0], 1e-9);
        assertEquals(16.0, out[1][1], 1e-9);

    }

    @Test
    public void AddTestDimension() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2, 3 }, { 5, 6, 3 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        ComputationNode C = new ComputationNode(ComputationNodeType.ADD, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        assertThrows(IllegalArgumentException.class, () -> {
            laeT.run(C);
        });

    }

    @Test
    public void MultiplyTest() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2 }, { 5, 6 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        ComputationNode C = new ComputationNode(ComputationNodeType.MULTIPLY, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(C);

        assertNotNull(res);
        double[][] out = res.getMatrix();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(26.0, out[0][0], 1e-9);
        assertEquals(32.0, out[0][1], 1e-9);
        assertEquals(23.0, out[1][0], 1e-9);
        assertEquals(30.0, out[1][1], 1e-9);

    }

    @Test
    public void MultiplyMoreThenTowChildTest() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2 }, { 5, 6 } };
        double[][] matrixC = { { 4, 2 }, { 8, 6 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        children.add(new ComputationNode(matrixC));
        ComputationNode C = new ComputationNode(ComputationNodeType.MULTIPLY, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(C);
        assertNotNull(res);
        double[][] out = res.getMatrix();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(360.0, out[0][0], 1e-9);
        assertEquals(244.0, out[0][1], 1e-9);
        assertEquals(332.0, out[1][0], 1e-9);
        assertEquals(226.0, out[1][1], 1e-9);

    }

    @Test
    public void MultiplyTestDimension() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2, 3 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        ComputationNode C = new ComputationNode(ComputationNodeType.MULTIPLY, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        assertThrows(IllegalArgumentException.class, () -> {
            laeT.run(C);
        });
    }

    @Test
    public void NegateTest() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        ComputationNode C = new ComputationNode(ComputationNodeType.NEGATE, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(C);

        assertNotNull(res);
        double[][] out = res.getMatrix();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(-1.0, out[0][0], 1e-9);
        assertEquals(-5.0, out[0][1], 1e-9);
        assertEquals(-3.0, out[1][0], 1e-9);
        assertEquals(-4.0, out[1][1], 1e-9);
    }

    @Test
    public void negateMoreThenTowChild() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2 }, { 5, 6 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        ComputationNode C = new ComputationNode(ComputationNodeType.NEGATE, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        assertThrows(IllegalArgumentException.class, () -> {
            laeT.run(C);
        });
    }

    @Test
    public void transposeTest() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        ComputationNode C = new ComputationNode(ComputationNodeType.TRANSPOSE, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        ComputationNode res = laeT.run(C);

        assertNotNull(res);
        double[][] out = res.getMatrix();

        assertEquals(2, out.length);
        assertEquals(2, out[0].length);

        assertEquals(1.0, out[0][0], 1e-9);
        assertEquals(3.0, out[0][1], 1e-9);
        assertEquals(5.0, out[1][0], 1e-9);
        assertEquals(4.0, out[1][1], 1e-9);
    }

    @Test
    public void transposeMoreThenTowChild() {
        double[][] matrixA = { { 1, 5 }, { 3, 4 } };
        double[][] matrixB = { { 1, 2 }, { 5, 6 } };

        ArrayList<ComputationNode> children = new ArrayList<>();

        children.add(new ComputationNode(matrixA));
        children.add(new ComputationNode(matrixB));
        ComputationNode C = new ComputationNode(ComputationNodeType.TRANSPOSE, children);

        LinearAlgebraEngine laeT = new LinearAlgebraEngine(1);
        assertThrows(IllegalArgumentException.class, () -> {
            laeT.run(C);
        });
    }

}
