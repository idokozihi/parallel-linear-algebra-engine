import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import memory.SharedVector;
import memory.VectorOrientation;


public class SharedVectorTest {
    @Test
    public void testAdd(){
    double[] a = {1,2}; 
    double[] b = {3,4}; 

    SharedVector VA = new SharedVector(a,VectorOrientation.ROW_MAJOR);
    SharedVector VB = new SharedVector(b,VectorOrientation.ROW_MAJOR);

    VA.add(VB);

    assertEquals(4.0, VA.get(0), 1e-9);
    assertEquals(6.0, VA.get(1), 1e-9);
    }

    @Test
    public void testNegate(){
        double[] a = {1,2}; 

        SharedVector VA = new SharedVector(a,VectorOrientation.ROW_MAJOR);
        VA.negate();

        assertEquals(-1.0, VA.get(0), 1e-9);
        assertEquals(-2.0, VA.get(1), 1e-9);
    }

    @Test
    public void testTranspose(){
    double[] a = {1,2}; 
    SharedVector VA = new SharedVector(a,VectorOrientation.ROW_MAJOR);
    VA.transpose();

    assertEquals(1, VA.get(0), 1e-9);
    assertEquals(2, VA.get(1), 1e-9);
    assertEquals(VectorOrientation.COLUMN_MAJOR, VA.getOrientation());
    }

    @Test
    public void testDot(){
    double[] a = {4,3}; 
    double[] b = {2,1}; 

    SharedVector VA = new SharedVector(a,VectorOrientation.ROW_MAJOR);
    SharedVector VB = new SharedVector(b,VectorOrientation.ROW_MAJOR);
    
    double res = VA.dot(VB);

    assertEquals(11, res, 1e-9);
    }

}
