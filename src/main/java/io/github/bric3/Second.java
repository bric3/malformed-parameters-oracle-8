package io.github.bric3;

public class Second {
    public static String method(int i){
        return "in";
    }

    public static void main(String[] args) throws NoSuchMethodException {
        Second.class.getMethod("method", int.class).getParameters();
    }

} 