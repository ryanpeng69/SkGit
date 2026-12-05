package org.eclipse.jgit.pgm;

public final class JGitCommandRunner extends Main {
    private int exitCode;

    private JGitCommandRunner() {
    }

    public static int executeCommand(String[] args) throws Exception {
        if (args == null || args.length == 0) {
            System.err.println("fatal: no jgit command specified");
            return 1;
        }

        JGitCommandRunner runner = new JGitCommandRunner();
        Thread thread = Thread.currentThread();
        ClassLoader originalClassLoader = thread.getContextClassLoader();
        try {
            thread.setContextClassLoader(JGitCommandRunner.class.getClassLoader());

            int commandIndex = findCommandIndex(args);
            if (commandIndex < 0) {
                if (containsHelpOption(args)) {
                    printHelp();
                    return 0;
                }
                if (!containsVersionOption(args)) {
                    System.err.println("fatal: no jgit command specified");
                    return 1;
                }
            } else {
                if (CommandCatalog.get(args[commandIndex]) == null) {
                    System.err.println("fatal: " + args[commandIndex] + " is not a jgit command");
                    return 1;
                }
                args = normalizeAddAllOption(args, commandIndex);
            }

            runner.run(args);
            return runner.exitCode;
        } finally {
            thread.setContextClassLoader(originalClassLoader);
        }
    }

    private static String[] normalizeAddAllOption(String[] args, int commandIndex) {
        int optionIndex = commandIndex + 1;
        if ("add".equals(args[commandIndex]) && args.length == optionIndex + 1
                && ("-A".equals(args[optionIndex]) || "--all".equals(args[optionIndex]))) {
            String[] normalized = args.clone();
            normalized[optionIndex] = ".";
            return normalized;
        }
        return args;
    }

    private static int findCommandIndex(String[] args) {
        for (int i = 0; i < args.length; i++) {
            String argument = args[i];
            if ("--help".equals(argument) || "-h".equals(argument)
                    || "--show-stack-trace".equals(argument) || "--version".equals(argument)) {
                continue;
            }
            if ("--git-dir".equals(argument)) {
                i++;
                continue;
            }
            if (argument != null && argument.startsWith("--git-dir=")) {
                continue;
            }
            return i;
        }
        return -1;
    }

    private static boolean containsHelpOption(String[] args) {
        for (String argument : args) {
            if ("--help".equals(argument) || "-h".equals(argument)) return true;
        }
        return false;
    }

    private static boolean containsVersionOption(String[] args) {
        for (String argument : args) {
            if ("--version".equals(argument)) return true;
        }
        return false;
    }

    private static void printHelp() {
        System.err.println("jgit --git-dir GIT_DIR --help (-h) --show-stack-trace --version command [ARG ...]");
        System.err.println();
        System.err.println(" --git-dir GIT_DIR  : set the git repository to operate on");
        System.err.println(" --help (-h)        : display this help text");
        System.err.println(" --show-stack-trace : display the Java stack trace on exceptions (default: false)");
        System.err.println(" --version          : display jgit version (default: false)");
    }

    @Override
    void exit(int status, Exception exception) {
        exitCode = status;
    }
}