public final class CanvasTest {
    public static void main(String[] args) {
        Canvas filled = new Canvas(3, 2);
        filled.fill(2, 1, 'o');
        assert filled.toString().equals("-----\n|ooo|\n|ooo|\n-----") : filled;

        Canvas drawing = new Canvas(5, 3);
        drawing.drawLine(1, 2, 3, 2);
        drawing.drawLine(3, 1, 3, 3);
        drawing.drawRectangle(4, 1, 5, 3);
        assert drawing.toString().equals("-------\n|  xxxx|\n|xxx xx|\n|  xxxx|\n-------") : drawing;
        System.out.println("All tests passed");
    }
}
