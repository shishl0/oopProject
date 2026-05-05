package oopProject.utils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public final class Logger {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PrintWriter fileWriter;

    private static final class Holder {
        private static final Logger INSTANCE = new Logger();
    }

    private Logger() {
        PrintWriter pw;
        try {
            File logFile = new File("data/system.log");
            logFile.getParentFile().mkdirs();
            pw = new PrintWriter(new FileWriter(logFile, true), true); // auto-flush
        } catch (IOException e) {
            // Fallback to stdout if file can't be opened
            pw = new PrintWriter(System.out, true);
        }
        this.fileWriter = pw;
    }

    public static Logger getInstance() {
        return Holder.INSTANCE;
    }

    public void info(String message)  { log("INFO ", message); }
    public void warn(String message)  { log("WARN ", message); }
    public void error(String message) { log("ERROR", message); }

    private void log(String level, String message) {
        String line = String.format("[%s] [%s] %s",
            LocalDateTime.now().format(FMT), level, message);
        fileWriter.println(line);
        System.out.println(line);
    }
}
