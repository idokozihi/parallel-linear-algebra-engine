package spl.lae;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import memory.SharedMatrix;
import memory.SharedVector;
import memory.VectorOrientation;
import parser.*;
import scheduling.TiredExecutor;

public class Main {
    public static void main(String[] args) throws IOException {
        // TODO: main
        if (args.length < 3) {
            System.err.println(
                    "Usage: <numThreads> <inputFile> <outputFile>");
            return;
        }
        int numThreads = Integer.parseInt(args[0]);
        String inputFile = args[1];
        String outputFile = args[2];

        ComputationNode root;

        InputParser parser = new InputParser();
        try {
            root = parser.parse(inputFile);
        } catch (Exception e) {
            e.printStackTrace();

            OutputWriter.write("error", outputFile);
            return;
        }
        LinearAlgebraEngine lae = new LinearAlgebraEngine(numThreads);
        lae.run(root);

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode out = mapper.createObjectNode();
        out.putPOJO("result", root.getMatrix());
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(outputFile), out);
        try {
            lae.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
    }
}