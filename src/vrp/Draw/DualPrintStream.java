package vrp.Draw;

import java.io.OutputStream;
import java.io.PrintStream;

public class DualPrintStream extends PrintStream {
    private final PrintStream second;

    public DualPrintStream(OutputStream main, PrintStream second) {
        super(main);
        this.second = second;
    }

    @Override
    public void write(byte[] buf, int off, int len) {
        try {
            super.write(buf, off, len);
            second.write(buf, off, len);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void write(int b) {
        try {
            super.write(b);
            second.write(b);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void flush() {
        super.flush();
        second.flush();
    }
}
