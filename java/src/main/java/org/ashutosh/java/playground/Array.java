package org.ashutosh.java.playground;

public class Array {
    public static void main(String[] args) {
        int[] numbers = { 1, 2, 3, 4, 5 };

        // Print the array elements
        for (int number : numbers) {
            System.out.println(number);
        }
        System.out.println();

        int[] newNumbers = new int[5];
        // By default, the elements of the new array are initialized to 0
        for (int number : newNumbers) {
            System.out.println(number);
        }

        newNumbers[0] = 10;
        newNumbers[1] = 20;
        newNumbers[2] = 30;
        newNumbers[3] = 40;
        newNumbers[4] = 50;

        // Print the elements of the new array
        for (int number : newNumbers) {
            System.out.println(number);
        }

        System.out.println();

        // 2D Array
        int[][] matrix = new int[3][3];
        matrix[0][0] = 1;
        matrix[0][1] = 2;
        matrix[0][2] = 3;
        matrix[1][0] = 4;
        matrix[1][1] = 5;
        matrix[1][2] = 6;
        matrix[2][0] = 7;
        matrix[2][1] = 8;
        matrix[2][2] = 9;

        // Print the elements of the matrix
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                System.out.print(matrix[i][j] + " ");
            }
            System.out.println();
        }
    }
}
