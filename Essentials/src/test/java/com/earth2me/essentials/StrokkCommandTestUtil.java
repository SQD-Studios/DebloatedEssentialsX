package com.earth2me.essentials;

import org.bukkit.command.CommandSender;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

final class StrokkCommandTestUtil {
    private StrokkCommandTestUtil() {
    }

    static void runCommand(final String commandName, final Essentials essentials, final CommandSender sender, final String[] arguments) throws Exception {
        final Class<?> commandClass = Essentials.class.getClassLoader().loadClass("com.earth2me.essentials.commands.Command" + commandName);
        final Object command = commandClass.getConstructor(Essentials.class).newInstance(essentials);
        Method selectedMethod = null;
        Object[] selectedArguments = null;
        int selectedRank = -1;

        for (final Method method : commandClass.getDeclaredMethods()) {
            final Object[] invocationArguments = new Object[method.getParameterCount()];
            int argumentIndex = 0;
            int stringParameters = 0;
            boolean supported = true;
            for (int i = 0; i < method.getParameterCount(); i++) {
                final Class<?> parameterType = method.getParameterTypes()[i];
                if (parameterType == String.class) {
                    stringParameters++;
                    if (argumentIndex >= arguments.length) {
                        supported = false;
                        break;
                    }
                    invocationArguments[i] = arguments[argumentIndex++];
                } else if (parameterType.isInstance(sender)) {
                    invocationArguments[i] = sender;
                } else {
                    supported = false;
                    break;
                }
            }

            if (!supported) {
                continue;
            }

            int rank = -1;
            if (argumentIndex == arguments.length) {
                rank = 1;
            } else if (stringParameters == 1 && argumentIndex == 1) {
                final String joinedArguments = String.join(" ", Arrays.copyOfRange(arguments, 0, arguments.length));
                for (int i = 0; i < method.getParameterCount(); i++) {
                    if (method.getParameterTypes()[i] == String.class) {
                        invocationArguments[i] = joinedArguments;
                        break;
                    }
                }
                rank = 0;
            }

            if (rank > selectedRank) {
                selectedMethod = method;
                selectedArguments = invocationArguments;
                selectedRank = rank;
            }
        }

        if (selectedMethod == null) {
            throw new IllegalStateException("No matching Strokk executor found for " + commandClass.getName());
        }

        selectedMethod.setAccessible(true);
        try {
            selectedMethod.invoke(command, selectedArguments);
        } catch (final InvocationTargetException exception) {
            final Throwable cause = exception.getCause();
            if (cause instanceof Exception checkedException) {
                throw checkedException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new RuntimeException(cause);
        }
    }

}