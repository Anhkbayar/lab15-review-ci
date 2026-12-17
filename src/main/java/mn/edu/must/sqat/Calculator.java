package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>add, subtract, multiply, divide үйлдлүүдтэй. multiply, divide нь
 * {@code int}-ийн мужаас хэтэрвэл чимээгүй халихын оронд
 * {@link ArithmeticException} шиднэ.</p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    /**
     * Хоёр тооны үржвэр.
     *
     * @throws ArithmeticException үр дүн {@code int}-ийн мужаас хэтэрвэл
     *     (жишээ нь multiply(50000, 50000))
     */
    public int multiply(int a, int b) {
        return Math.multiplyExact(a, b);
    }

    /**
     * Бүхэл тооны хуваалт: үр дүн 0 руу таслагдана (жишээ нь divide(-7, 2) == -3).
     *
     * @throws IllegalArgumentException b == 0 үед
     * @throws ArithmeticException divide(Integer.MIN_VALUE, -1) үед, учир нь
     *     үр дүн 2147483648 нь {@code int}-д багтахгүй
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        if (a == Integer.MIN_VALUE && b == -1) {
            throw new ArithmeticException("integer overflow");
        }
        return a / b;
    }

    /**
     * a нь b-ийн хэдэн хувь болохыг буцаана.
     *
     * @return b == 0 үед 0
     */
    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
}
