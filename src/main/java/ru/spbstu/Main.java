package ru.spbstu;

import ru.spbstu.cli.CliApplication;
import ru.spbstu.config.AppFactory;

public class Main {
    void main(String[] args) {
        new CliApplication(new AppFactory(), System.out, System.err).run(args);
    }
}